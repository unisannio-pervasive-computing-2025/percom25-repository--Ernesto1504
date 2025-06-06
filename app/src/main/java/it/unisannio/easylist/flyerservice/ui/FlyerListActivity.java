package it.unisannio.easylist.flyerservice.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.List;

import it.unisannio.easylist.R;
import it.unisannio.easylist.listservice.ui.UserListActivity;

public class FlyerListActivity extends AppCompatActivity{
    private ListView listViewFlyers;
    private List<String> flyerNames = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flyer_list);

        listViewFlyers = findViewById(R.id.listViewFlyers);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, flyerNames);
        listViewFlyers.setAdapter(adapter);

        // Firebase Storage con emulator
        FirebaseStorage storage = FirebaseStorage.getInstance();
        storage.useEmulator("10.0.2.2", 9199);  // porta emulator storage

        StorageReference flyersRef = storage.getReference("flyers");

        // Lista tutti i file sotto "flyers/"
        flyersRef.listAll().addOnSuccessListener(listResult -> {
            flyerNames.clear();
            listResult.getItems().forEach(item -> {
                flyerNames.add(item.getName());
            });
            adapter.notifyDataSetChanged();
        }).addOnFailureListener(e -> {
            Toast.makeText(FlyerListActivity.this, "Errore caricamento volantini: " + e.getMessage(), Toast.LENGTH_LONG).show();
        });

        listViewFlyers.setOnItemClickListener((parent, view, position, id) -> {
            String selectedFlyer = flyerNames.get(position);

            Intent intent = new Intent(FlyerListActivity.this, UserListActivity.class);
            intent.putExtra("user_uid", getIntent().getStringExtra("user_uid")); // passa userUid se serve
            intent.putExtra("selected_flyer", selectedFlyer);
            startActivity(intent);
        });
    }
}
