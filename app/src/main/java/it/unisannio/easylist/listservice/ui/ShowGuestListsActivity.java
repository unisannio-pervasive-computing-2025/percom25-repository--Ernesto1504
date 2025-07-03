package it.unisannio.easylist.listservice.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.LinkedList;

import it.unisannio.easylist.R;
import it.unisannio.easylist.listservice.adapter.GenericListAdapter;
import it.unisannio.easylist.listservice.model.ListEntity;
import it.unisannio.easylist.listservice.viewmodel.ListViewModel;
import it.unisannio.easylist.listservice.viewmodel.ListViewModelFactory;

public class ShowGuestListsActivity extends AppCompatActivity {

    //Inizializza l'activity per mostrare le liste degli ospiti
    private ListViewModel listViewModel;
    private GenericListAdapter adapter;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.show_lists_layout);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Inizializza i componenti dell'interfaccia utente
        FloatingActionButton addListButton = findViewById(R.id.add_list_button);
        RecyclerView listsRecyclerView = findViewById(R.id.list_recycler_view);
        listsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        this.listViewModel = new ViewModelProvider(this, new ListViewModelFactory(getApplication())).get(ListViewModel.class);

        // Inizializza l'adapter per la lista delle liste
        this.adapter = new GenericListAdapter(new LinkedList<>(), new GenericListAdapter.OnListInteractionListener() {
            @Override
            public void onListClick(ListEntity list) {
                Intent toItemsActivity = new Intent(getApplicationContext(), ShowItemsActivity.class);
                toItemsActivity.putExtra(AddOrModifyListActivity.EXTRA_ID, list.id);
                toItemsActivity.putExtra(AddOrModifyListActivity.EXTRA_NAME, list.name);
                startActivity(toItemsActivity);
            }

            @Override
            public void onEdit(ListEntity list) {
                Intent toModifyListActivity = new Intent(getApplicationContext(), AddOrModifyListActivity.class);
                toModifyListActivity.putExtra(AddOrModifyListActivity.EXTRA_OP, AddOrModifyListActivity.EDIT_OP);
                toModifyListActivity.putExtra(AddOrModifyListActivity.EXTRA_ID, list.id);
                toModifyListActivity.putExtra(AddOrModifyListActivity.EXTRA_NAME, list.name);
                startActivity(toModifyListActivity);
            }

            @Override
            public void onDelete(ListEntity list) {
                listViewModel.deleteList(list);
            }
        });
        listsRecyclerView.setAdapter(this.adapter);

        // Osserva le modifiche alla lista delle liste e aggiorna l'adapter
        this.listViewModel.getAllLists().observe(this, listEntities -> adapter.setLists(listEntities));

        // Gestisce il pulsante per aggiungere una nuova lista
        addListButton.setOnClickListener((View view) -> {
            Intent toAddListAct = new Intent(this, AddOrModifyListActivity.class);
            toAddListAct.putExtra(AddOrModifyListActivity.EXTRA_OP, AddOrModifyListActivity.CREATE_OP);
            startActivity(toAddListAct);
        });
    }

    // Gestisce il pulsante di ritorno nella barra delle azioni
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) finish();
        return super.onOptionsItemSelected(item);
    }
}
