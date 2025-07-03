package it.unisannio.easylist.flyerservice.ui;

import android.graphics.Matrix;
import android.graphics.PointF;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import org.json.JSONObject;

import it.unisannio.easylist.common.FirebaseService;
import it.unisannio.easylist.R;

public class MarketInfoActivity extends AppCompatActivity implements View.OnTouchListener {

    // Variabili per la visualizzazione delle informazioni del mercato
    private ImageView mapImageView;
    private TextView tvOpeningHours, tvAddress;
    private Button btnZoomIn, btnZoomOut;

    // Variabile per la visualizzazione del caricamento
    private ProgressBar progressBar;
    // Variabili per la gestione del tocco e dello zoom dell'immagine della mappa
    private Matrix matrix = new Matrix();
    private Matrix savedMatrix = new Matrix();

    // Modalità di interazione con l'immagine
    private enum Mode { NONE, DRAG }
    private Mode mode = Mode.NONE;

    // Punto di partenza per il drag
    private PointF startPoint = new PointF();

    // Variabili per la gestione dello zoom
    private float scale = 1f;
    private final float MAX_SCALE = 5f;
    private final float MIN_SCALE = 1f;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_market_info);

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Inizializzazione delle viste
        mapImageView = findViewById(R.id.mapImageView);
        mapImageView.setScaleType(ImageView.ScaleType.MATRIX);
        mapImageView.setImageMatrix(matrix);
        mapImageView.setOnTouchListener(this);

        tvOpeningHours = findViewById(R.id.tvOpeningHours);
        tvAddress = findViewById(R.id.tvAddress);
        progressBar = findViewById(R.id.progressBar);

        // Inizializzazione dei bottoni per lo zoom
        btnZoomIn = findViewById(R.id.btnZoomIn);
        btnZoomOut = findViewById(R.id.btnZoomOut);

        btnZoomIn.setOnClickListener(v -> zoomImage(1.25f));
        btnZoomOut.setOnClickListener(v -> zoomImage(0.8f));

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

    // Metodo per gestire lo zoom dell'immagine
    private void zoomImage(float scaleFactor) {
        float newScale = scale * scaleFactor;
        if (newScale < MIN_SCALE) newScale = MIN_SCALE;
        if (newScale > MAX_SCALE) newScale = MAX_SCALE;

        float factor = newScale / scale;
        scale = newScale;

        float px = mapImageView.getWidth() / 2f;
        float py = mapImageView.getHeight() / 2f;

        matrix.postScale(factor, factor, px, py);
        mapImageView.setImageMatrix(matrix);
    }

    // Gestione degli eventi di tocco per il drag dell'immagine
    @Override
    public boolean onTouch(View v, MotionEvent event) {
        switch (event.getAction() & MotionEvent.ACTION_MASK) {
            case MotionEvent.ACTION_DOWN:
                savedMatrix.set(matrix);
                startPoint.set(event.getX(), event.getY());
                mode = Mode.DRAG;
                break;

            case MotionEvent.ACTION_MOVE:
                if (mode == Mode.DRAG) {
                    matrix.set(savedMatrix);
                    float dx = event.getX() - startPoint.x;
                    float dy = event.getY() - startPoint.y;
                    matrix.postTranslate(dx, dy);
                    mapImageView.setImageMatrix(matrix);
                }
                break;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP:
                mode = Mode.NONE;
                break;
        }
        return true; // consume event
    }

    // Metodo per caricare le informazioni del supermercato da Firebase Storage
    private void loadMarketInfo(String flyerBaseName) {
        progressBar.setVisibility(View.VISIBLE);

        FirebaseStorage storage = FirebaseService.getInstance().getStorage();
        StorageReference jsonRef = storage.getReference("market_info/" + flyerBaseName + ".json");

        jsonRef.getBytes(1024 * 1024)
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

    // Metodo per caricare l'immagine della mappa dal percorso specificato
    private void loadMapImage(String pathInStorage) {
        FirebaseStorage storage = FirebaseService.getInstance().getStorage();
        StorageReference mapRef = storage.getReference(pathInStorage);

        mapRef.getDownloadUrl().addOnSuccessListener(uri -> {
            Glide.with(this)
                    .load(uri)
                    .into(mapImageView);
            mapImageView.setVisibility(View.VISIBLE);
            progressBar.setVisibility(View.GONE);
            // Reset matrix on image load
            matrix.reset();
            scale = 1f;
            mapImageView.setImageMatrix(matrix);
        }).addOnFailureListener(e -> {
            progressBar.setVisibility(View.GONE);
            mapImageView.setVisibility(View.GONE);
            Toast.makeText(this, "Errore caricamento mappa: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    // Gestione del pulsante di ritorno nella ActionBar
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}