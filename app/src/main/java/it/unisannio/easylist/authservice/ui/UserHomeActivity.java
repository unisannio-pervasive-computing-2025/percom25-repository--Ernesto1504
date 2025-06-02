package it.unisannio.easylist.authservice.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import it.unisannio.easylist.listservice.ui.*;

public class UserHomeActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mAuth = FirebaseAuth.getInstance();
        mAuth.useEmulator("10.0.2.2", 9099);

        FirebaseUser user = mAuth.getCurrentUser();

        if (user != null && !user.isAnonymous()) {
            proceedToList(user.getUid());
        } else {
            Toast.makeText(this, "Utente non autenticato", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void proceedToList(String userUid) {
        Toast.makeText(this, "Accesso utente riuscito", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, UserListActivity.class);
        intent.putExtra("user_uid", userUid);
        intent.putExtra("is_guest", false); // per distinguere user da guest
        startActivity(intent);
        finish();
    }
}
