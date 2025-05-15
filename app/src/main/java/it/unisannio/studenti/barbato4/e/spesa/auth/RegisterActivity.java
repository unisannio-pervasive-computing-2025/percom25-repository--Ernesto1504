package it.unisannio.studenti.barbato4.e.spesa.auth;

import android.os.Bundle; //libreria per gestire lo stato dell'applicazione
import android.widget.*; //libreria per gestire gli elementi di interfaccia utente
import androidx.appcompat.app.AppCompatActivity; //libreria per gestire l'activity
import it.unisannio.studenti.barbato4.e.spesa.R;
import com.google.firebase.auth.FirebaseAuth; //libreria per gestire l'autenticazione Firebase

//classe per gestire l'activity di registrazione
public class RegisterActivity extends AppCompatActivity {

    EditText emailInput, passwordInput; //input per inserire email e password
    Button registerBtn; //bottone per gestire le azioni dell'utente
    FirebaseAuth mAuth; //oggetto per gestire l'autenticazione Firebase

    //metodo che viene chiamato quando viene creata l'activity
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); //chiama il metodo della superclasse onCreate per gestire lo stato dell'activity prima di impostare il layout dell'activity e gli elementi di interfaccia utente
        setContentView(R.layout.activity_register); //imposta il layout dell'activity

        emailInput = findViewById(R.id.email); //assegna alla variabile emailInput l'elemento di interfaccia utente con id "email" nella activity di registrazione
        passwordInput = findViewById(R.id.password);
        registerBtn = findViewById(R.id.register_button);
        mAuth = FirebaseAuth.getInstance(); //inizializza l'oggetto mAuth per gestire l'autenticazione Firebase
        mAuth.useEmulator("10.0.2.2", 9099);

        //imposta un listener per il pulsante di registrazione, che richiama il metodo createUserWithEmailAndPassword quando viene cliccato
        registerBtn.setOnClickListener(v -> { //crea un nuovo utente con l'email e la password inserite dall'utente
            String email = emailInput.getText().toString(); //recupera il testo inserito nell'input di email e lo assegna alla variabile email
            String password = passwordInput.getText().toString();

            mAuth.createUserWithEmailAndPassword(email, password) //richiama il metodo createUserWithEmailAndPassword di mAuth per creare un nuovo utente con l'email e la password inserite dall'utente
                    .addOnSuccessListener(authResult -> { //se la registrazione ha successo, mostra un messaggio di successo e termina l'activity
                        Toast.makeText(this, "Registrazione riuscita!", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Errore: " + e.getMessage(), Toast.LENGTH_SHORT).show()); //se la registrazione non ha successo, mostra un messaggio di errore
        });
    }
}
