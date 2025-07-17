package it.unisannio.easylist.groupservice.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;

import it.unisannio.easylist.R;
import it.unisannio.easylist.flyerservice.ui.FlyerCategoriesActivity;
import it.unisannio.easylist.flyerservice.ui.FlyerProductsActivity;
import it.unisannio.easylist.groupservice.adapter.GroupAdapter;
import it.unisannio.easylist.groupservice.viewmodel.GroupViewModel;
import it.unisannio.easylist.listservice.ui.UserListActivity;
import it.unisannio.easylist.qrservice.QrCodeGeneratorActivity;

public class UserGroupsActivity extends AppCompatActivity {

    // Activity per visualizzare i gruppi dell'utente e permettere la creazione e l'unione a gruppi
    private RecyclerView recyclerViewGroups;
    private GroupAdapter groupAdapter;
    private GroupViewModel groupViewModel;
    private ActivityResultLauncher<Intent> joinGroupLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_groups);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        recyclerViewGroups = findViewById(R.id.recyclerViewGroups);
        recyclerViewGroups.setLayoutManager(new LinearLayoutManager(this));

        groupViewModel = new ViewModelProvider(this).get(GroupViewModel.class);

        groupAdapter = new GroupAdapter(new ArrayList<>(), group -> {
            Intent intent = new Intent(UserGroupsActivity.this, GroupListsActivity.class);
            intent.putExtra("GROUP_ID", group.getGroupId());
            intent.putExtra("GROUP_NAME", group.getGroupName());
            intent.putExtra("user_uid", getIntent().getStringExtra("user_uid"));
            intent.putExtra("selected_flyer", getIntent().getStringExtra("selected_flyer"));
            startActivity(intent);
        });
        recyclerViewGroups.setAdapter(groupAdapter);

        // Osserva la LiveData UNA SOLA VOLTA, aggiorna i dati dell'adapter
        groupViewModel.getUserGroups().observe(this, groups -> {
            if (groups != null && !groups.isEmpty()) {
                groupAdapter.updateGroups(groups);
            } else {
                Toast.makeText(this, "Non appartieni a nessun gruppo", Toast.LENGTH_SHORT).show();
                groupAdapter.updateGroups(new ArrayList<>());
            }
        });

        //Imposta il layout del BottomNavigationView
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        // Imposta la voce selezionata
        bottomNavigationView.setSelectedItemId(R.id.nav_groups);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_groups) {
                // Sei già qui, non fare nulla
                return true;
            } else if (itemId == R.id.nav_categories) {
                Intent intent = new Intent(this, FlyerCategoriesActivity.class);
                intent.putExtra("user_uid", getIntent().getStringExtra("user_uid"));
                intent.putExtra("selected_flyer", getIntent().getStringExtra("selected_flyer"));
                startActivity(intent);
                finish();
                return true;
            } else if (itemId == R.id.nav_products) {
                Intent intent = new Intent(this, FlyerProductsActivity.class);
                intent.putExtra("user_uid", getIntent().getStringExtra("user_uid"));
                intent.putExtra("selected_flyer", getIntent().getStringExtra("selected_flyer"));
                startActivity(intent);
                finish();
                return true;
            } else if (itemId == R.id.nav_lists) {
                Intent intent = new Intent(this, UserListActivity.class);
                intent.putExtra("user_uid", getIntent().getStringExtra("user_uid"));
                intent.putExtra("selected_flyer", getIntent().getStringExtra("selected_flyer"));
                startActivity(intent);
                finish();
                return true;
            } else if (itemId == R.id.nav_qr) {
                // Torna all'activity del QR code
                Intent intent = new Intent(this, QrCodeGeneratorActivity.class);
                intent.putExtra("user_uid", getIntent().getStringExtra("user_uid"));
                intent.putExtra("selected_flyer", getIntent().getStringExtra("selected_flyer"));
                startActivity(intent);
                finish();
                return true;
            }
            return false;
        });

        // Imposta il listener per l'attività di unione a un gruppo
        joinGroupLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        // L'utente ha aggiunto un gruppo, ricarica la lista
                        groupViewModel.getUserGroups().observe(this, groups -> {
                            if (groups != null && !groups.isEmpty()) {
                                groupAdapter = new GroupAdapter(groups, group -> {
                                    Intent intent = new Intent(UserGroupsActivity.this, GroupListsActivity.class);
                                    intent.putExtra("GROUP_ID", group.getGroupId());
                                    intent.putExtra("GROUP_NAME", group.getGroupName());
                                    intent.putExtra("user_uid", getIntent().getStringExtra("user_uid"));
                                    intent.putExtra("selected_flyer", getIntent().getStringExtra("selected_flyer"));
                                    startActivity(intent);
                                });
                                recyclerViewGroups.setAdapter(groupAdapter);
                            } else {
                                Toast.makeText(this, "Non appartieni a nessun gruppo", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        groupViewModel.getUserGroups().observe(this, groups -> {
            if (groups != null && !groups.isEmpty()) {
                groupAdapter.updateGroups(groups);
            } else {
                Toast.makeText(this, "Non appartieni a nessun gruppo", Toast.LENGTH_SHORT).show();
                groupAdapter.updateGroups(new ArrayList<>());
            }
        });
    }

    // Gestisce il click sul tasto dei 3 puntini per il menu delle opzioni
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_user_groups, menu);
        return true;
    }

    // Gestisce il click sugli elementi del menu delle opzioni
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_create_group) {
            Intent intent = new Intent(this, CreateGroupActivity.class);
            intent.putExtra("user_uid", getIntent().getStringExtra("user_uid"));
            intent.putExtra("selected_flyer", getIntent().getStringExtra("selected_flyer"));
            startActivity(intent);
            return true;
        }
        if (id == R.id.action_join_group) {
            Intent intent = new Intent(this, JoinGroupActivity.class);
            joinGroupLauncher.launch(intent);
            return true;
        }
        if (id == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
