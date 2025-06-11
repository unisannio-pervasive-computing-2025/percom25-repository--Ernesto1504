package it.unisannio.easylist.listservice.data;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import it.unisannio.easylist.listservice.model.Item;
import it.unisannio.easylist.listservice.model.ListEntity;

//Classe per gestire il database Room
@Database(entities = {Item.class, ListEntity.class}, version = 5, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    private static AppDatabase instance; //Oggetto per gestire il database

    public abstract ItemDao itemDao(); //Interfaccia per gestire gli oggetti Item
    public abstract ListDao listDao(); //Interfaccia per gestire gli oggetti List

    //Classe per gestire il database Room
    public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(4);

    //Metodo per ottenere l'istanza del database
    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "item_database")
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}

