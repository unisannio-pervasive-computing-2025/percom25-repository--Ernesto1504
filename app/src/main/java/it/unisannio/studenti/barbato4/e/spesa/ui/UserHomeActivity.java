package it.unisannio.studenti.barbato4.e.spesa.ui;

import android.content.Intent; //libreria per gestire l'intent tra activity
import android.os.Bundle; //libreria per gestire lo stato dell'applicazione
import android.widget.*; //libreria per gestire gli elementi di interfaccia utente
import androidx.appcompat.app.AppCompatActivity; //libreria per gestire l'activity
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.LinearLayoutManager; //libreria per gestire le liste linearemente
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room; //libreria per gestire il database Room

import it.unisannio.studenti.barbato4.e.spesa.R;
import it.unisannio.studenti.barbato4.e.spesa.data.*;
import it.unisannio.studenti.barbato4.e.spesa.adapter.ItemAdapter;
import it.unisannio.studenti.barbato4.e.spesa.model.Item;
import com.google.firebase.auth.FirebaseAuth; //libreria per gestire l'autenticazione Firebase
import com.google.firebase.database.*; //libreria per gestire il database Firebase
import com.google.firebase.auth.FirebaseUser; //libreria per gestire l'utente loggato

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//classe per gestire l'activity principale dell'applicazione per gli utenti registrati con un account
public class UserHomeActivity extends AppCompatActivity {

    FirebaseAuth mAuth; //oggetto per gestire l'autenticazione Firebase
    DatabaseReference dbRef; //oggetto per gestire il database Firebase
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

        //imposta un listener per il pulsante di aggiunta, che aggiunge un nuovo elemento alla lista e lo salva nel database Firebase
        addBtn.setOnClickListener(v -> {
            String text = inputField.getText().toString(); //recupera il testo inserito nell'input e lo assegna alla variabile text
            //verifica che il testo non sia vuoto
            if (!text.isEmpty()) {
                itemList.add(new Item(text)); //aggiunge un nuovo elemento alla lista
                adapter.notifyItemInserted(itemList.size() - 1); //aggiorna la visualizzazione della lista
                inputField.setText(""); //pulisce l'input
                saveListToFirebase(); //salva la lista nel database Firebase
            }
        });

        //imposta un listener per il pulsante di visualizzazione della lista, che avvia l'activity ListSpesaActivity se la lista non è vuota
        viewListBtn.setOnClickListener(v -> {
            if (itemList.isEmpty()){ //verifica che la lista non sia vuota
                Toast.makeText(this, "La lista è vuota!", Toast.LENGTH_SHORT).show();
            } else {
                Intent intent = new Intent(this, ListSpesaActivity.class); //avvia l'activity ListSpesaActivity se la lista non è vuota
                ArrayList<String> titles = new ArrayList<>(); //crea una lista di stringhe per i titoli degli elementi della lista
                for (Item item : itemList) { //per ogni elemento della lista, aggiunge il titolo alla lista di stringhe
                    titles.add(item.getTitle());
                }
                //invia la lista di titoli all'activity ListSpesaActivity tramite un intent
                intent.putStringArrayListExtra("item:titles", titles);
                startActivity(intent);
            }
        });

    }

    //metodo per salvare la lista nel database Firebase
    private void saveListToFirebase() {
        FirebaseUser user = mAuth.getCurrentUser(); //recupera l'utente loggato
        if (user == null) return; //verifica che l'utente non sia nullo

        String userPath = "utenti/" + user.getUid(); //crea il percorso dell'utente nel database Firebase

        //crea un oggetto Map per memorizzare i titoli degli elementi della lista nel database Firebase
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < itemList.size(); i++){
            map.put("item" + i, itemList.get(i).getTitle());
        }
        dbRef.child(userPath).setValue(map); //salva i titoli degli elementi della lista nel database Firebase dell'utente
    }
}
