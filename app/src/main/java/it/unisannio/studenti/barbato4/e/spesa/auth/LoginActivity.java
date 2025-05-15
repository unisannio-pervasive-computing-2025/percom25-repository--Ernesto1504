package it.unisannio.studenti.barbato4.e.spesa.auth;

import android.content.Intent; //libreria per gestire l'intent tra activity
import android.os.Bundle; //libreria per gestire lo stato dell'applicazione
import android.widget.*; //libreria per gestire gli elementi di interfaccia utente
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity; //libreria per gestire l'activity

import it.unisannio.studenti.barbato4.e.spesa.R;
import it.unisannio.studenti.barbato4.e.spesa.ui.GuestHomeActivity;
import it.unisannio.studenti.barbato4.e.spesa.ui.UserHomeActivity;
import com.google.firebase.auth.FirebaseAuth; //libreria per gestire l'autenticazione Firebase
import com.google.firebase.auth.FirebaseUser; //libreria per gestire l'utente loggato

//classe per gestire l'activity di login
public class LoginActivity extends AppCompatActivity {

    EditText emailInput, passwordInput; //input per inserire email e password
    Button loginBtn, guestBtn, registerBtn; //bottoni per gestire le azioni dell'utente
    FirebaseAuth mAuth; //oggetto per gestire l'autenticazione Firebase

    //metodo che viene chiamato quando viene creata l'activity
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); //chiama il metodo della superclasse onCreate per gestire lo stato dell'activity prima di impostare il layout dell'activity e gli elementi di interfaccia utente
        setContentView(R.layout.activity_login); //imposta il layout dell'activity

        emailInput = findViewById(R.id.email); //assegna alla variabile emailInput l'elemento di interfaccia utente con id "email" nella activity di login
        passwordInput = findViewById(R.id.password);
        loginBtn = findViewById(R.id.login_button);
        guestBtn = findViewById(R.id.guest_button);
        registerBtn = findViewById(R.id.register_button);

        mAuth = FirebaseAuth.getInstance(); //inizializza l'oggetto mAuth per gestire l'autenticazione Firebase
        mAuth.useEmulator("10.0.2.2", 9099);

        loginBtn.setOnClickListener(v -> loginUser()); //imposta un listener per il pulsante di login, che richiama il metodo loginUser quando viene cliccato
        guestBtn.setOnClickListener(v -> startActivity(new Intent(this, GuestHomeActivity.class))); //imposta un listener per il pulsante di ospite, che avvia l'activity GuestHomeActivity quando viene cliccato
        registerBtn.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class))); //imposta un listener per il pulsante di registrazione, che avvia l'activity RegisterActivity quando viene cliccato
    }

    //metodo per gestire il login dell'utente
    void loginUser() {
        String email = emailInput.getText().toString(); //recupera il testo inserito nell'input di email e lo assegna alla variabile email
        String password = passwordInput.getText().toString(); //recupera il testo inserito nell'input di password e lo assegna alla variabile password

        //verifica che l'email e la password non siano vuote
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> { //se l'autenticazione ha successo, recupera l'utente loggato e avvia l'activity UserHomeActivity
                    FirebaseUser user = mAuth.getCurrentUser(); //recupera l'utente loggato
                    if (user != null) { //verifica che l'utente non sia nullo
                        startActivity(new Intent(this, UserHomeActivity.class)); //avvia l'activity UserHomeActivity
                        finish(); //termina l'activity corrente
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Login failed: " + e.getMessage(), Toast.LENGTH_LONG).show()); //se l'autenticazione non ha successo, mostra un messaggio di errore
    }
}