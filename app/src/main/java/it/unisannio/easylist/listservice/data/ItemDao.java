package it.unisannio.easylist.listservice.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

import it.unisannio.easylist.listservice.model.Item;

@Dao
public interface ItemDao {
    @Insert
    void insert(Item item);

    @Query("SELECT * FROM items WHERE listId = :listId")
    LiveData<List<Item>> getItemsForList(int listId);

    @Query("DELETE FROM items WHERE id = :itemId")
    void deleteById(int itemId);

    @Query("UPDATE items SET name = :newName WHERE id = :itemId")
    void updateItemName(int itemId, String newName);
}
