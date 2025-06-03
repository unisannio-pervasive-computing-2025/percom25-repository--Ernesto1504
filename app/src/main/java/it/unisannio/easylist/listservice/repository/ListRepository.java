package it.unisannio.easylist.listservice.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import java.util.List;

import it.unisannio.easylist.listservice.data.AppDatabase;
import it.unisannio.easylist.listservice.data.ListDao;
import it.unisannio.easylist.listservice.model.ListEntity;

public class ListRepository {

    private final ListDao listDao;
    private final LiveData<List<ListEntity>> allLists;

    public ListRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        listDao = db.listDao();
        allLists = listDao.getAllLists();
    }

    public LiveData<List<ListEntity>> getAllLists() {
        return allLists;
    }

    public void insertList(ListEntity list) {
        AppDatabase.databaseWriteExecutor.execute(() -> listDao.insert(list));
    }

    public void deleteList(ListEntity list) {
        AppDatabase.databaseWriteExecutor.execute(() -> listDao.deleteList(list.id));
    }

    public void updateListName(int listId, String newName) {
        AppDatabase.databaseWriteExecutor.execute(() -> listDao.updateList(listId, newName));
    }
}
