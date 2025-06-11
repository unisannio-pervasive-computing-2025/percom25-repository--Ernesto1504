package it.unisannio.easylist.listservice.ui;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import it.unisannio.easylist.R;
import it.unisannio.easylist.listservice.adapter.ItemAdapter;
import it.unisannio.easylist.listservice.model.Item;
import it.unisannio.easylist.listservice.viewmodel.ListViewModel;
import it.unisannio.easylist.listservice.viewmodel.ListViewModelFactory;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.LinkedList;

public class ShowItemsActivity extends AppCompatActivity {

    ListViewModel listViewModel;
    ItemAdapter itemAdapter;
    int currentListId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.show_items_layout);

        //recupera l'id della lista associata agli item nella schermata
        currentListId = getIntent().getIntExtra(AddOrModifyListActivity.EXTRA_ID, AddOrModifyListActivity.DEFAULT_ID);

        //Nel caso in cui l'Activity venga invocata senza passare un id di lista valido
        if(currentListId < 0) showErrorDialogGuest();

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        listViewModel = new ViewModelProvider(this, new ListViewModelFactory(getApplication())).get(ListViewModel.class);

        TextView listNameText = findViewById(R.id.list_name_textview);
        EditText itemToAdd = findViewById(R.id.editTextItem);
        ImageButton addItemButton = findViewById(R.id.buttonAdd);
        RecyclerView itemRecyclerView = findViewById(R.id.recyclerViewItems);
        itemRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        listNameText.setText(getIntent().getStringExtra(AddOrModifyListActivity.EXTRA_NAME));

        itemAdapter = new ItemAdapter(new LinkedList<>(), new ItemAdapter.OnItemInteractionListener() {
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

        itemRecyclerView.setAdapter(itemAdapter);

        listViewModel.getItemsForList(currentListId).observe(this, items -> itemAdapter.setItems(items));

        addItemButton.setOnClickListener((View view) -> {
            String itemName = itemToAdd.getText().toString();
            if(!itemName.strip().equals("")){
                listViewModel.insert(new Item(itemName, currentListId, 1));
            }
            itemToAdd.setText("");
        });

    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home)  finish();
        return super.onOptionsItemSelected(item);
    }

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

    private void showErrorDialogGuest() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Errore");
        final TextView errorOutput = new TextView(this);
        errorOutput.setText("La lista selezionata è inesistente");
        errorOutput.setTextSize(20);
        builder.setView(errorOutput);
        builder.setPositiveButton("OK", (dialog, which) -> {
            finish();
        });
        builder.show();
    }
}
