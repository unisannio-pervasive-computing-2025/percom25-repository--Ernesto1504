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
import it.unisannio.easylist.listservice.ui.UserListActivity;

public class FlyerListActivity extends AppCompatActivity {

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
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, flyerNames);
        listViewFlyers.setAdapter(adapter);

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

        listViewFlyers.setOnItemClickListener((parent, view, position, id) -> {
            String selectedFlyer = flyerNames.get(position);
            Intent intent = new Intent(FlyerListActivity.this, FlyerProductsActivity.class);
            intent.putExtra("user_uid", getIntent().getStringExtra("user_uid"));
            intent.putExtra("selected_flyer", selectedFlyer);
            startActivity(intent);
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) finish();
        return super.onOptionsItemSelected(item);
    }
}
