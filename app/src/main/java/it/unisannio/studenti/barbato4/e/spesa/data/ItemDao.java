package it.unisannio.studenti.barbato4.e.spesa.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Delete;

import java.util.List;

import it.unisannio.studenti.barbato4.e.spesa.model.Item;

@Dao
public interface ItemDao {
    @Insert
    void insert(Item item);

    @Query("SELECT * FROM Item")
    List<Item> getAllItems();

    @Delete
    void delete(Item item);
}
