package it.unisannio.easylist.listservice.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

//Classe per gestire gli oggetti Item di Room
@Entity(tableName = "items",
        foreignKeys = @ForeignKey(entity = ListEntity.class,
                parentColumns = "id",
                childColumns = "listId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@androidx.room.Index("listId")}
)
public class Item {
    // Attributi della classe Item
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;

    public int listId;

    public int quantità;

    public Item(String name, int listId, int quantità) {
        this.name = name;
        this.listId = listId;
        this.quantità = quantità;
    }
}
