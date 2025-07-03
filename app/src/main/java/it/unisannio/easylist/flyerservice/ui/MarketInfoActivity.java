package it.unisannio.easylist.flyerservice.ui;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.ListResult;
import com.google.firebase.storage.StorageReference;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import it.unisannio.easylist.common.FirebaseService;
import it.unisannio.easylist.R;

public class MarketInfoActivity extends AppCompatActivity {

    private ImageView mapImageView;
    private TextView tvOpeningHours, tvAddress;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_market_info);

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        mapImageView = findViewById(R.id.mapImageView);
        tvOpeningHours = findViewById(R.id.tvOpeningHours);
        tvAddress = findViewById(R.id.tvAddress);
        progressBar = findViewById(R.id.progressBar);

        String selectedFlyer = getIntent().getStringExtra("selected_flyer");
        if (selectedFlyer == null || selectedFlyer.isEmpty()) {
            Toast.makeText(this, "Nessun volantino selezionato", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String baseName = selectedFlyer.contains(".") ? selectedFlyer.substring(0, selectedFlyer.lastIndexOf('.')) : selectedFlyer;

        loadMarketInfo(baseName);
        getSupportActionBar().setTitle("Info Mercato - " + baseName);
    }

    private void loadMarketInfo(String flyerBaseName) {
        progressBar.setVisibility(View.VISIBLE);

        FirebaseStorage storage = FirebaseService.getInstance().getStorage();
        StorageReference jsonRef = storage.getReference("market_info/" + flyerBaseName + ".json");

        jsonRef.getBytes(1024 * 1024) // max 1MB
                .addOnSuccessListener(bytes -> {
                    String jsonString = new String(bytes);
                    try {
                        JSONObject json = new JSONObject(jsonString);

                        String openingHours = json.optString("opening_hours", "Orari non disponibili");
                        String address = json.optString("address", "Indirizzo non disponibile");
                        String mapImagePath = json.optString("map_image");

                        tvOpeningHours.setText(openingHours);
                        tvAddress.setText(address);

                        if (mapImagePath != null && !mapImagePath.isEmpty()) {
                            loadMapImage(mapImagePath);
                        } else {
                            progressBar.setVisibility(View.GONE);
                            mapImageView.setVisibility(View.GONE);
                        }

                    } catch (Exception e) {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(this, "Errore parsing dati: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Errore caricamento dati mercato: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void loadMapImage(String pathInStorage) {
        FirebaseStorage storage = FirebaseService.getInstance().getStorage();
        StorageReference mapRef = storage.getReference(pathInStorage);

        mapRef.getDownloadUrl().addOnSuccessListener(uri -> {
            Glide.with(this)
                    .load(uri)
                    .into(mapImageView);
            mapImageView.setVisibility(View.VISIBLE);
            progressBar.setVisibility(View.GONE);
        }).addOnFailureListener(e -> {
            progressBar.setVisibility(View.GONE);
            mapImageView.setVisibility(View.GONE);
            Toast.makeText(this, "Errore caricamento mappa: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}