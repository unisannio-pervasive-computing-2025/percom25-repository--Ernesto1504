package it.unisannio.easylist.listservice.repository;

import androidx.lifecycle.LiveData;
import android.app.Application;

import java.util.List;

import it.unisannio.easylist.listservice.data.AppDatabase;
import it.unisannio.easylist.listservice.model.Item;
import it.unisannio.easylist.listservice.data.ItemDao;
import it.unisannio.easylist.listservice.data.ListDao;
import it.unisannio.easylist.listservice.model.ListEntity;

//Classe per gestire gli oggetti Item di Room
public class ItemRepository {
    private final ItemDao itemDao; //Interfaccia per gestire gli oggetti Item
    private final ListDao listDao; //Interfaccia per gestire gli oggetti List

    // Costruttore con parametri
    public ItemRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        itemDao = db.itemDao();
        listDao = db.listDao();
    }

    //Metodi per gestire gli oggetti Item
    public void insert(Item item) {
        AppDatabase.databaseWriteExecutor.execute(() -> itemDao.insert(item));
    }

    //Metodi per gestire gli oggetti List
    public void insertList(ListEntity list) {
        AppDatabase.databaseWriteExecutor.execute(() -> listDao.insert(list));
    }

    //Metodi per ottenere gli oggetti Item
    public LiveData<List<Item>> getItemsForList(int listId) {
        return itemDao.getItemsForList(listId);
    }

    //Metodi per ottenere gli oggetti List
    public LiveData<List<ListEntity>> getAllLists() {
        return listDao.getAllLists();
    }

    //Metodi per eliminare gli oggetti Item
    public void delete(Item item) {
        AppDatabase.databaseWriteExecutor.execute(() -> itemDao.deleteById(item.id));
    }

    //Metodi per aggiornare gli oggetti Item
    public void update(Item item, String newName) {
        AppDatabase.databaseWriteExecutor.execute(() -> itemDao.updateItemName(item.id, newName));
    }

    public void updateQuantita(int itemId, int quantita) {
        AppDatabase.databaseWriteExecutor.execute(() -> itemDao.updateQuantita(itemId, quantita));
    }
}

