package it.unisannio.easylist.listservice.ui;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import it.unisannio.easylist.R;
import it.unisannio.easylist.listservice.viewmodel.ListViewModel;

public class ShowGuestListsActivity extends AppCompatActivity {

    ListViewModel listModel;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.show_lists_layout);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        RecyclerView listsRecyclerView = findViewById(R.id.list_recycler_view);
        FloatingActionButton addListButton = findViewById(R.id.add_list_button);

        //TODO inizializzare tutte le view del layout

    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) finish();
        return super.onOptionsItemSelected(item);
    }



}
