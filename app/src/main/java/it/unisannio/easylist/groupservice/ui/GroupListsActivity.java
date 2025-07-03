package it.unisannio.easylist.groupservice.ui;

import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import it.unisannio.easylist.R;
import it.unisannio.easylist.common.FirebaseService;
import it.unisannio.easylist.groupservice.adapter.ShoppingListAdapter;
import it.unisannio.easylist.groupservice.model.ShoppingList;
import it.unisannio.easylist.groupservice.viewmodel.GroupViewModel;
import it.unisannio.easylist.listservice.model.FirestoreItem;

public class GroupListsActivity extends AppCompatActivity {

    // Activity per visualizzare le liste della spesa di un gruppo
    private static final String TAG = "GroupListsActivity";

    // Variabili per la RecyclerView, l'adapter e il ViewModel
    private RecyclerView recyclerViewLists;
    private ShoppingListAdapter adapter;
    private GroupViewModel groupViewModel;
    private String groupId;
    private String groupName;
    private FirebaseService firebaseService;
    private TextView textViewGroupName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_lists);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Inizializza FirebaseService e ViewModel
        firebaseService = FirebaseService.getInstance();
        groupViewModel = new ViewModelProvider(this).get(GroupViewModel.class);

        groupId = getIntent().getStringExtra("GROUP_ID");
        groupName = getIntent().getStringExtra("GROUP_NAME");

        // CORREZIONE: usa la variabile di istanza, non dichiararla di nuovo
        textViewGroupName = findViewById(R.id.textViewGroupName);

        recyclerViewLists = findViewById(R.id.recyclerViewLists);
        recyclerViewLists.setLayoutManager(new LinearLayoutManager(this));

        // Inizializza i bottoni per condividere la lista e mostrare il codice di invito
        Button buttonShareList = findViewById(R.id.buttonSharePersonalList);
        Button buttonShowInviteCode = findViewById(R.id.buttonShowInviteCode);

        if (groupName != null) {
            textViewGroupName.setText(groupName);
        }

        buttonShareList.setOnClickListener(v -> openUserListSelection());
        buttonShowInviteCode.setOnClickListener(v -> showInviteCode());

        // Controlla se l'utente è autenticato
        firebaseService.getAuth().addAuthStateListener(firebaseAuth -> {
            if (firebaseAuth.getCurrentUser() == null) {
                Toast.makeText(this, "Utente non autenticato!", Toast.LENGTH_SHORT).show();
                finish();
            } else if (groupId != null) {
                loadGroupLists();
            }
        });

        Button buttonEditGroup = findViewById(R.id.buttonEditGroup);
        Button buttonDeleteGroup = findViewById(R.id.buttonDeleteGroup);

        buttonEditGroup.setOnClickListener(v -> showEditGroupDialog());
        buttonDeleteGroup.setOnClickListener(v -> confirmDeleteGroup());
    }

    // Mostra il codice di invito del gruppo in un dialog
    private void showInviteCode() {
        if (groupId == null) {
            Toast.makeText(this, "Nessun gruppo selezionato", Toast.LENGTH_SHORT).show();
            return;
        }

        groupViewModel.getGroupById(groupId).observe(this, group -> {
            if (group != null && group.getInviteCode() != null) {
                EditText inviteCodeView = new EditText(this);
                inviteCodeView.setText(group.getInviteCode());
                inviteCodeView.setTextIsSelectable(true);
                inviteCodeView.setKeyListener(null);
                inviteCodeView.setFocusable(false);
                inviteCodeView.setPadding(50, 40, 50, 40);

                new androidx.appcompat.app.AlertDialog.Builder(this)
                        .setTitle("Codice Invito")
                        .setView(inviteCodeView)
                        .setPositiveButton("OK", null)
                        .show();
            } else {
                Toast.makeText(this, "Impossibile recuperare il codice invito", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Metodo per aprire la selezione delle liste personali dell'utente
    private void openUserListSelection() {
        String userId = firebaseService.getAuth().getUid();

        if (userId == null) {
            Toast.makeText(this, "Utente non autenticato!", Toast.LENGTH_SHORT).show();
            return;
        }

        firebaseService.getFirestore()
                .collection("users")
                .document(userId)
                .collection("lists")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        Toast.makeText(this, "Non hai liste personali da condividere.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    ArrayList<String> listNames = new ArrayList<>();
                    ArrayList<List<FirestoreItem>> listItems = new ArrayList<>();

                    // Usa un contatore per attendere tutte le sottocollezioni caricate
                    int totalLists = queryDocumentSnapshots.size();
                    int[] loadedLists = {0};

                    for (var doc : queryDocumentSnapshots) {
                        String listName = doc.getString("name");
                        String listId = doc.getId();

                        listNames.add(listName); // salva il nome a prescindere
                        listItems.add(new ArrayList<>()); // placeholder per gli item

                        int currentIndex = listNames.size() - 1;

                        // Leggi la sottocollezione "items"
                        firebaseService.getFirestore()
                                .collection("users")
                                .document(userId)
                                .collection("lists")
                                .document(listId)
                                .collection("items")
                                .get()
                                .addOnSuccessListener(itemsSnapshot -> {
                                    List<FirestoreItem> items = new ArrayList<>();

                                    for (var itemDoc : itemsSnapshot) {
                                        FirestoreItem item = itemDoc.toObject(FirestoreItem.class);
                                        item.setFirestoreId(itemDoc.getId()); // imposta ID
                                        items.add(item);
                                    }

                                    listItems.set(currentIndex, items);

                                    // Quando tutte le liste hanno caricato gli item...
                                    loadedLists[0]++;
                                    if (loadedLists[0] == totalLists) {
                                        showListSelectionDialog(listNames, listItems);
                                    }

                                })
                                .addOnFailureListener(e -> {
                                    Log.e(TAG, "Errore nel caricamento item della lista " + listName, e);
                                    loadedLists[0]++;
                                    if (loadedLists[0] == totalLists) {
                                        showListSelectionDialog(listNames, listItems);
                                    }
                                });
                    }
                });
    }

    // Mostra un dialog per selezionare una lista da condividere
    private void showListSelectionDialog(ArrayList<String> listNames, ArrayList<List<FirestoreItem>> listItems) {
        String[] listNamesArray = listNames.toArray(new String[0]);

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Seleziona una lista da condividere")
                .setItems(listNamesArray, (dialog, which) -> {
                    String selectedName = listNames.get(which);
                    List<FirestoreItem> selectedList = listItems.get(which);

                    showListDialog(
                            "Condividere la lista '" + selectedName + "'?",
                            selectedList,
                            "Condividi",
                            () -> shareListToGroup(selectedName, selectedList)
                    );
                })
                .setNegativeButton("Annulla", null)
                .show();
    }

    // Metodo per condividere una lista selezionata con il gruppo
    private void shareListToGroup(String listName, List<FirestoreItem> items) {
        String currentUserId = firebaseService.getAuth().getUid();
        if (currentUserId == null) {
            Toast.makeText(this, "Utente non autenticato!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (items == null || items.isEmpty()) {
            Toast.makeText(this, "Non puoi condividere una lista vuota.", Toast.LENGTH_SHORT).show();
            return;
        }

        ShoppingList sharedList = new ShoppingList(null, listName, currentUserId, items);

        groupViewModel.addShoppingListToGroup(groupId, sharedList)
                .addOnSuccessListener(documentReference -> {
                    showListDialog("Lista condivisa: " + sharedList.getName(), sharedList.getItems(), "OK", null);
                    loadGroupLists();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Errore nella condivisione della lista", e);
                    Toast.makeText(this, "Errore nella condivisione.", Toast.LENGTH_SHORT).show();
                });
    }

    private void loadGroupLists() {
        groupViewModel.getShoppingListsForGroup(groupId).observe(this, lists -> {
            if (lists != null) {
                adapter = new ShoppingListAdapter(lists, list ->
                        showListDialog("Dettagli lista: " + list.getName(), list.getItems(), "OK", null)
                );
                recyclerViewLists.setAdapter(adapter);
            } else {
                Toast.makeText(this, "Nessuna lista trovata per il gruppo", Toast.LENGTH_SHORT).show();
            }
        });
    }

    //Metodo unico per mostrare dettagli di una lista con azione opzionale
    private void showListDialog(String title, List<FirestoreItem> items, String positiveButtonText, Runnable positiveAction) {
        if (items == null || items.isEmpty()) {
            Toast.makeText(this, "La lista è vuota", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder details = new StringBuilder();
        double totalPrice = 0;

        for (FirestoreItem item : items) {
            double linePrice = item.getQuantity() * item.getPrice();
            totalPrice += linePrice;
            details.append(String.format("%s - Quantità: %d, Prezzo unitario: €%.2f, Totale: €%.2f\n",
                    item.getName(), item.getQuantity(), item.getPrice(), linePrice));
        }
        details.append(String.format("\nPrezzo totale: €%.2f", totalPrice));

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(details.toString())
                .setPositiveButton(positiveButtonText, (dialog, which) -> {
                    if (positiveAction != null) positiveAction.run();
                })
                .setNegativeButton(positiveAction != null ? "Annulla" : null, null)
                .show();
    }

    // Mostra un dialog per modificare il nome del gruppo
    private void showEditGroupDialog() {
        if (groupId == null) return;

        groupViewModel.getGroupById(groupId).observe(this, group -> {
            if (group == null) {
                Toast.makeText(this, "Gruppo non trovato", Toast.LENGTH_SHORT).show();
                return;
            }

            final EditText input = new EditText(this);
            input.setText(group.getGroupName());
            input.setPadding(50, 40, 50, 40);

            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Modifica Nome Gruppo")
                    .setView(input)
                    .setPositiveButton("Salva", (dialog, which) -> {
                        String newName = input.getText().toString().trim();
                        if (!newName.isEmpty() && !newName.equals(group.getGroupName())) {
                            groupViewModel.updateGroupName(groupId, newName)
                                    .addOnSuccessListener(unused -> {
                                        Toast.makeText(this, "Nome aggiornato!", Toast.LENGTH_SHORT).show();
                                        textViewGroupName.setText(newName);
                                    })
                                    .addOnFailureListener(e -> {
                                        Log.e(TAG, "Errore aggiornamento nome gruppo", e);
                                        Toast.makeText(this, "Errore durante il salvataggio", Toast.LENGTH_SHORT).show();
                                    });
                        }
                    })
                    .setNegativeButton("Annulla", null)
                    .show();
        });
    }

    // Conferma l'eliminazione del gruppo con un dialog
    private void confirmDeleteGroup() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Conferma Eliminazione")
                .setMessage("Sei sicuro di voler eliminare questo gruppo? L'operazione è irreversibile.")
                .setPositiveButton("Elimina", (dialog, which) -> {
                    groupViewModel.deleteGroup(groupId)
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(this, "Gruppo eliminato!", Toast.LENGTH_SHORT).show();
                                finish(); // Torna indietro
                            })
                            .addOnFailureListener(e -> {
                                Log.e(TAG, "Errore eliminazione gruppo", e);
                                Toast.makeText(this, "Errore durante l'eliminazione", Toast.LENGTH_SHORT).show();
                            });
                })
                .setNegativeButton("Annulla", null)
                .show();
    }

    // Gestione del tasto indietro nella barra delle azioni
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}