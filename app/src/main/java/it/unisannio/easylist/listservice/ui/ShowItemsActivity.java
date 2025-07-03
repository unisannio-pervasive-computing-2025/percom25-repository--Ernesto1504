package it.unisannio.easylist.listservice.ui;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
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

import java.util.LinkedList;

public class ShowItemsActivity extends AppCompatActivity {

    //Inizializza l'activity per mostrare gli item di una lista
    ListViewModel listViewModel;
    ItemAdapter itemAdapter;
    int currentListId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.show_items_layout);

        //Recupera l'id della lista associata agli item nella schermata
        currentListId = getIntent().getIntExtra(AddOrModifyListActivity.EXTRA_ID, AddOrModifyListActivity.DEFAULT_ID);

        //Nel caso in cui l'Activity venga invocata senza passare un id di lista valido
        if(currentListId < 0) showErrorDialogGuest();

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        listViewModel = new ViewModelProvider(this, new ListViewModelFactory(getApplication())).get(ListViewModel.class);

        TextView listNameText = findViewById(R.id.list_name_textview);
        EditText itemToAdd = findViewById(R.id.editTextItem);
        EditText quantityToAdd = findViewById(R.id.editTextQuantity);
        ImageButton addItemButton = findViewById(R.id.buttonAdd);
        RecyclerView itemRecyclerView = findViewById(R.id.recyclerViewItems);
        itemRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        listNameText.setText(getIntent().getStringExtra(AddOrModifyListActivity.EXTRA_NAME));

        //Inizializza l'adapter per la lista degli item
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
                if (item.quantità > 1) {
                    int newQuantity = item.quantità - 1;
                    listViewModel.updateQuantita(item.id, newQuantity);
                }
            }

        });

        itemRecyclerView.setAdapter(itemAdapter);

        //Osserva le modifiche alla lista degli item e aggiorna l'adapter
        listViewModel.getItemsForList(currentListId).observe(this, items -> itemAdapter.setItems(items));

        //Gestisce il pulsante per aggiungere un nuovo item
        addItemButton.setOnClickListener((View view) -> {
            String itemName = itemToAdd.getText().toString();
            if(!itemName.strip().equals("")){
                String quantity = quantityToAdd.getText().toString().strip();
                listViewModel.insert(new Item(itemName, currentListId, quantity.equals("") || quantity.equals("0") ? 1 : Integer.parseInt(quantity)));
            }
            itemToAdd.setText("");
            quantityToAdd.setText("");
        });

    }

    //Gestisce il pulsante di ritorno nella barra delle azioni
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home)  finish();
        return super.onOptionsItemSelected(item);
    }

    //Metodo per mostrare il dialog di modifica dell'oggetto
    private void showEditDialogGuest(Item item) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Modifica elemento");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        final EditText inputName = new EditText(this);
        inputName.setText(item.name);
        layout.addView(inputName);

        final EditText inputQuantity = new EditText(this);
        inputQuantity.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        inputQuantity.setHint("Quantità");
        inputQuantity.setText(String.valueOf(item.quantità));
        layout.addView(inputQuantity);

        builder.setView(layout);

        builder.setPositiveButton("OK", (dialog, which) -> {
            String newName = inputName.getText().toString().trim();
            int newQuantity = 1;
            try {
                newQuantity = Integer.parseInt(inputQuantity.getText().toString().trim());
            } catch (NumberFormatException e) {
                // Mantieni 0 se input non valido
            }
            if (!newName.isEmpty()) {
                listViewModel.update(item, newName);
                listViewModel.updateQuantita(item.id, newQuantity);
            }
        });

        builder.setNegativeButton("Annulla", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    //Metodo per mostrare un dialog di errore nel caso in cui l'activity venga invocata senza passare un id di lista valido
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
