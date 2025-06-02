package it.unisannio.easylist.listservice.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

import it.unisannio.easylist.listservice.model.ListEntity;

@Dao
public interface ListDao {
    @Insert
    void insert(ListEntity list);

    @Query("SELECT * FROM lists")
    LiveData<List<ListEntity>> getAllLists();
}
