package it.unisannio.studenti.barbato4.e.spesa.ui;

import android.content.Intent; //libreria per gestire l'intent tra activity
import android.os.Bundle; //libreria per gestire lo stato dell'applicazione
import android.widget.*; //libreria per gestire gli elementi di interfaccia utente
import androidx.appcompat.app.AppCompatActivity; //libreria per gestire l'activity
import androidx.recyclerview.widget.LinearLayoutManager; //libreria per gestire le liste linearemente
import androidx.recyclerview.widget.RecyclerView; //libreria per gestire le liste
import androidx.room.Room; //libreria per gestire il database Room

import it.unisannio.studenti.barbato4.e.spesa.R;
import it.unisannio.studenti.barbato4.e.spesa.adapter.ItemAdapter;
import it.unisannio.studenti.barbato4.e.spesa.model.Item;
import it.unisannio.studenti.barbato4.e.spesa.data.*;
import com.google.firebase.database.*; //libreria per gestire il database Firebase
import com.google.firebase.auth.*; //libreria per gestire l'autenticazione Firebase

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

//classe per gestire l'activity principale dell'applicazione per gli utenti registrati come ospite
public class GuestHomeActivity extends AppCompatActivity {

    DatabaseReference dbRef; //oggetto per gestire il database Firebase
    FirebaseAuth mAuth; //oggetto per gestire l'autenticazione Firebase
    ArrayList<Item> itemList = new ArrayList<>(); //lista di oggetti Item
    ItemAdapter adapter; //adapter per la visualizzazione della lista
    EditText inputField; //input per inserire un nuovo elemento nella lista
    Button addBtn, viewListBtn, backButton; //bottoni per gestire le azioni dell'utente
    RecyclerView recyclerView; //view per la visualizzazione della lista

    //metodo che viene chiamato quando viene creata l'activity
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); //chiama il metodo della superclasse onCreate per gestire lo stato dell'activity prima di impostare il layout dell'activity e gli elementi di interfaccia utente
        setContentView(R.layout.activity_home); //imposta il layout dell'activity

        mAuth = FirebaseAuth.getInstance(); //inizializza l'oggetto mAuth per gestire l'autenticazione Firebase
        mAuth.useEmulator("10.0.2.2", 9099);
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        database.useEmulator("10.0.2.2", 9100);
        dbRef = database.getReference("liste_spesa");

        inputField = findViewById(R.id.item_input); //assegna alla variabile inputField l'elemento di interfaccia utente con id "item_input" nella activity principale
        addBtn = findViewById(R.id.add_button);
        viewListBtn = findViewById(R.id.view_list_button);
        recyclerView = findViewById(R.id.recycler_view);

        adapter = new ItemAdapter(itemList); //inizializza l'oggetto adapter per gestire la visualizzazione della lista
        recyclerView.setLayoutManager(new LinearLayoutManager(this)); //imposta il layout manager per la visualizzazione della lista linearemente
        recyclerView.setAdapter(adapter);
        backButton = findViewById(R.id.back_button); //assegna alla variabile backButton l'elemento di interfaccia utente con id "back_button" nella activity principale
        backButton.setOnClickListener(v -> onBackPressed());

        signInAnonymously(); //richiama il metodo signInAnonymously per gestire l'accesso ospite

        //imposta un listener per il pulsante di aggiunta, che aggiunge un nuovo elemento alla lista e lo salva nel database Firebase
        addBtn.setOnClickListener(v -> {
            String text = inputField.getText().toString(); //recupera il testo inserito nell'input e lo assegna alla variabile text
            if (!text.isEmpty()) { //verifica che il testo non sia vuoto
                itemList.add(new Item(text)); //aggiunge un nuovo elemento alla lista
                adapter.notifyItemInserted(itemList.size() - 1); //aggiorna la visualizzazione della lista
                inputField.setText(""); //pulisce l'input
                saveListToFirebase(); //salva la lista nel database Firebase
                Toast.makeText(this, "Salvato su: " + dbRef.toString(), Toast.LENGTH_LONG).show();
            }
        });

        //imposta un listener per il pulsante di visualizzazione della lista, che avvia l'activity ListSpesaActivity se la lista non è vuota
        viewListBtn.setOnClickListener(v -> {
            if (itemList.isEmpty()){ //verifica che la lista non sia vuota
                Toast.makeText(this, "La lista è vuota!", Toast.LENGTH_SHORT).show();
            } else {
                Intent intent = new Intent(this, ListSpesaActivity.class); //avvia l'activity ListSpesaActivity se la lista non è vuota
                ArrayList<String> titles = new ArrayList<>(); //crea una lista di stringhe per i titoli degli elementi della lista
                //aggiunge i titoli degli elementi della lista alla lista di stringhe
                for (Item item : itemList) {
                    titles.add(item.getTitle());
                }
                intent.putStringArrayListExtra("item_titles", titles); //invia la lista di titoli all'activity ListSpesaActivity tramite un intent
                startActivity(intent);
            }
        });

    }

    private void signInAnonymously() {
        mAuth.signInAnonymously().addOnSuccessListener(authResult -> {
            FirebaseUser user = mAuth.getCurrentUser();
            if (user != null) {
                getSharedPreferences("guest_prefs", MODE_PRIVATE)
                        .edit()
                        .putString("guest_uid", user.getUid())
                        .apply();

                //ORA puoi leggere i dati dall'emulatore Firebase
                String userPath = "ospiti/" + user.getUid();
                dbRef.child(userPath).addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        itemList.clear();
                        for (DataSnapshot child : snapshot.getChildren()) {
                            String title = child.getValue(String.class);
                            if (title != null) {
                                itemList.add(new Item(title));
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        Toast.makeText(GuestHomeActivity.this, "Errore caricamento dati", Toast.LENGTH_SHORT).show();
                    }
                });
            }
            Toast.makeText(this, "Accesso ospite riuscito", Toast.LENGTH_SHORT).show();
        }).addOnFailureListener(this, e -> {
            Toast.makeText(this, "Errore accesso ospite: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    //metodo per salvare la lista nel database Firebase
    private void saveListToFirebase() {
        FirebaseUser user = mAuth.getCurrentUser(); //recupera l'utente loggato
        if (user == null) return; //verifica che l'utente non sia nullo

        //crea il percorso dell'utente nel database Firebase
        String userPath = "ospiti/" + user.getUid();

        //crea un oggetto Map per memorizzare i titoli degli elementi della lista nel database Firebase
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < itemList.size(); i++){
            map.put("item" + i, itemList.get(i).getTitle());
        }
        dbRef.child(userPath).setValue(map); //salva i titoli degli elementi della lista nel database Firebase dell'utente
    }
}
