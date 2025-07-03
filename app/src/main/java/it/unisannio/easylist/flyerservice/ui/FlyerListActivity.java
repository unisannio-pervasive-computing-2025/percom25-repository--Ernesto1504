package it.unisannio.easylist.flyerservice.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import java.util.ArrayList;
import java.util.List;

import it.unisannio.easylist.R;
import it.unisannio.easylist.flyerservice.viewmodel.FlyerListViewModel;

public class FlyerListActivity extends AppCompatActivity {

    // Variabili per la visualizzazione della lista dei volantini
    private ListView listViewFlyers;
    private List<String> flyerNames = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private FlyerListViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flyer_list);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        listViewFlyers = findViewById(R.id.listViewFlyers);

        // Inizializzazione dell'adapter per la ListView
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, flyerNames);
        listViewFlyers.setAdapter(adapter);

        // Inizializzazione del ViewModel per ottenere i nomi dei volantini
        viewModel = new ViewModelProvider(this).get(FlyerListViewModel.class);
        viewModel.getFlyerNames().observe(this, names -> {
            if (names != null) {
                flyerNames.clear();
                flyerNames.addAll(names);
                adapter.notifyDataSetChanged();
            } else {
                Toast.makeText(this, "Errore caricamento volantini.", Toast.LENGTH_LONG).show();
            }
        });

        // Impostazione del listener per la selezione di un volantino
        listViewFlyers.setOnItemClickListener((parent, view, position, id) -> {
            String selectedFlyer = flyerNames.get(position);
            Intent intent = new Intent(FlyerListActivity.this, FlyerProductsActivity.class);
            intent.putExtra("user_uid", getIntent().getStringExtra("user_uid"));
            intent.putExtra("selected_flyer", selectedFlyer);
            startActivity(intent);
        });
    }

    // Gestione del pulsante di ritorno nella ActionBar
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) finish();
        return super.onOptionsItemSelected(item);
    }
}
