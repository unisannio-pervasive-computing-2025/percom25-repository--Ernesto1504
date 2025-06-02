package it.unisannio.easylist.authservice.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import it.unisannio.easylist.listservice.ui.GuestListActivity;

public class GuestHomeActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mAuth = FirebaseAuth.getInstance();
        mAuth.useEmulator("10.0.2.2", 9099);
        signInAnonymously();
    }

    private void signInAnonymously() {
        mAuth.signInAnonymously().addOnSuccessListener(authResult -> {
            FirebaseUser user = mAuth.getCurrentUser();
            if (user != null) {
                Toast.makeText(this, "Accesso ospite riuscito", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(this, GuestListActivity.class);
                intent.putExtra("user_uid", user.getUid());
                intent.putExtra("is_guest", true);
                startActivity(intent);
                finish();
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Errore accesso ospite: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }
}
