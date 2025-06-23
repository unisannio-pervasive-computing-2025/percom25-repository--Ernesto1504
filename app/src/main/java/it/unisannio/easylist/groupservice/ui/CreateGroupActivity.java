package it.unisannio.easylist.groupservice.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import it.unisannio.easylist.R;
import it.unisannio.easylist.groupservice.viewmodel.GroupViewModel;

public class CreateGroupActivity extends AppCompatActivity {

    private EditText editTextGroupName;
    private Button buttonCreateGroup;
    private GroupViewModel groupViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_group);

        // Inizializzazione view
        editTextGroupName = findViewById(R.id.editTextGroupName);
        buttonCreateGroup = findViewById(R.id.buttonCreateGroup);

        // Inizializzazione ViewModel
        groupViewModel = new ViewModelProvider(this).get(GroupViewModel.class);

        buttonCreateGroup.setOnClickListener(v -> handleCreateGroup());
    }

    private void handleCreateGroup() {
        String groupName = editTextGroupName.getText().toString().trim();

        if (groupName.isEmpty()) {
            editTextGroupName.setError("Inserisci un nome");
            return;
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Devi essere autenticato per creare un gruppo", Toast.LENGTH_SHORT).show();
            return;
        }

        buttonCreateGroup.setEnabled(false);

        groupViewModel.createGroup(groupName).observe(this, inviteCode -> {
            if (inviteCode != null) {
                Toast.makeText(this, "Gruppo creato!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(CreateGroupActivity.this, UserGroupsActivity.class);
                intent.putExtra("NEW_GROUP_INVITE_CODE", inviteCode);
                startActivity(intent);
                finish();
            } else {
                buttonCreateGroup.setEnabled(true);
                Toast.makeText(this, "Errore nella creazione del gruppo", Toast.LENGTH_SHORT).show();
            }
        });

    }
}
