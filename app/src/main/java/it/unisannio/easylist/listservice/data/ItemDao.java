package it.unisannio.easylist.listservice.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

import it.unisannio.easylist.listservice.model.Item;

//Classe per gestire gli oggetti Item di Room
@Dao
public interface ItemDao {
    //Metodi per gestire gli oggetti Item
    @Insert
    void insert(Item item);

    //Metodi per ottenere gli oggetti Item
    @Query("SELECT * FROM items WHERE listId = :listId")
    LiveData<List<Item>> getItemsForList(int listId);

    //Metodi per eliminare gli oggetti Item
    @Query("DELETE FROM items WHERE id = :itemId")
    void deleteById(int itemId);

    //Metodi per aggiornare gli oggetti Item
    @Query("UPDATE items SET name = :newName WHERE id = :itemId")
    void updateItemName(int itemId, String newName);

    @Query("UPDATE items SET quantità = :quantita WHERE id = :itemId")
    void updateQuantita(int itemId, int quantita);
}
