package it.unisannio.studenti.barbato4.e.spesa.ui;

import android.os.Bundle; //libreria per gestire lo stato dell'applicazione
import android.widget.*; //libreria per gestire gli elementi di interfaccia utente
import androidx.appcompat.app.AppCompatActivity; //libreria per gestire l'activity
import androidx.recyclerview.widget.LinearLayoutManager; //libreria per gestire le liste linearemente
import androidx.recyclerview.widget.RecyclerView; //libreria per gestire le liste
import com.google.firebase.auth.FirebaseAuth; //libreria per gestire l'autenticazione Firebase
import com.google.firebase.database.*; //libreria per gestire il database Firebase
import com.google.firebase.auth.FirebaseUser; //libreria per gestire l'utente loggato

import it.unisannio.studenti.barbato4.e.spesa.R;
import it.unisannio.studenti.barbato4.e.spesa.adapter.ItemAdapter;
import it.unisannio.studenti.barbato4.e.spesa.model.Item;

import java.util.ArrayList;

//classe per gestire l'activity della lista della spesa
public class ListSpesaActivity extends AppCompatActivity {

    RecyclerView recyclerView; //view per la visualizzazione della lista
    ItemAdapter adapter; //adapter per la visualizzazione della lista
    Button backButton; //bottone per tornare indietro
    ArrayList<Item> itemList = new ArrayList<>(); //lista di oggetti Item
    DatabaseReference dbRef; //oggetto per gestire il database Firebase
    FirebaseAuth mAuth; //oggetto per gestire l'autenticazione Firebase

    //metodo che viene chiamato quando viene creata l'activity
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); //chiama il metodo della superclasse onCreate per gestire lo stato dell'activity prima di impostare il layout dell'activity e gli elementi di interfaccia utente
        setContentView(R.layout.activity_lista_spesa); //imposta il layout dell'activity

        //assegna alla variabile recyclerView l'elemento di interfaccia utente con id "recycler_view" nella activity principale
        recyclerView = findViewById(R.id.recycler_view);

        ArrayList<String> titles = getIntent().getStringArrayListExtra("item_titles"); //recupera la lista di titoli degli elementi della lista dall'intent
        itemList = new ArrayList<>(); //crea una nuova lista di oggetti Item
        if (titles != null) { //verifica che la lista non sia vuota
            for (String title : titles) { //per ogni titolo della lista, crea un nuovo oggetto Item e lo aggiunge alla lista
                itemList.add(new Item(title));
            }
        }

        //inizializza gli oggetti dbRef e mAuth per gestire il database Firebase e l'autenticazione Firebase
        dbRef = FirebaseDatabase.getInstance().getReference("liste_spesa");
        mAuth = FirebaseAuth.getInstance();//inizializza l'oggetto mAuth per gestire l'autenticazione Firebase

        //inizializza l'oggetto adapter per gestire la visualizzazione della lista
        adapter = new ItemAdapter(itemList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this)); //imposta il layout manager per la visualizzazione della lista linearemente
        recyclerView.setAdapter(adapter); //imposta l'adapter per la visualizzazione della lista
        backButton = findViewById(R.id.back_button); //assegna alla variabile backButton l'elemento di interfaccia utente con id "back_button" nella activity principale
        backButton.setOnClickListener(v -> onBackPressed());

        //carica la lista della spesa dal database Firebase
        loadListFromFirebase();
    }

    //metodo per caricare la lista della spesa dal database Firebase
    private void loadListFromFirebase() {
        FirebaseUser user = mAuth.getCurrentUser(); //recupera l'utente loggato
        if (user == null) return; //verifica che l'utente non sia nullo

        //crea il percorso dell'utente nel database Firebase
        String userPath;

        //se l'utente è ospite, recupera il suo uid dal file di preferenze
        if (user.isAnonymous()) {
            String savedUid = getSharedPreferences("guest_prefs", MODE_PRIVATE).getString("guest_uid", null); //recupera il uid dell'utente dal file di preferenze
            if (savedUid == null) return; //verifica che l'uid non sia nullo
            userPath = "ospiti/" + savedUid; //crea il percorso dell'utente nel database Firebase
        } else {
            userPath = "utenti/" + user.getUid();
        }

        //aggiunge un listener per il nodo dell'utente nel database Firebase
        dbRef.child(userPath).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) { //se i dati sono stati caricati con successo, recupera i titoli degli elementi della lista e li aggiunge alla lista
                itemList.clear(); //pulisce la lista
                for (DataSnapshot itemSnapshot : snapshot.getChildren()) { //per ogni figlio del nodo dell'utente, recupera il titolo dell'elemento e lo aggiunge alla lista
                    String itemName = itemSnapshot.getValue(String.class); //recupera il titolo dell'elemento
                    itemList.add(new Item(itemName));
                }
                Toast.makeText(ListSpesaActivity.this, "Items: " + itemList.size(), Toast.LENGTH_SHORT).show();
                adapter.notifyDataSetChanged(); //aggiorna la visualizzazione della lista
            }

            //se c'è stato un errore durante il recupero dei dati, mostra un messaggio di errore
            @Override
            public void onCancelled(DatabaseError error){
                Toast.makeText(ListSpesaActivity.this, "Errore: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

    }
}