package it.unisannio.easylist.listservice.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

import it.unisannio.easylist.listservice.model.ListEntity;

//Classe per gestire gli oggetti List di Room
@Dao
public interface ListDao {
    //Metodi per gestire gli oggetti List
    @Insert
    void insert(ListEntity list);

    //Metodi per ottenere gli oggetti List
    @Query("SELECT * FROM lists")
    LiveData<List<ListEntity>> getAllLists();

    @Query("DELETE FROM lists WHERE id = :listId")
    void deleteList(int listId);

    @Query("UPDATE lists SET name = :newName WHERE id = :listId")
    void updateList(int listId, String newName);
}
