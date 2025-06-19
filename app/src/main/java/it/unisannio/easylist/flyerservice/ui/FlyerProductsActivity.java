package it.unisannio.easylist.flyerservice.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.webkit.WebView;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

import it.unisannio.easylist.R;
import it.unisannio.easylist.listservice.ui.UserListActivity;

public class FlyerProductsActivity extends AppCompatActivity {

    private LinearLayout productsLayout;
    private WebView webViewFlyer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flyer_products);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        String selectedFlyer = getIntent().getStringExtra("selected_flyer");
        webViewFlyer = findViewById(R.id.webViewFlyer);

        if (selectedFlyer != null && !selectedFlyer.isEmpty()) {
            if (selectedFlyer.endsWith(".pdf")) {
                mostraVolantinoPDF(selectedFlyer);
            } else {
                Toast.makeText(this, "Formato volantino non supportato: " + selectedFlyer, Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Nessun volantino selezionato", Toast.LENGTH_SHORT).show();
        }

        Button btnGoToCategories = findViewById(R.id.btnGoToCategories);
        btnGoToCategories.setOnClickListener(v -> {
            String userUid = getIntent().getStringExtra("user_uid");
            String flyerListName = selectedFlyer.replace(".pdf", ""); // Nome della lista

            Intent intent = new Intent(FlyerProductsActivity.this, FlyerCategoriesActivity.class);
            intent.putExtra("user_uid", userUid);
            intent.putExtra("selected_flyer", selectedFlyer);
            intent.putExtra("selected_list_name", flyerListName);
            startActivity(intent);
        });

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        // Imposta la voce selezionata
        bottomNavigationView.setSelectedItemId(R.id.nav_products);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_products) {
                // Sei già qui, non fare nulla
                return true;
            } else if (itemId == R.id.nav_categories) {
                Intent intent = new Intent(this, FlyerCategoriesActivity.class);
                intent.putExtra("user_uid", getIntent().getStringExtra("user_uid"));
                intent.putExtra("selected_flyer", getIntent().getStringExtra("selected_flyer"));
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_lists) {
                Intent intent = new Intent(this, UserListActivity.class);
                intent.putExtra("user_uid", getIntent().getStringExtra("user_uid"));
                intent.putExtra("selected_flyer", getIntent().getStringExtra("selected_flyer"));
                startActivity(intent);
                return true;
            }
            return false;
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) finish();
        return super.onOptionsItemSelected(item);
    }

    private void mostraVolantinoPDF(String fileName) {
        FirebaseStorage storage = FirebaseStorage.getInstance();

        StorageReference pdfRef = storage.getReference("flyers/" + fileName);

        ImageView flyerView = findViewById(R.id.imageViewFlyer);
        if (flyerView != null) flyerView.setVisibility(View.GONE);

        webViewFlyer.setVisibility(View.VISIBLE);
        webViewFlyer.getSettings().setJavaScriptEnabled(true);
        webViewFlyer.getSettings().setAllowFileAccess(true);
        webViewFlyer.getSettings().setAllowUniversalAccessFromFileURLs(true);
        webViewFlyer.getSettings().setBuiltInZoomControls(true);
        webViewFlyer.getSettings().setDisplayZoomControls(false);
        webViewFlyer.getSettings().setLoadWithOverviewMode(true);
        webViewFlyer.getSettings().setUseWideViewPort(true);

        webViewFlyer.evaluateJavascript("PDFViewerApplication.pdfViewer.currentScaleValue = 'page-width';", null);

        try {
            File localFile = File.createTempFile("volantino", ".pdf");
            pdfRef.getFile(localFile)
                    .addOnSuccessListener(taskSnapshot -> {
                        String pdfPath = "file://" + localFile.getAbsolutePath();
                        String viewerUrl = "file:///android_asset/pdfjs/web/viewer.html?file=" + Uri.encode(pdfPath);
                        webViewFlyer.loadUrl(viewerUrl);
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Errore download PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        } catch (IOException e) {
            Toast.makeText(this, "Errore creazione file: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

}
