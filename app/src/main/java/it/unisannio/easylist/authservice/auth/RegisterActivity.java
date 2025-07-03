package it.unisannio.easylist.authservice.auth;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import it.unisannio.easylist.R;
import it.unisannio.easylist.authservice.viewmodel.AuthViewModel;

public class RegisterActivity extends AppCompatActivity {

    // ViewModel per la gestione dell'autenticazione
    private AuthViewModel authViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Inizializza il ViewModel
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        // Observer per l'utente registrato
        authViewModel.getUser().observe(this, user -> {
            if (user != null) {
                Toast.makeText(this, "Registrazione riuscita!", Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        // Observer per gli errori di registrazione
        authViewModel.getError().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, "Errore: " + error, Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.register_button).setOnClickListener(v -> {
            String email = ((android.widget.EditText) findViewById(R.id.email)).getText().toString();
            String password = ((android.widget.EditText) findViewById(R.id.password)).getText().toString();

            authViewModel.register(email, password);
        });
    }

    // Gestione del tasto indietro nella ActionBar
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) finish();
        return super.onOptionsItemSelected(item);
    }
}
