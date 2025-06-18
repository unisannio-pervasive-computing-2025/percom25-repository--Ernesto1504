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
    private String selectedFlyer;
    private WebView webViewFlyer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flyer_products);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        productsLayout = findViewById(R.id.productsLayout);
        selectedFlyer = getIntent().getStringExtra("selected_flyer");
        webViewFlyer = findViewById(R.id.webViewFlyer);

        // Nome file JSON corrispondente al volantino
        String pricesFile = selectedFlyer.replace(".pdf", ".json");

        loadProductList(pricesFile);

        String selectedFlyer = getIntent().getStringExtra("selected_flyer");
        if (selectedFlyer != null && !selectedFlyer.isEmpty()) {
            if (selectedFlyer.endsWith(".pdf")) {
                mostraVolantinoPDF(selectedFlyer);
            } else {
                Toast.makeText(this, "Formato volantino non supportato: " + selectedFlyer, Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Nessun volantino selezionato", Toast.LENGTH_SHORT).show();
        }

        Button btnGoToUserList = findViewById(R.id.btnGoToUserList);
        btnGoToUserList.setOnClickListener(v -> {
            String userUid = getIntent().getStringExtra("user_uid");
            String flyerListName = selectedFlyer.replace(".pdf", ""); // Nome della lista

            Intent intent = new Intent(FlyerProductsActivity.this, UserListActivity.class);
            intent.putExtra("user_uid", userUid);
            intent.putExtra("selected_flyer", selectedFlyer);
            intent.putExtra("selected_list_name", flyerListName);
            startActivity(intent);
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) finish();
        return super.onOptionsItemSelected(item);
    }

    private void loadProductList(String pricesFile) {
        FirebaseStorage storage = FirebaseStorage.getInstance();
        StorageReference prezziRef = storage.getReference("prices/" + pricesFile);

        prezziRef.getBytes(1024 * 1024)
                .addOnSuccessListener(bytes -> {
                    try {
                        String json = new String(bytes, StandardCharsets.UTF_8);
                        JSONObject jsonObject = new JSONObject(json);

                        Map<String, Map<String, List<String>>> categoryMap = new HashMap<>();
                        String category = "Prodotti";
                        categoryMap.putIfAbsent(category, new HashMap<>());
                        Map<String, List<String>> products = categoryMap.get(category);

                        Iterator<String> keys = jsonObject.keys();
                        while (keys.hasNext()) {
                            String key = keys.next(); // es: "uova bio coop"
                            double price = jsonObject.getDouble(key);

                            // Prendi la prima parola come prodotto, il resto come brand
                            int idx = key.indexOf(" ");
                            if (idx == -1) continue; // formato non valido
                            String productName = key.substring(0, idx);
                            String brand = key.substring(idx + 1);

                            String offer = brand + " - €" + price;
                            products.putIfAbsent(productName, new ArrayList<>());
                            products.get(productName).add(offer);
                        }

                        showProducts(categoryMap);

                    } catch (Exception e) {
                        Toast.makeText(this, "Errore nel parsing JSON", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Errore nel caricamento prodotti", Toast.LENGTH_SHORT).show();
                });
    }

    private void showProducts(Map<String, Map<String, List<String>>> categoryMap) {
        String userUid = getIntent().getStringExtra("user_uid");

        for (Map.Entry<String, Map<String, List<String>>> categoryEntry : categoryMap.entrySet()) {
            String category = categoryEntry.getKey();
            Map<String, List<String>> products = categoryEntry.getValue();

            TextView categoryTitle = new TextView(this);
            categoryTitle.setText(category);
            categoryTitle.setTextSize(20);
            categoryTitle.setPadding(0, 20, 0, 10);
            productsLayout.addView(categoryTitle);

            for (Map.Entry<String, List<String>> productEntry : products.entrySet()) {
                String productName = productEntry.getKey();
                List<String> offers = productEntry.getValue();

                TextView productTitle = new TextView(this);
                productTitle.setText("- " + productName);
                productTitle.setTextSize(18);
                productTitle.setPadding(0, 10, 0, 5);
                productsLayout.addView(productTitle);

                for (String offerInfo : offers) {
                    LinearLayout row = new LinearLayout(this);
                    row.setOrientation(LinearLayout.HORIZONTAL);

                    TextView offerText = new TextView(this);
                    offerText.setText("    " + offerInfo);
                    offerText.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

                    Button addButton = new Button(this);
                    addButton.setText("+");
                    addButton.setOnClickListener(v -> {
                        String brand = offerInfo.split(" - €")[0];
                        double price = Double.parseDouble(offerInfo.split(" - €")[1]);

                        String flyerListName = selectedFlyer.replace(".pdf", "");
                        addProductToUserList(flyerListName, userUid, productName + " (" + brand + ")", 1, price);
                        Toast.makeText(FlyerProductsActivity.this, "Aggiunto: " + productName + " (" + brand + ")", Toast.LENGTH_SHORT).show();
                    });

                    row.addView(offerText);
                    row.addView(addButton);
                    productsLayout.addView(row);
                }
            }
        }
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

    // Metodo da chiamare quando premi il +
    private void addProductToUserList(String flyerName, String userUid, String productName, int quantity, double price) {
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();

        // 1. Cerca se esiste già una lista con quel nome
        firestore.collection("users").document(userUid)
                .collection("lists")
                .whereEqualTo("name", flyerName)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    String listId;
                    if (!querySnapshot.isEmpty()) {
                        // Lista già esistente
                        listId = querySnapshot.getDocuments().get(0).getId();
                        addItemToList(firestore, userUid, listId, productName, quantity, price);
                    } else {
                        // Crea la lista
                        Map<String, Object> data = new HashMap<>();
                        data.put("name", flyerName);
                        firestore.collection("users").document(userUid)
                                .collection("lists")
                                .add(data)
                                .addOnSuccessListener(docRef -> {
                                    addItemToList(firestore, userUid, docRef.getId(), productName, quantity, price);
                                });
                    }
                });
    }

    // Metodo di supporto per aggiungere l'item
    private void addItemToList(FirebaseFirestore firestore, String userUid, String listId, String productName, int quantity, double price) {
        Map<String, Object> item = new HashMap<>();
        item.put("name", productName);                          // "uova (Bio Coop)"
        item.put("itemKey", normalizeKey(productName));         // "uova bio coop"
        item.put("quantity", quantity);
        item.put("price", price);

        firestore.collection("users").document(userUid)
                .collection("lists").document(listId)
                .collection("items")
                .add(item);
    }


    private String normalizeKey(String key) {
        return key.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]", " ")   // Rimuove simboli strani
                .replaceAll("\\s+", " ")       // Spazi multipli → singolo spazio
                .trim();
    }
}
