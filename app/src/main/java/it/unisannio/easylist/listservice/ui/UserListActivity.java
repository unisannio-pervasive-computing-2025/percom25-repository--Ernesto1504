package it.unisannio.easylist.listservice.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.appcheck.FirebaseAppCheck;
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory;
import com.google.firebase.firestore.*;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import org.json.JSONObject;
import java.nio.charset.StandardCharsets;

import java.util.*;

import it.unisannio.easylist.R;
import it.unisannio.easylist.common.FirebaseService;
import it.unisannio.easylist.flyerservice.ui.FlyerCategoriesActivity;
import it.unisannio.easylist.flyerservice.ui.FlyerProductsActivity;
import it.unisannio.easylist.groupservice.model.ShoppingList;
import it.unisannio.easylist.groupservice.ui.GroupListsActivity;
import it.unisannio.easylist.groupservice.ui.UserGroupsActivity;
import it.unisannio.easylist.listservice.adapter.FirestoreItemAdapter;
import it.unisannio.easylist.listservice.model.*;

//Classe per gestire l'accesso dell'utente alla lista
public class UserListActivity extends AppCompatActivity {

    //Classe per gestire gli oggetti Item
    private FirebaseFirestore firestore;
    private FirestoreItemAdapter userAdapter;

    private FirebaseStorage storage;

    private String userUid;
    private String selectedListUid = null;
    private Map<String, Double> itemPrices = new HashMap<>(); // Mappa per memorizzare i prezzi degli oggetti

    private Spinner spinnerLists;
    private EditText editTextListName;
    private EditText editTextQuantity;
    private AutoCompleteTextView autoCompleteProdotti;

    private List<FirestoreList> localListsUser = new ArrayList<>();
    private ArrayAdapter<FirestoreList> spinnerAdapterUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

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

        storage = firebaseService.getStorage();

