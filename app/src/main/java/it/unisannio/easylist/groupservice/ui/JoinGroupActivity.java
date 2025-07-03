package it.unisannio.easylist.groupservice.ui;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import it.unisannio.easylist.R;
import it.unisannio.easylist.groupservice.viewmodel.GroupViewModel;

public class JoinGroupActivity extends AppCompatActivity {

    // Activity per unirsi a un gruppo tramite codice di invito
    private EditText editTextInviteCode;
    private Button buttonJoinGroup;
    private GroupViewModel groupViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_join_group);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        editTextInviteCode = findViewById(R.id.editTextInviteCode);
        buttonJoinGroup = findViewById(R.id.buttonJoinGroup);

        groupViewModel = new ViewModelProvider(this).get(GroupViewModel.class);

        //Imposta i button per unirsi al gruppo
        buttonJoinGroup.setOnClickListener(v -> {
            String inviteCode = editTextInviteCode.getText().toString().trim();

            if (inviteCode.isEmpty()) {
                editTextInviteCode.setError("Inserisci il codice invito");
                return;
            }

            groupViewModel.joinGroupByInviteCode(inviteCode).observe(this, success -> {
                if (success != null && success) {
                    Toast.makeText(this, "Sei entrato nel gruppo!", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(this, "Codice invito non valido", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    // Gestisce il click sul tasto indietro
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) finish();
        return super.onOptionsItemSelected(item);
    }
}
