package it.unisannio.easylist.qrservice;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import it.unisannio.easylist.R;
import it.unisannio.easylist.common.FirebaseService;
import it.unisannio.easylist.flyerservice.ui.FlyerCategoriesActivity;
import it.unisannio.easylist.flyerservice.ui.FlyerProductsActivity;
import it.unisannio.easylist.groupservice.ui.UserGroupsActivity;
import it.unisannio.easylist.listservice.model.FirestoreItem;
import it.unisannio.easylist.listservice.model.FirestoreList;
import it.unisannio.easylist.listservice.ui.UserListActivity;

public class QrCodeGeneratorActivity extends AppCompatActivity {

    private ImageView qrImage;
    private Button generaQR;
    private Spinner spinnerQrLists;

    private FirebaseFirestore firestore;
    private FirebaseStorage storage;
    private String userUid;
    private String selectedListUid = null;

    private List<FirestoreList> userLists = new ArrayList<>();
    private ArrayAdapter<FirestoreList> spinnerAdapter;

    private JSONObject ultimoQrData = null;
    private String selectedFlyer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_generator);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        qrImage = findViewById(R.id.qrImageView);
        generaQR = findViewById(R.id.generateQRButton);
        spinnerQrLists = findViewById(R.id.spinnerQrLists);

        firestore = FirebaseService.getInstance().getFirestore();
        storage = FirebaseService.getInstance().getStorage();
        userUid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid()
                : null;

        selectedFlyer = getIntent().getStringExtra("selected_flyer");

        spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, userLists);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerQrLists.setAdapter(spinnerAdapter);

        loadUserLists();

        spinnerQrLists.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                FirestoreList selected = (FirestoreList) parent.getItemAtPosition(position);
                selectedListUid = selected.firestoreId;
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                selectedListUid = null;
            }
        });

        generaQR.setOnClickListener(v -> {
            if (selectedFlyer == null || selectedFlyer.isEmpty()) {
                Toast.makeText(this, "Errore: nessun volantino selezionato", Toast.LENGTH_SHORT).show();
                return;
            }

            String flyerFilename = selectedFlyer.replace(".pdf", "").trim() + ".json";
            Log.d("QR", "Trying to download: prices/" + flyerFilename);
            StorageReference ref = storage.getReference("prices/" + flyerFilename);

            ref.getBytes(1024 * 1024) // 1MB max
                    .addOnSuccessListener(bytes -> {
                        try {
                            String jsonString = new String(bytes, StandardCharsets.UTF_8);
                            JSONObject flatProducts = new JSONObject(jsonString);

                            Iterator<String> productKeys = flatProducts.keys();

                            if (!productKeys.hasNext()) {
                                Toast.makeText(this, "Nessun prodotto trovato", Toast.LENGTH_SHORT).show();
                                return;
                            }

                            String firstKey = productKeys.next(); // es. "latte parmalat - frigo"
                            double price = flatProducts.getDouble(firstKey);

                            // Split per ottenere categoria e marca se serve
                            String[] parts = firstKey.split(" ", 2); // ["latte", "parmalat - frigo"]
                            String category = parts.length > 0 ? parts[0] : "Altro";
                            String brand = parts.length > 1 ? parts[1] : firstKey;

                            JSONObject qrData = new JSONObject();
                            qrData.put("nome", category);
                            qrData.put("brand", brand);
                            qrData.put("prezzo", price);
                            qrData.put("quantita", 1);

                            ultimoQrData = qrData;
                            generaQRCode(qrData.toString());
                            salvaProdottoInFirestore(category + " - " + brand, price, 1);

                        } catch (Exception e) {
                            Log.e("QR", "Errore parsing JSON", e);
                            Toast.makeText(this, "Errore lettura prodotto", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> {
                        Log.e("QR", "Errore download JSON", e);
                        Toast.makeText(this, "Errore download prodotto", Toast.LENGTH_SHORT).show();
                    });
        });

        qrImage.setOnClickListener(v -> {
            if (ultimoQrData == null) {
                Toast.makeText(this, "Nessun QR generato", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                String nome = ultimoQrData.getString("nome");
                String brand = ultimoQrData.getString("brand");
                double prezzo = ultimoQrData.getDouble("prezzo");
                int quantita = ultimoQrData.getInt("quantita");

                salvaProdottoInFirestore(nome + " - " + brand, prezzo, quantita);
            } catch (Exception e) {
                Log.e("QR", "Errore lettura dati QR", e);
                Toast.makeText(this, "Errore lettura dati QR", Toast.LENGTH_SHORT).show();
            }
        });

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_qr);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            Intent intent = null;
            if (itemId == R.id.nav_qr) return true;
            else if (itemId == R.id.nav_categories) intent = new Intent(this, FlyerCategoriesActivity.class);
            else if (itemId == R.id.nav_products) intent = new Intent(this, FlyerProductsActivity.class);
            else if (itemId == R.id.nav_groups) intent = new Intent(this, UserGroupsActivity.class);
            else if (itemId == R.id.nav_lists) intent = new Intent(this, UserListActivity.class);

            if (intent != null) {
                intent.putExtra("user_uid", userUid);
                intent.putExtra("selected_flyer", selectedFlyer);
                startActivity(intent);
                return true;
            }
            return false;
        });
    }

    private void generaQRCode(String data) {
        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(data, BarcodeFormat.QR_CODE, 512, 512);
            Bitmap bitmap = toBitmap(matrix);
            qrImage.setImageBitmap(bitmap);
        } catch (WriterException e) {
            Log.e("QR", "Errore generazione QR", e);
        }
    }

    private Bitmap toBitmap(BitMatrix matrix) {
        int width = matrix.getWidth();
        int height = matrix.getHeight();
        Bitmap bmp = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                bmp.setPixel(x, y, matrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF);
            }
        }
        return bmp;
    }

    private void salvaProdottoInFirestore(String nome, double prezzo, int quantita) {
        if (userUid == null || selectedListUid == null) {
            Toast.makeText(this, "Seleziona una lista valida", Toast.LENGTH_SHORT).show();
            return;
        }

        String itemKey = nome.toLowerCase().trim();

        FirestoreItem item = new FirestoreItem(null, nome, itemKey, prezzo, quantita);

        firestore.collection("users")
                .document(userUid)
                .collection("lists")
                .document(selectedListUid)
                .collection("items")
                .add(item)
                .addOnSuccessListener(docRef ->
                        Toast.makeText(this, "Prodotto aggiunto alla lista!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> {
                    Log.e("QR", "Errore salvataggio prodotto", e);
                    Toast.makeText(this, "Errore salvataggio prodotto", Toast.LENGTH_SHORT).show();
                });
    }

    private void loadUserLists() {
        if (userUid == null) {
            Toast.makeText(this, "Utente non autenticato", Toast.LENGTH_SHORT).show();
            return;
        }

        firestore.collection("users")
                .document(userUid)
                .collection("lists")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    userLists.clear();
                    for (var doc : queryDocumentSnapshots) {
                        FirestoreList list = new FirestoreList(doc.getId(), doc.getString("name"));
                        userLists.add(list);
                    }
                    spinnerAdapter.notifyDataSetChanged();

                    if (!userLists.isEmpty()) {
                        selectedListUid = userLists.get(0).firestoreId;
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("QR", "Errore caricamento liste", e);
                    Toast.makeText(this, "Errore nel recupero delle liste", Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) finish();
        return super.onOptionsItemSelected(item);
    }
}