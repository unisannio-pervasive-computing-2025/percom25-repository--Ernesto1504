package it.unisannio.easylist.listservice.repository;

import androidx.lifecycle.LiveData;
import android.app.Application;

import java.util.List;

import it.unisannio.easylist.listservice.data.AppDatabase;
import it.unisannio.easylist.listservice.model.Item;
import it.unisannio.easylist.listservice.data.ItemDao;
import it.unisannio.easylist.listservice.data.ListDao;
import it.unisannio.easylist.listservice.model.ListEntity;

public class ItemRepository {
    private final ItemDao itemDao;
    private final ListDao listDao;

    public ItemRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        itemDao = db.itemDao();
        listDao = db.listDao();
    }

    public void insert(Item item) {
        AppDatabase.databaseWriteExecutor.execute(() -> itemDao.insert(item));
    }

    public void insertList(ListEntity list) {
        AppDatabase.databaseWriteExecutor.execute(() -> listDao.insert(list));
    }

    public LiveData<List<Item>> getItemsForList(int listId) {
        return itemDao.getItemsForList(listId);
    }

    public LiveData<List<ListEntity>> getAllLists() {
        return listDao.getAllLists();
    }

    public void delete(Item item) {
        AppDatabase.databaseWriteExecutor.execute(() -> itemDao.deleteById(item.id));
    }

    public void update(Item item, String newName) {
        AppDatabase.databaseWriteExecutor.execute(() -> itemDao.updateItemName(item.id, newName));
    }
}

