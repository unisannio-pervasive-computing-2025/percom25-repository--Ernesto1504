package it.unisannio.studenti.barbato4.e.spesa.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Delete;

import java.util.List;

import it.unisannio.studenti.barbato4.e.spesa.model.ListModel;

@Dao
public interface ListDao {
    @Insert
    void insert(ListModel list);
/*
    @Query("SELECT * FROM ListModel")
    List<ListModel> getAllLists();
*/
    @Delete
    void delete(ListModel list);
}
