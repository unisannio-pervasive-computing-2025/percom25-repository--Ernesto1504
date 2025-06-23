package it.unisannio.easylist.groupservice.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;

import it.unisannio.easylist.R;
import it.unisannio.easylist.groupservice.adapter.ShoppingListAdapter;
import it.unisannio.easylist.groupservice.model.ShoppingList;
import it.unisannio.easylist.groupservice.viewmodel.GroupViewModel;
import it.unisannio.easylist.listservice.ui.UserListActivity;

public class GroupListsActivity extends AppCompatActivity {

    private RecyclerView recyclerViewLists;
    private ShoppingListAdapter adapter;
    private GroupViewModel groupViewModel;
    private String groupId;
    private String groupName;

    private ActivityResultLauncher<Intent> listSelectionLauncher;

    private EditText editTextInviteCode;
    private Button buttonJoinGroup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_lists);

        groupViewModel = new ViewModelProvider(this).get(GroupViewModel.class);

        // Se stai aprendo questa activity già dopo join, ricevi id e nome gruppo
        groupId = getIntent().getStringExtra("GROUP_ID");
        groupName = getIntent().getStringExtra("GROUP_NAME");

        TextView textViewGroupName = findViewById(R.id.textViewGroupName);
        recyclerViewLists = findViewById(R.id.recyclerViewLists);
        recyclerViewLists.setLayoutManager(new LinearLayoutManager(this));

        Button buttonShareList = findViewById(R.id.buttonSharePersonalList);

        // Mostra nome gruppo (se presente)
        if (groupName != null) {
            textViewGroupName.setText(groupName);
        }

        listSelectionLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        String listName = result.getData().getStringExtra("LIST_NAME");
                        ArrayList<String> items = result.getData().getStringArrayListExtra("LIST_ITEMS");

                        ShoppingList sharedList = new ShoppingList(null, listName, items, FirebaseAuth.getInstance().getUid());

                        groupViewModel.addShoppingListToGroup(groupId, sharedList)
                                .addOnSuccessListener(documentReference -> {
                                    Toast.makeText(this, "Lista condivisa!", Toast.LENGTH_SHORT).show();
                                    loadGroupLists(); // ricarica le liste
                                })
                                .addOnFailureListener(e -> Toast.makeText(this, "Errore nella condivisione.", Toast.LENGTH_SHORT).show());
                    }
                }
        );

        buttonShareList.setOnClickListener(v -> openUserListSelection());

        // Se groupId è già presente, carica subito le liste
        if (groupId != null) {
            loadGroupLists();
        }

        Button buttonShowInviteCode = findViewById(R.id.buttonShowInviteCode);
        buttonShowInviteCode.setOnClickListener(v -> {
            if (groupId == null) {
                Toast.makeText(this, "Nessun gruppo selezionato", Toast.LENGTH_SHORT).show();
                return;
            }

            groupViewModel.getGroupById(groupId).observe(this, group -> {
                if (group != null && group.getInviteCode() != null) {
                    EditText inviteCodeView = new EditText(this);
                    inviteCodeView.setText(group.getInviteCode());
                    inviteCodeView.setTextIsSelectable(true);   // rende il testo selezionabile e copiabile
                    inviteCodeView.setKeyListener(null);        // disabilita la modifica
                    inviteCodeView.setFocusable(false);
                    inviteCodeView.setPadding(50, 40, 50, 40);

                    new androidx.appcompat.app.AlertDialog.Builder(this)
                            .setTitle("Codice Invito")
                            .setView(inviteCodeView)
                            .setPositiveButton("OK", null)
                            .show();
                } else {
                    Toast.makeText(this, "Impossibile recuperare il codice invito", Toast.LENGTH_SHORT).show();
                }
            });
        });


    }

    private void openUserListSelection() {
        Intent intent = new Intent(this, UserListActivity.class);
        listSelectionLauncher.launch(intent);
    }

    private void loadGroupLists() {
        groupViewModel.getShoppingListsForGroup(groupId).observe(this, lists -> {
            if (lists != null) {
                adapter = new ShoppingListAdapter(lists, list -> {
                    Toast.makeText(this, "Selezionato: " + list.getName(), Toast.LENGTH_SHORT).show();
                });
                recyclerViewLists.setAdapter(adapter);
            }
        });
    }
}
