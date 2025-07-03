package it.unisannio.easylist.listservice.model;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

//Classe per gestire gli oggetti List di Room
@Entity(tableName = "lists")
public class ListEntity {
    // Attributi della classe ListEntity
    @PrimaryKey(autoGenerate = true)
    public int id;

    // Nome della lista
    @NonNull
    @ColumnInfo(name = "name")
    public String name;

    // Costruttore di default richiesto da Room
    public ListEntity(@NonNull String name) {
        this.name = name;
    }

    // Costruttore con id, utile per test e operazioni specifiche
    @Override
    public String toString() {
        return name;
    }
}