        //Inizializzazione delle view
        spinnerLists = findViewById(R.id.spinnerLists);
        editTextListName = findViewById(R.id.editTextListName);
        editTextQuantity = findViewById(R.id.editTextQuantity); // Aggiunto per la quantità
        Button buttonAdd = findViewById(R.id.buttonAdd);
        Button buttonCreateList = findViewById(R.id.buttonCreateList);
        Button buttonRenameList = findViewById(R.id.buttonRenameList);
        Button buttonDeleteList = findViewById(R.id.buttonDeleteList);
        autoCompleteProdotti = findViewById(R.id.autoCompleteProdotti);
        List<String> productNames = new ArrayList<>();
        ArrayAdapter<String> productAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, productNames);
        autoCompleteProdotti.setAdapter(productAdapter);
        autoCompleteProdotti.setThreshold(1); // Mostra suggerimenti dopo 1 carattere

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
            public void onQuantityChanged(FirestoreItem item) {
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

        loadPricesFromFlyer(selectedFlyer);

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
            String itemName = autoCompleteProdotti.getText().toString().trim();
            String quantityText = editTextQuantity.getText().toString().trim();
            if (itemName.isEmpty() || quantityText.isEmpty()) {
                Toast.makeText(this, "Inserisci nome e quantità", Toast.LENGTH_SHORT).show();
                return;
            }
            int quantity = Integer.parseInt(quantityText);
            addItemToFirestore(itemName, quantity);
            autoCompleteProdotti.setText("");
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

        autoCompleteProdotti.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                autoCompleteProdotti.showDropDown();
            }
        });

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        // Imposta la voce selezionata
        bottomNavigationView.setSelectedItemId(R.id.nav_lists);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_lists) {
                // Sei già qui, non fare nulla
                return true;
            } else if (itemId == R.id.nav_categories) {
                Intent intent = new Intent(this, FlyerCategoriesActivity.class);
                intent.putExtra("user_uid", getIntent().getStringExtra("user_uid"));
                intent.putExtra("selected_flyer", getIntent().getStringExtra("selected_flyer"));
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_products) {
                Intent intent = new Intent(this, FlyerProductsActivity.class);
                intent.putExtra("user_uid", getIntent().getStringExtra("user_uid"));
                intent.putExtra("selected_flyer", getIntent().getStringExtra("selected_flyer"));
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_groups) {
                Intent intent = new Intent(this, UserGroupsActivity.class);
                intent.putExtra("user_uid", userUid);
                intent.putExtra("selected_flyer", getIntent().getStringExtra("selected_flyer"));
                startActivity(intent);
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Ricarica le liste quando l'attività viene ripresa
        loadListsFromFirestore(null);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) finish();
        return super.onOptionsItemSelected(item);
    }

    private void showSelectGroupDialog(FirestoreList listToShare) {
        FirebaseFirestore.getInstance().collection("groups")
                .whereArrayContains("members", userUid)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<String> groupNames = new ArrayList<>();
                    List<DocumentSnapshot> groupDocs = new ArrayList<>();

                    for (DocumentSnapshot doc : querySnapshot) {
                        groupNames.add(doc.getString("name"));
                        groupDocs.add(doc);
                    }

                    if (groupNames.isEmpty()) {
                        Toast.makeText(this, "Non fai parte di nessun gruppo.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    new AlertDialog.Builder(this)
                            .setTitle("Seleziona gruppo")
                            .setItems(groupNames.toArray(new String[0]), (dialog, which) -> {
                                DocumentSnapshot selectedGroup = groupDocs.get(which);
                                shareListWithGroup(listToShare, selectedGroup.getId(), selectedGroup.getString("name"));
                            })
                            .show();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Errore nel recupero gruppi.", Toast.LENGTH_SHORT).show()
                );
    }

    private void shareListWithGroup(FirestoreList list, String groupId, String groupName) {
        firestore.collection("users").document(userUid)
                .collection("lists").document(list.firestoreId)
                .collection("items")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    ArrayList<String> items = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot) {
                        FirestoreItem item = doc.toObject(FirestoreItem.class);
                        if (item != null) items.add(item.name);
                    }

                    ShoppingList sharedList = new ShoppingList(
                            null,
                            list.name,
                            items,
                            userUid
                    );

                    FirebaseFirestore.getInstance()
                            .collection("groups").document(groupId)
                            .collection("shoppingLists")
                            .add(sharedList)
                            .addOnSuccessListener(documentReference -> {
                                Snackbar.make(findViewById(android.R.id.content),
                                                "Lista condivisa in '" + groupName + "'",
                                                Snackbar.LENGTH_LONG)
                                        .setAction("Vai al gruppo", v -> openGroupListsActivity(groupId, groupName))
                                        .show();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Errore durante la condivisione.", Toast.LENGTH_SHORT).show()
                            );
                });
    }

    private void openGroupListsActivity(String groupId, String groupName) {
        Intent intent = new Intent(this, GroupListsActivity.class);
        intent.putExtra("GROUP_ID", groupId);
        intent.putExtra("GROUP_NAME", groupName);
        startActivity(intent);
    }

    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
        FirestoreList selected = (FirestoreList) parent.getItemAtPosition(position);
        selectedListUid = selected.firestoreId;
        loadItemsFromFirestore(selectedListUid);

        // Chiedi se vuole condividerla in un gruppo
        new AlertDialog.Builder(this)
                .setTitle("Condividi lista")
                .setMessage("Vuoi condividere \"" + selected.name + "\" in un gruppo?")
                .setPositiveButton("Condividi", (dialog, which) -> showSelectGroupDialog(selected))
                .setNegativeButton("Annulla", null)
                .show();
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
    private void loadItemsFromFirestore(String listUid) {
        firestore.collection("users").document(userUid)
                .collection("lists").document(listUid)
                .collection("items")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<FirestoreItem> items = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        FirestoreItem item = doc.toObject(FirestoreItem.class);
                        item.firestoreId = doc.getId();
                        items.add(item);
                    }
                    userAdapter.setItems(items);
                    updateTotalPrice();  // <-- Aggiorna il totale dopo aver caricato i nuovi item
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

        String itemKey = normalizeKey(autoCompleteProdotti.getText().toString().trim());
        if (!itemPrices.containsKey(itemKey)) {
            Toast.makeText(this, "Prezzo non disponibile per il prodotto: " + name, Toast.LENGTH_SHORT).show();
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

        String itemKey = normalizeKey(newName);
        if (!itemPrices.containsKey(itemKey)) {
            Toast.makeText(this, "Prezzo non disponibile per il prodotto: " + newName, Toast.LENGTH_SHORT).show();
            return;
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
        if (userAdapter == null || userAdapter.getItems() == null) return;

        double total = 0.0;
        for (FirestoreItem item : userAdapter.getItems()) {
            String key = (item.itemKey != null) ? item.itemKey : normalizeKey(item.name);
            double prezzo = itemPrices.getOrDefault(key, item.price);
            total += prezzo * item.quantity;
        }


        String formattedTotal = String.format(Locale.ROOT, "%.2f", total);
        TextView textViewTotal = findViewById(R.id.textViewTotal);
        if (textViewTotal != null) {
            textViewTotal.setText("Totale: € " + formattedTotal);
        }
    }

    private void loadPricesFromFlyer(String selectedFlyer) {
        if (selectedFlyer == null || selectedFlyer.isEmpty()) {
            Toast.makeText(this, "Nessun volantino selezionato", Toast.LENGTH_SHORT).show();
            return;
        }

        String flyerName = selectedFlyer.replace(".pdf", "");
        String prezziJsonPath = "prices/" + flyerName + ".json"; // Usa il file specifico

        StorageReference prezziRef = storage.getReference(prezziJsonPath);

        prezziRef.getBytes(1024 * 1024)
                .addOnSuccessListener(bytes -> {
                    try {
                        String json = new String(bytes, StandardCharsets.UTF_8);
                        JSONObject productsObject = new JSONObject(json);

                        itemPrices.clear();
                        List<String> suggerimenti = new ArrayList<>();
                        Iterator<String> keys = productsObject.keys();

                        while (keys.hasNext()) {
                            String originalKey = keys.next();
                            String key = normalizeKey(originalKey); // Normalizza la chiave
                            double prezzo = productsObject.getDouble(originalKey);
                            itemPrices.put(key, prezzo);
                            suggerimenti.add(originalKey); // Aggiungi il nome originale per i suggerimenti
                        }

                        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, suggerimenti);
                        autoCompleteProdotti.setAdapter(adapter);

                        Toast.makeText(this, "Prezzi caricati dal volantino " + flyerName, Toast.LENGTH_SHORT).show();

                    } catch (Exception e) {
                        Toast.makeText(this, "Errore parsing prezzi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Errore caricamento prezzi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void updateItemQuantity(FirestoreItem item) {
        if (selectedListUid == null) return;

        String itemKey = normalizeKey(item.name);
        if (!itemPrices.containsKey(itemKey)) {
            Toast.makeText(this, "Prezzo non disponibile per il prodotto: " + item.name, Toast.LENGTH_SHORT).show();
            return;
        }

        double pricePerUnit = itemPrices.getOrDefault(normalizeKey(item.name), 0.0);

        Map<String, Object> updatedData = new HashMap<>();
        updatedData.put("quantity", item.quantity); // <-- usa getter se disponibile
        updatedData.put("price", pricePerUnit);

        firestore.collection("users").document(userUid)
                .collection("lists").document(selectedListUid)
                .collection("items").document(item.firestoreId) // <-- usa getFirestoreId() se disponibile
                .update(updatedData)
                .addOnSuccessListener(unused -> {
                    loadItemsFromFirestore(selectedListUid);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Errore aggiornamento quantità: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    private String normalizeKey(String key) {
        return key.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]", " ")   // Rimuove simboli strani
                .replaceAll("\\s+", " ")       // Spazi multipli → singolo spazio
                .trim();
    }

}