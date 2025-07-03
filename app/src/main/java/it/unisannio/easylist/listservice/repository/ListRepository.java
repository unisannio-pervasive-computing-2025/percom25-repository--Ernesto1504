package it.unisannio.easylist.listservice.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import java.util.List;

import it.unisannio.easylist.listservice.data.AppDatabase;
import it.unisannio.easylist.listservice.data.ListDao;
import it.unisannio.easylist.listservice.model.ListEntity;

public class ListRepository {

    // Classe per gestire gli oggetti List di Room
    private final ListDao listDao;
    private final LiveData<List<ListEntity>> allLists;

    // Costruttore con parametri
    public ListRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        listDao = db.listDao();
        allLists = listDao.getAllLists();
    }

    // Metodi per ottenere gli oggetti List
    public LiveData<List<ListEntity>> getAllLists() {
        return allLists;
    }

    // Metodi per gestire gli oggetti List
    public void insertList(ListEntity list) {
        AppDatabase.databaseWriteExecutor.execute(() -> listDao.insert(list));
    }

    // Metodi per eliminare gli oggetti List
    public void deleteList(ListEntity list) {
        AppDatabase.databaseWriteExecutor.execute(() -> listDao.deleteList(list.id));
    }

    // Metodi per aggiornare gli oggetti List
    public void updateListName(int listId, String newName) {
        AppDatabase.databaseWriteExecutor.execute(() -> listDao.updateList(listId, newName));
    }
}
