package it.unisannio.easylist.groupservice.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import it.unisannio.easylist.R;
import it.unisannio.easylist.groupservice.viewmodel.GroupViewModel;

public class CreateGroupActivity extends AppCompatActivity {

    // Activity per creare un nuovo gruppo
    private EditText editTextGroupName;
    private Button buttonCreateGroup;
    private GroupViewModel groupViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_group);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        editTextGroupName = findViewById(R.id.editTextGroupName);
        buttonCreateGroup = findViewById(R.id.buttonCreateGroup);

        groupViewModel = new ViewModelProvider(this).get(GroupViewModel.class);

        buttonCreateGroup.setOnClickListener(v -> handleCreateGroup());
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) finish();
        return super.onOptionsItemSelected(item);
    }

    // Metodo per gestire la creazione del gruppo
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
                Toast.makeText(this, "Gruppo creato con successo!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(CreateGroupActivity.this, UserGroupsActivity.class);
                startActivity(intent);
            } else {
                buttonCreateGroup.setEnabled(true);
                Toast.makeText(this, "Errore nella creazione del gruppo", Toast.LENGTH_SHORT).show();
            }
        });
    }
}