package it.unisannio.easylist.listservice.ui;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebView;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.appcheck.FirebaseAppCheck;
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory;
import com.google.firebase.firestore.*;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import org.json.JSONObject;
import java.nio.charset.StandardCharsets;

import java.io.IOException;
import java.net.URLEncoder;
import java.util.*;
import java.io.File;


import it.unisannio.easylist.R;
import it.unisannio.easylist.common.FirebaseService;
import it.unisannio.easylist.listservice.adapter.FirestoreItemAdapter;
import it.unisannio.easylist.listservice.model.*;

//Classe per gestire l'accesso dell'utente alla lista
public class UserListActivity extends AppCompatActivity {

    //Classe per gestire gli oggetti Item
    private FirebaseFirestore firestore;
    private FirestoreItemAdapter userAdapter;

    private String userUid;
    private String selectedListUid = null;
    private Map<String, Double> itemPrices = new HashMap<>(); // Mappa per memorizzare i prezzi degli oggetti

    private Map<String, Integer> itemMaxQuantities = new HashMap<>(); // Mappa per memorizzare le quantità massime degli oggetti
    private Spinner spinnerLists;
    private EditText editTextItem;
    private EditText editTextListName;
    private EditText editTextQuantity;

    private List<FirestoreList> localListsUser = new ArrayList<>();
    private ArrayAdapter<FirestoreList> spinnerAdapterUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);

        //Controllo se l'utente è autenticato
        userUid = getIntent().getStringExtra("user_uid");
        if (userUid == null) {
            Toast.makeText(this, "Utente non autenticato", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        FirebaseService firebaseService = FirebaseService.getInstance();
        //Inizializzazione del ViewModel
        FirebaseAppCheck firebaseAppCheck = FirebaseAppCheck.getInstance();
        firebaseAppCheck.installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance());

        firestore = firebaseService.getFirestore();

        FirebaseStorage storage = firebaseService.getStorage();

        //Inizializzazione delle view
        spinnerLists = findViewById(R.id.spinnerLists);
        editTextItem = findViewById(R.id.editTextItem);
        editTextListName = findViewById(R.id.editTextListName);
        editTextQuantity = findViewById(R.id.editTextQuantity); // Aggiunto per la quantità
        Button buttonAdd = findViewById(R.id.buttonAdd);
        Button buttonCreateList = findViewById(R.id.buttonCreateList);
        Button buttonRenameList = findViewById(R.id.buttonRenameList);
        Button buttonDeleteList = findViewById(R.id.buttonDeleteList);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewItems);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        //Inizializzazione dell'adapter
        userAdapter = new FirestoreItemAdapter(new ArrayList<>(), new FirestoreItemAdapter.OnItemInteractionListener() {
            @Override
            public void onEdit(FirestoreItem item) {
                showEditDialogUser(item);
            }

            @Override
            public void onDelete(FirestoreItem item) {
                deleteItemFromFirestore(item);
            }

            @Override
            public void onQuantityChanged(FirestoreItem item) { String itemKey = item.name.toLowerCase(Locale.ROOT);
                int maxQuantity = itemMaxQuantities.getOrDefault(itemKey, Integer.MAX_VALUE);
                if (item.quantity > maxQuantity) {
                    Toast.makeText(UserListActivity.this, "Quantità massima per " + item.name + " è " + maxQuantity, Toast.LENGTH_SHORT).show();
                    return;
                }
                // Solo se la quantità è valida aggiorna il database
                updateItemQuantity(item);
            }
        });
        recyclerView.setAdapter(userAdapter);

        loadListsFromFirestore(null);

        //Inizializzazione del spinner delle liste
        spinnerLists.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                FirestoreList selected = (FirestoreList) parent.getItemAtPosition(position);
                selectedListUid = selected.firestoreId;
                loadItemsFromFirestore(selectedListUid);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        //Button buttonShowFlyer = findViewById(R.id.buttonShowFlyer);
        // Ricevi volantino selezionato (PDF o PNG)
        String selectedFlyer = getIntent().getStringExtra("selected_flyer");

        if (selectedFlyer != null && !selectedFlyer.isEmpty()) {
            // Rimuovo estensione dal nome del volantino (es. "volantino1.pdf" -> "volantino1")
            String flyerNameWithoutExt = selectedFlyer.contains(".") ?
                    selectedFlyer.substring(0, selectedFlyer.lastIndexOf('.')) : selectedFlyer;

            // Creo path del file JSON corrispondente
            String prezziJsonPath = "prices/" + flyerNameWithoutExt + ".json";

            StorageReference prezziRef = storage.getReference(prezziJsonPath);

            prezziRef.getBytes(1024 * 1024) // fino a 1MB
                    .addOnSuccessListener(bytes -> {
                        try {
                            String json = new String(bytes, StandardCharsets.UTF_8);
                            JSONObject jsonObject = new JSONObject(json);
                            Iterator<String> keys = jsonObject.keys();
                            itemPrices.clear(); // pulisco la mappa prima di inserire i nuovi prezzi
                            itemMaxQuantities.clear(); // pulisco la mappa prima di inserire le nuove quantità
                            while (keys.hasNext()) {
                                String key = keys.next().toLowerCase(Locale.ROOT);
                                JSONObject prodottoObj = jsonObject.getJSONObject(key);

                                double prezzo = prodottoObj.getDouble("price");
                                int quantita = prodottoObj.getInt("quantity");

                                itemPrices.put(key, prezzo);
                                itemMaxQuantities.put(key, quantita);
                                userAdapter.setItemMaxQuantities(itemMaxQuantities);
                            }
                            Toast.makeText(this, "Prezzi caricati dal volantino " + flyerNameWithoutExt, Toast.LENGTH_SHORT).show();
                        } catch (Exception e) {
                            Toast.makeText(this, "Errore parsing prezzi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Errore caricamento prezzi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        } else {
            Toast.makeText(this, "Nessun volantino selezionato", Toast.LENGTH_SHORT).show();
        }

        String selectedListName = getIntent().getStringExtra("selected_list_name");
        loadListsFromFirestore(() -> {
            if (selectedListName != null) {
                for (FirestoreList list : localListsUser) {
                    if (list.name.equals(selectedListName)) {
                        selectedListUid = list.firestoreId;
                        selectListInSpinner(selectedListUid);
                        loadItemsFromFirestore(selectedListUid);
                        break;
                    }
                }
            }
        });

        buttonCreateList.setOnClickListener(v -> {
            String listName = editTextListName.getText().toString().trim();
            if (!listName.isEmpty()) {
                createListInFirestore(listName);
                editTextListName.setText("");
            }
        });

        buttonAdd.setOnClickListener(v -> {
            String itemName = editTextItem.getText().toString().trim();
            String quantityText = editTextQuantity.getText().toString().trim();
            if (itemName.isEmpty() || quantityText.isEmpty()) {
                Toast.makeText(this, "Inserisci nome e quantità", Toast.LENGTH_SHORT).show();
                return;
            }
            int quantity = Integer.parseInt(quantityText);
            addItemToFirestore(itemName, quantity);
            editTextItem.setText("");
            editTextQuantity.setText("");
        });


        buttonRenameList.setOnClickListener(v -> {
            if (selectedListUid != null) {
                FirestoreList selectedList = getListById(selectedListUid);
                if (selectedList != null) {
                    showEditListDialog(selectedList);
                }
            } else {
                Toast.makeText(this, "Nessuna lista selezionata", Toast.LENGTH_SHORT).show();
            }
        });

        buttonDeleteList.setOnClickListener(v -> {
            if (selectedListUid != null) {
                FirestoreList selectedList = getListById(selectedListUid);
                if (selectedList != null) {
                    new AlertDialog.Builder(this)
                            .setTitle("Conferma eliminazione")
                            .setMessage("Vuoi eliminare la lista '" + selectedList.name + "'?")
                            .setPositiveButton("Sì", (dialog, which) -> deleteListFromFirestore(selectedListUid))
                            .setNegativeButton("No", null)
                            .show();
                }
            } else {
                Toast.makeText(this, "Nessuna lista selezionata", Toast.LENGTH_SHORT).show();
            }
        });

    }

    @Override
    protected void onResume() {
        super.onResume();
        // Ricarica le liste quando l'attività viene ripresa
        loadListsFromFirestore(null);
    }

    //Metodo per mostrare il dialog di modifica dell'oggetto
    private void showEditDialogUser(FirestoreItem item) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Modifica elemento");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        final EditText inputName = new EditText(this);
        inputName.setText(item.name);
        inputName.setHint("Nome prodotto");
        layout.addView(inputName);

        final EditText inputQuantity = new EditText(this);
        inputQuantity.setText(String.valueOf(item.quantity));
        inputQuantity.setHint("Quantità");
        inputQuantity.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(inputQuantity);

        builder.setView(layout);

        builder.setPositiveButton("OK", (dialog, which) -> {
            String newName = inputName.getText().toString().trim();
            String quantityText = inputQuantity.getText().toString().trim();

            if (!newName.isEmpty()) {
                int newQuantity = 1;
                if (!quantityText.isEmpty()) {
                    try {
                        newQuantity = Integer.parseInt(quantityText);
                        if (newQuantity <= 0) newQuantity = 1;
                    } catch (NumberFormatException ignored) {}
                }
                updateItemInFirestore(item, newName, newQuantity);
            }
        });

        builder.setNegativeButton("Annulla", (dialog, which) -> dialog.cancel());
        builder.show();
    }


    private void showEditListDialog(FirestoreList list) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Modifica nome lista");
        final EditText input = new EditText(this);
        input.setText(list.name);
        builder.setView(input);
        builder.setPositiveButton("OK", (dialog, which) -> {
            String newName = input.getText().toString().trim();
            if (!newName.isEmpty()) {
                updateListNameInFirestore(list.firestoreId, newName);
            }
        });
        builder.setNegativeButton("Annulla", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void updateListNameInFirestore(String listId, String newName) {
        firestore.collection("users").document(userUid)
                .collection("lists").document(listId)
                .update("name", newName)
                .addOnSuccessListener(unused -> loadListsFromFirestore(null));
    }

    private void deleteListFromFirestore(String listId) {
        firestore.collection("users").document(userUid)
                .collection("lists").document(listId)
                .delete()
                .addOnSuccessListener(unused -> {
                    selectedListUid = null;
                    userAdapter.setItems(new ArrayList<>());
                    loadListsFromFirestore(null);
                });
    }

    //Metodo per ottenere le liste da Firestore
    private void loadListsFromFirestore(Runnable afterLoad) {
        firestore.collection("users").document(userUid).collection("lists")
                .get()
                .addOnSuccessListener(result -> {
                    localListsUser.clear();
                    for (QueryDocumentSnapshot doc : result) {
                        String name = doc.getString("name");
                        String id = doc.getId();
                        localListsUser.add(new FirestoreList(id, name));
                    }
                    if (spinnerAdapterUser == null) {
                        spinnerAdapterUser = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, localListsUser);
                        spinnerAdapterUser.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        spinnerLists.setAdapter(spinnerAdapterUser);
                    } else {
                        spinnerAdapterUser.notifyDataSetChanged();
                    }
                    if (!localListsUser.isEmpty()) {
                        if (selectedListUid == null) {
                            spinnerLists.setSelection(0);
                        } else {
                            selectListInSpinner(selectedListUid);
                        }
                    }
                    if (afterLoad != null) afterLoad.run();
                });
    }

    private void selectListInSpinner(String listId) {
        for (int i = 0; i < localListsUser.size(); i++) {
            if (localListsUser.get(i).firestoreId.equals(listId)) {
                spinnerLists.setSelection(i);
                break;
            }
        }
    }

    //Metodo per ottenere gli oggetti Item da Firestore
    private void loadItemsFromFirestore(String listId) {
        firestore.collection("users").document(userUid)
                .collection("lists").document(listId)
                .collection("items")
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<FirestoreItem> items = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshot) {
                        String name = doc.getString("name");
                        double price = doc.contains("price") ? doc.getDouble("price") : 0.0;
                        int quantity = doc.contains("quantity") ? doc.getLong("quantity").intValue() : 1;
                        String id = doc.getId();
                        items.add(new FirestoreItem(id, name, price, quantity));
                    }
                    userAdapter.setItems(items);
                    updateTotalPrice();
                });
    }

    //Metodo per creare una lista in Firestore
    private void createListInFirestore(String name) {
        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        firestore.collection("users").document(userUid)
                .collection("lists")
                .add(data)
                .addOnSuccessListener(docRef -> {
                    loadListsFromFirestore(() -> {
                        // Dopo aver ricaricato le liste, seleziona la nuova lista
                        selectedListUid = docRef.getId();
                        // Imposta lo spinner sulla nuova lista
                        selectListInSpinner(selectedListUid);
                        // Carica subito gli item della nuova lista
                        loadItemsFromFirestore(selectedListUid);
                    });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Errore nella creazione lista: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    //Metodo per aggiungere un oggetto in Firestore
    private void addItemToFirestore(String name, int quantity) {
        if (selectedListUid == null) {
            Toast.makeText(this, "Seleziona una lista", Toast.LENGTH_SHORT).show();
            return;
        }

        String itemKey = name.toLowerCase(Locale.ROOT);
        if (!itemPrices.containsKey(itemKey)) {
            Toast.makeText(this, "Prezzo non disponibile per il prodotto: " + name, Toast.LENGTH_SHORT).show();
            return; // blocca l'aggiunta
        }

        int maxQuantity = itemMaxQuantities.getOrDefault(itemKey, Integer.MAX_VALUE);
        if (quantity > maxQuantity) {
            Toast.makeText(this, "Quantità massima per " + name + " è " + maxQuantity, Toast.LENGTH_SHORT).show();
            return; // blocca l'aggiunta
        }

        double prezzo = itemPrices.get(itemKey);

        Map<String, Object> item = new HashMap<>();
        item.put("name", name);
        item.put("price", prezzo);
        item.put("quantity", quantity);

        firestore.collection("users").document(userUid)
                .collection("lists").document(selectedListUid)
                .collection("items")
                .add(item)
                .addOnSuccessListener(ref -> loadItemsFromFirestore(selectedListUid));
    }

    //Metodo per aggiornare un oggetto in Firestore
    private void updateItemInFirestore(FirestoreItem item, String newName, int newQuantity) {
        if (selectedListUid == null) return;

        String itemKey = newName.toLowerCase(Locale.ROOT);
        if (!itemPrices.containsKey(itemKey)) {
            Toast.makeText(this, "Prezzo non disponibile per il prodotto: " + newName, Toast.LENGTH_SHORT).show();
            return;
        }

        int maxQuantity = itemMaxQuantities.getOrDefault(itemKey, Integer.MAX_VALUE);
        if (newQuantity > maxQuantity) {
            Toast.makeText(this, "Quantità massima per " + newName + " è " + maxQuantity, Toast.LENGTH_SHORT).show();
            return; // blocca l'aggiornamento
        }

        double newPrice = itemPrices.get(itemKey);

        Map<String, Object> updatedData = new HashMap<>();
        updatedData.put("name", newName);
        updatedData.put("price", newPrice);
        updatedData.put("quantity", newQuantity);

        firestore.collection("users").document(userUid)
                .collection("lists").document(selectedListUid)
                .collection("items").document(item.firestoreId)
                .update(updatedData)
                .addOnSuccessListener(unused -> loadItemsFromFirestore(selectedListUid));
    }

    //Metodo per eliminare un oggetto in Firestore
    private void deleteItemFromFirestore(FirestoreItem item) {
        if (selectedListUid == null) return;
        firestore.collection("users").document(userUid)
                .collection("lists").document(selectedListUid)
                .collection("items").document(item.firestoreId)
                .delete()
                .addOnSuccessListener(unused -> loadItemsFromFirestore(selectedListUid));
    }

    private FirestoreList getListById(String id) {
        for (FirestoreList list : localListsUser) {
            if (list.firestoreId.equals(id)) {
                return list;
            }
        }
        return null;
    }

    private void updateTotalPrice() {
        double total = 0.0;
        for (FirestoreItem item : userAdapter.getItems()) {
            total += item.price * item.quantity;
        }
        String formattedTotal = String.format(Locale.ROOT, "%.2f", total);
        TextView textViewTotal = findViewById(R.id.textViewTotal);
        textViewTotal.setText("Totale: € " + formattedTotal);
    }

    private void updateItemQuantity(FirestoreItem item) {
        if (selectedListUid == null) return;

        String itemKey = item.name.toLowerCase(Locale.ROOT);
        if (!itemPrices.containsKey(itemKey)) {
            Toast.makeText(this, "Prezzo non disponibile per il prodotto: " + item.name, Toast.LENGTH_SHORT).show();
            return;
        }

        int maxQuantity = itemMaxQuantities.getOrDefault(itemKey, Integer.MAX_VALUE);
        if (item.quantity > maxQuantity) {
            Toast.makeText(this, "Quantità massima per " + item.name + " è " + maxQuantity, Toast.LENGTH_SHORT).show();
            return; // blocca l'aggiornamento
        }

        double pricePerUnit = itemPrices.get(itemKey);

        Map<String, Object> updatedData = new HashMap<>();
        updatedData.put("quantity", item.quantity);
        updatedData.put("price", pricePerUnit);

        firestore.collection("users").document(userUid)
                .collection("lists").document(selectedListUid)
                .collection("items").document(item.firestoreId)
                .update(updatedData)
                .addOnSuccessListener(unused -> loadItemsFromFirestore(selectedListUid))
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Errore aggiornamento quantità: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}