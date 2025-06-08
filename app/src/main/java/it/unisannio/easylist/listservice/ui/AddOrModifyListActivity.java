package it.unisannio.easylist.listservice.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import it.unisannio.easylist.R;
import it.unisannio.easylist.listservice.model.ListEntity;
import it.unisannio.easylist.listservice.viewmodel.ListViewModel;
import it.unisannio.easylist.listservice.viewmodel.ListViewModelFactory;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

public class AddOrModifyListActivity extends AppCompatActivity {

    public static final String EXTRA_OP = "it.unisannio.easylist.EXTRA_OP";
    public static final int DEFAULT_OP = 0;
    public static final int CREATE_OP = 1;
    public static final int EDIT_OP = 2;
    public static final String EXTRA_ID = "it.unisannio.easylist.EXTRA_ID";
    public static final String EXTRA_NAME = "it.unisannio.easylist.EXTRA_NAME";

    private ListViewModel listViewModel;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.add_new_list_layout);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        EditText editText = findViewById(R.id.new_list_editText);
        Button saveButton = findViewById(R.id.save_list_button);

        this.listViewModel = new ViewModelProvider(this, new ListViewModelFactory(getApplication())).get(ListViewModel.class);

        Intent fromPreviousAct = getIntent();
        int operationToDo = fromPreviousAct.getIntExtra(EXTRA_OP, DEFAULT_OP);
        Toast.makeText(this, "operation: " + operationToDo, Toast.LENGTH_LONG).show();

        if (operationToDo == EDIT_OP){
            editText.setText(fromPreviousAct.getStringExtra(EXTRA_NAME));
        }

        saveButton.setOnClickListener((View view) -> {
            String listName = String.valueOf(editText.getText());
            if (!listName.equals("")){
                switch (operationToDo){
                    case EDIT_OP:
                        this.listViewModel.updateListName(fromPreviousAct.getIntExtra(EXTRA_ID, -1), listName);
                        break;
                    case CREATE_OP:
                        this.listViewModel.insertList(new ListEntity(listName));
                        break;
                }
                finish();
            }
            Toast.makeText(this, "E' necessario inserire il nome di una lista", Toast.LENGTH_LONG).show();
        });


    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home)  finish();
        return super.onOptionsItemSelected(item);
    }
}
