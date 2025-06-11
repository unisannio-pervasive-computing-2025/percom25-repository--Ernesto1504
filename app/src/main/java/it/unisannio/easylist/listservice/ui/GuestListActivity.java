package it.unisannio.easylist.listservice.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.*;

import it.unisannio.easylist.R;
import it.unisannio.easylist.listservice.adapter.ItemAdapter;
import it.unisannio.easylist.listservice.model.*;
import it.unisannio.easylist.listservice.viewmodel.ListViewModel;
import it.unisannio.easylist.listservice.viewmodel.ListViewModelFactory;

public class GuestListActivity extends AppCompatActivity {

    private ListViewModel listViewModel; //ViewModel per gestire gli oggetti Item
    private ItemAdapter guestAdapter; //Adapter per gli oggetti Item

    private int selectedListId = -1; //Id della lista selezionata
    private Spinner spinnerLists; //Spinner per selezionare le liste
    private EditText editTextItem; //EditText per inserire gli oggetti Item
    private EditText editTextListName; //EditText per inserire i nomi delle liste

    private List<ListEntity> localListsGuest = new ArrayList<>(); //Lista delle liste
    private ArrayAdapter<ListEntity> spinnerAdapterGuest; //Adapter per il spinner delle liste

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        //Inizializzazione del ViewModel
        ListViewModelFactory factory = new ListViewModelFactory(getApplication());
        listViewModel = new ViewModelProvider(this, factory).get(ListViewModel.class);

        //Inizializzazione delle view
        spinnerLists = findViewById(R.id.spinnerLists);
        editTextItem = findViewById(R.id.editTextItem);
        editTextListName = findViewById(R.id.editTextListName);
        Button buttonAdd = findViewById(R.id.buttonAdd);
        Button buttonCreateList = findViewById(R.id.buttonCreateList);
        Button buttonRenameList = findViewById(R.id.buttonRenameList);
        Button buttonDeleteList = findViewById(R.id.buttonDeleteList);
        RecyclerView recyclerView = findViewById(R.id.recyclerViewItems);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        //Inizializzazione dell'adapter
        guestAdapter = new ItemAdapter(new ArrayList<>(), new ItemAdapter.OnItemInteractionListener() {
            @Override
            public void onEdit(Item item) {
                showEditDialogGuest(item);
            }

            @Override
            public void onDelete(Item item) {
                listViewModel.delete(item);
            }

            @Override
            public void onIncreaseQuantity(Item item) {
                int newQuantity = item.quantità + 1;
                listViewModel.updateQuantita(item.id, newQuantity);
            }

            @Override
            public void onDecreaseQuantity(Item item) {
                if (item.quantità > 0) {
                    int newQuantity = item.quantità - 1;
                    listViewModel.updateQuantita(item.id, newQuantity);
                }
            }
        });
        recyclerView.setAdapter(guestAdapter);

        //Inizializzazione del spinner delle liste
        listViewModel.getAllLists().observe(this, lists -> {
            localListsGuest.clear();
            localListsGuest.addAll(lists);
            if (spinnerAdapterGuest == null) {
                spinnerAdapterGuest = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, localListsGuest);
                spinnerAdapterGuest.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerLists.setAdapter(spinnerAdapterGuest);
            } else {
                spinnerAdapterGuest.notifyDataSetChanged();
            }
            if (!localListsGuest.isEmpty()) {
                if (selectedListId == -1 || !containsListId(selectedListId)) {
                    spinnerLists.setSelection(0);
                }
            } else {
                selectedListId = -1;
                guestAdapter.setItems(new ArrayList<>());
            }
        });

        listViewModel.getItems().observe(this, items -> guestAdapter.setItems(items));

        //Inizializzazione del spinner delle liste
        spinnerLists.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                ListEntity selected = (ListEntity) parent.getItemAtPosition(position);
                selectedListId = selected.id;
                listViewModel.loadItemsForList(selectedListId);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        //Inizializzazione del pulsante per aggiungere una lista
        buttonCreateList.setOnClickListener(v -> {
            String listName = editTextListName.getText().toString().trim();
            if (!listName.isEmpty()) {
                listViewModel.insertList(new ListEntity(listName));
                editTextListName.setText("");
            }
        });

        //Inizializzazione del pulsante per aggiungere un oggetto
        buttonAdd.setOnClickListener(v -> {
            String itemName = editTextItem.getText().toString().trim();
            if (!itemName.isEmpty()) {
                if (selectedListId != -1) {
                    listViewModel.insert(new Item(itemName, selectedListId, 0));
                } else {
                    Toast.makeText(this, "Seleziona una lista", Toast.LENGTH_SHORT).show();
                }
                editTextItem.setText("");
            }
        });

        buttonRenameList.setOnClickListener(v -> {
            if (selectedListId != -1) {
                ListEntity selectedList = getListById(selectedListId);
                if (selectedList != null) showEditListDialog(selectedList);
            } else {
                Toast.makeText(this, "Nessuna lista selezionata", Toast.LENGTH_SHORT).show();
            }
        });

        buttonDeleteList.setOnClickListener(v -> {
            if (selectedListId != -1) {
                ListEntity selectedList = getListById(selectedListId);
                if (selectedList != null) {
                    listViewModel.deleteList(selectedList);
                    selectedListId = -1;
                }
            } else {
                Toast.makeText(this, "Nessuna lista selezionata", Toast.LENGTH_SHORT).show();
            }
        });
    }

    //Metodo per mostrare il dialog di modifica dell'oggetto
    private void showEditDialogGuest(Item item) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Modifica elemento");
        final EditText input = new EditText(this);
        input.setText(item.name);
        builder.setView(input);
        builder.setPositiveButton("OK", (dialog, which) -> {
            String newName = input.getText().toString().trim();
            if (!newName.isEmpty()) {
                listViewModel.update(item, newName);
            }
        });
        builder.setNegativeButton("Annulla", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void showEditListDialog(ListEntity list) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Modifica nome lista");
        final EditText input = new EditText(this);
        input.setText(list.name);
        builder.setView(input);
        builder.setPositiveButton("OK", (dialog, which) -> {
            String newName = input.getText().toString().trim();
            if (!newName.isEmpty()) {
                listViewModel.updateListName(list.id, newName);
            }
        });
        builder.setNegativeButton("Annulla", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private boolean containsListId(int id) {
        for (ListEntity list : localListsGuest) {
            if (list.id == id) return true;
        }
        return false;
    }

    private ListEntity getListById(int id) {
        for (ListEntity list : localListsGuest) {
            if (list.id == id) return list;
        }
        return null;
    }
}
