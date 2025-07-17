package it.unisannio.easylist.flyerservice.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.*;

import it.unisannio.easylist.R;
import it.unisannio.easylist.groupservice.ui.UserGroupsActivity;
import it.unisannio.easylist.listservice.ui.UserListActivity;
import it.unisannio.easylist.qrservice.QrCodeGeneratorActivity;

public class FlyerCategoriesActivity extends AppCompatActivity {

    // Questa activity mostra le categorie e i prodotti di un volantino selezionato
    private LinearLayout productsLayout;
    private String selectedFlyer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flyer_categories);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        productsLayout = findViewById(R.id.productsLayout);

        selectedFlyer = getIntent().getStringExtra("selected_flyer");

        // Nome file JSON corrispondente al volantino
        String pricesFile = selectedFlyer.replace(".pdf", ".json");


        loadProductList(pricesFile);

        //Imposta i bottoni
        Button btnGoToUserList = findViewById(R.id.btnGoToUserList);
        btnGoToUserList.setOnClickListener(v -> {
            String userUid = getIntent().getStringExtra("user_uid");
            String flyerListName = selectedFlyer.replace(".pdf", ""); // Nome della lista

            Intent intent = new Intent(FlyerCategoriesActivity.this, UserListActivity.class);
            intent.putExtra("user_uid", userUid);
            intent.putExtra("selected_flyer", selectedFlyer);
            intent.putExtra("selected_list_name", flyerListName);
            startActivity(intent);
        });

        //Imposta il BottomNavigationView
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        // Imposta la voce selezionata
        bottomNavigationView.setSelectedItemId(R.id.nav_categories);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_categories) {
                // Sono già in questa activity, non fare nulla
                return true;
            } else if (itemId == R.id.nav_products) {
                Intent intent = new Intent(this, FlyerProductsActivity.class);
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
            }else if (itemId == R.id.nav_groups) {
                Intent intent = new Intent(this, UserGroupsActivity.class);
                intent.putExtra("user_uid", getIntent().getStringExtra("user_uid"));
                intent.putExtra("selected_flyer", getIntent().getStringExtra("selected_flyer"));
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_qr) {
                Intent intent = new Intent(this, QrCodeGeneratorActivity.class);
                intent.putExtra("user_uid", getIntent().getStringExtra("user_uid"));
                intent.putExtra("selected_flyer", getIntent().getStringExtra("selected_flyer"));
                startActivity(intent);
                return true;
            }
            return false;
        });
    }

    // Gestione del tasto indietro nella barra delle azioni
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) finish();
        return super.onOptionsItemSelected(item);
    }

    // Carica la lista dei prodotti dal file JSON nel Firebase Storage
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

    // Mostra i prodotti nella UI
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
                        Snackbar.make(productsLayout, "Aggiunto: " + productName + " (" + brand + ")", Snackbar.LENGTH_LONG)
                                .setAction("Vai alla lista", view -> {
                                    Intent intent = new Intent(FlyerCategoriesActivity.this, UserListActivity.class);
                                    intent.putExtra("user_uid", userUid);
                                    intent.putExtra("selected_flyer", selectedFlyer);
                                    intent.putExtra("selected_list_name", flyerListName);
                                    startActivity(intent);
                                }).show();
                    });

                    row.addView(offerText);
                    row.addView(addButton);
                    productsLayout.addView(row);
                }
            }
        }
    }

    // Metodo da chiamare quando si preme il +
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

    // Normalizza la chiave per evitare problemi di ricerca
    // Rende tutto minuscolo, rimuove simboli strani e spazi multipli
    private String normalizeKey(String key) {
        return key.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]", " ")   // Rimuove simboli strani
                .replaceAll("\\s+", " ")       // Spazi multipli → singolo spazio
                .trim();
    }
}
