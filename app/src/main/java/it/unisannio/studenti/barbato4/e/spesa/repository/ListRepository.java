package it.unisannio.studenti.barbato4.e.spesa.repository;

import android.app.Application;

import androidx.room.Room;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import it.unisannio.studenti.barbato4.e.spesa.data.ItemDatabase;
import it.unisannio.studenti.barbato4.e.spesa.data.ListDao;
import it.unisannio.studenti.barbato4.e.spesa.model.ListModel;

public class ListRepository {
    private final ListDao listDao;
    private final DatabaseReference firebaseRef;

    public ListRepository(Application application) {
        ItemDatabase db = Room.databaseBuilder(application, ItemDatabase.class, "item_database").build();
        listDao = db.listDao();
        firebaseRef = FirebaseDatabase.getInstance().getReference("lists");
    }

    public void saveList(ListModel list) {
        new Thread(() -> listDao.insert(list)).start(); // salva localmente
        firebaseRef.child(list.id).setValue(list);       // salva su Firebase
    }

    public void deleteList(ListModel list) {
        new Thread(() -> listDao.delete(list)).start();
        firebaseRef.child(list.id).removeValue();
    }
}
