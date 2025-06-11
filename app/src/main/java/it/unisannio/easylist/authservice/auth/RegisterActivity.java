package it.unisannio.easylist.authservice.auth;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import it.unisannio.easylist.R;
import it.unisannio.easylist.authservice.viewmodel.AuthViewModel;

public class RegisterActivity extends AppCompatActivity {

    private AuthViewModel authViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        authViewModel.getUser().observe(this, user -> {
            if (user != null) {
                Toast.makeText(this, "Registrazione riuscita!", Toast.LENGTH_SHORT).show();
                finish();
            }
        });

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
}
