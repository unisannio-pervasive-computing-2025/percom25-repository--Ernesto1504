package it.unisannio.easylist.authservice.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import it.unisannio.easylist.R;
import it.unisannio.easylist.authservice.viewmodel.AuthViewModel;
import it.unisannio.easylist.flyerservice.ui.FlyerListActivity;
import it.unisannio.easylist.listservice.ui.ShowGuestListsActivity;

public class LoginActivity extends AppCompatActivity {

    // ViewModel per la gestione dell'autenticazione
    private AuthViewModel authViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        //Imposta L'actionBar
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        //Inizializza il ViewModel
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        // Observer per l'utente
        authViewModel.getUser().observe(this, user -> {
            if (user != null) {
                // Login riuscito, avvia l'attività FlyerListActivity
                Intent intent = new Intent(this, FlyerListActivity.class);
                intent.putExtra("user_uid", user.getUid());
                startActivity(intent);
                finish();
            }
        });

        // Observer per gli errori di login
        authViewModel.getError().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, "Login failed: " + error, Toast.LENGTH_LONG).show();
            }
        });

        // Imposta i listener per i bottoni
        findViewById(R.id.login_button).setOnClickListener(v -> {
            String email = ((android.widget.EditText) findViewById(R.id.email)).getText().toString().trim();
            String password = ((android.widget.EditText) findViewById(R.id.password)).getText().toString();

            if (email.isEmpty()) {
                ((android.widget.EditText) findViewById(R.id.email)).setError("Inserisci una email valida");
                return;
            }
            if (password.isEmpty()) {
                ((android.widget.EditText) findViewById(R.id.password)).setError("Inserisci una password");
                return;
            }

            authViewModel.login(email, password);
        });

        findViewById(R.id.guest_button).setOnClickListener(v ->
                startActivity(new Intent(this, ShowGuestListsActivity.class)));

        findViewById(R.id.register_button).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    // Gestione del tasto indietro dell'action bar
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) finish();
        return super.onOptionsItemSelected(item);
    }
}
