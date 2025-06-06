package it.unisannio.easylist.authservice.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.firebase.auth.FirebaseUser;

import it.unisannio.easylist.flyerservice.ui.FlyerListActivity;
import it.unisannio.easylist.authservice.viewmodel.UserHomeViewModel;

public class UserHomeActivity extends AppCompatActivity {

    private UserHomeViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        viewModel = new ViewModelProvider(this).get(UserHomeViewModel.class);

        viewModel.getCurrentUser().observe(this, user -> {
            if (user != null && !user.isAnonymous()) {
                // Utente autenticato, procedi
                proceedToList(user.getUid());
            } else {
                Toast.makeText(this, "Utente non autenticato", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void proceedToList(String userUid) {
        Toast.makeText(this, "Accesso utente riuscito", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, FlyerListActivity.class);
        intent.putExtra("user_uid", userUid);
        startActivity(intent);
        finish();
    }
}
