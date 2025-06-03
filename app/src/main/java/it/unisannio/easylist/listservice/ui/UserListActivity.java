package it.unisannio.easylist.listservice.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.*;

import java.util.*;

import it.unisannio.easylist.R;
import it.unisannio.easylist.listservice.adapter.FirestoreItemAdapter;
import it.unisannio.easylist.listservice.model.*;

//Classe per gestire l'accesso dell'utente alla lista
public class UserListActivity extends AppCompatActivity {

    //Classe per gestire gli oggetti Item
    private FirebaseFirestore firestore;
    private FirestoreItemAdapter userAdapter;

    private String userUid;
    private String selectedListUid = null;

    private Spinner spinnerLists;
    private EditText editTextItem;
    private EditText editTextListName;

    private List<FirestoreList> localListsUser = new ArrayList<>();
    private ArrayAdapter<FirestoreList> spinnerAdapterUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        //Controllo se l'utente è autenticato
        userUid = getIntent().getStringExtra("user_uid");
        if (userUid == null) {
            Toast.makeText(this, "Utente non autenticato", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        //Inizializzazione del ViewModel
        firestore = FirebaseFirestore.getInstance();

        //Inizializzazione delle view
        spinnerLists = findViewById(R.id.spinnerLists);
        editTextItem = findViewById(R.id.editTextItem);
        editTextListName = findViewById(R.id.editTextListName);
        Button buttonAdd = findViewById(R.id.buttonAdd);
        Button buttonCreateList = findViewById(R.id.buttonCreateList);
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
        });
        recyclerView.setAdapter(userAdapter);

        loadListsFromFirestore();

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

        buttonCreateList.setOnClickListener(v -> {
            String listName = editTextListName.getText().toString().trim();
            if (!listName.isEmpty()) {
                createListInFirestore(listName);
                editTextListName.setText("");
            }
        });

        buttonAdd.setOnClickListener(v -> {
            String itemName = editTextItem.getText().toString().trim();
            if (!itemName.isEmpty()) {
                addItemToFirestore(itemName);
                editTextItem.setText("");
            }
        });
    }

    //Metodo per mostrare il dialog di modifica dell'oggetto
    private void showEditDialogUser(FirestoreItem item) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Modifica elemento");
        final EditText input = new EditText(this);
        input.setText(item.name);
        builder.setView(input);
        builder.setPositiveButton("OK", (dialog, which) -> {
            String newName = input.getText().toString().trim();
            if (!newName.isEmpty()) {
                updateItemInFirestore(item, newName);
            }
        });
        builder.setNegativeButton("Annulla", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    //Metodo per ottenere le liste da Firestore
    private void loadListsFromFirestore() {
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
                        spinnerLists.setSelection(0);
                    }
                });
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
                        String id = doc.getId();
                        items.add(new FirestoreItem(id, name));
                    }
                    userAdapter.setItems(items);
                });
    }

    //Metodo per creare una lista in Firestore
    private void createListInFirestore(String name) {
        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        firestore.collection("users").document(userUid)
                .collection("lists")
                .add(data)
                .addOnSuccessListener(docRef -> loadListsFromFirestore());
    }

    //Metodo per aggiungere un oggetto in Firestore
    private void addItemToFirestore(String name) {
        if (selectedListUid == null) {
            Toast.makeText(this, "Seleziona una lista", Toast.LENGTH_SHORT).show();
            return;
        }
        Map<String, Object> item = new HashMap<>();
        item.put("name", name);
        firestore.collection("users").document(userUid)
                .collection("lists").document(selectedListUid)
                .collection("items")
                .add(item)
                .addOnSuccessListener(ref -> loadItemsFromFirestore(selectedListUid));
    }

    //Metodo per aggiornare un oggetto in Firestore
    private void updateItemInFirestore(FirestoreItem item, String newName) {
        if (selectedListUid == null) return;
        firestore.collection("users").document(userUid)
                .collection("lists").document(selectedListUid)
                .collection("items").document(item.firestoreId)
                .update("name", newName)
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
}
