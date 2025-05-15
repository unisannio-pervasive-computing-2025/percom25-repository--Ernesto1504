package it.unisannio.studenti.barbato4.e.spesa.data;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import it.unisannio.studenti.barbato4.e.spesa.model.Item;
import it.unisannio.studenti.barbato4.e.spesa.model.ListModel;

@Database(entities = {Item.class, ListModel.class}, version = 1)
public abstract class ItemDatabase extends RoomDatabase {
    public abstract ItemDao itemDao();
    public abstract ListDao listDao();
}
