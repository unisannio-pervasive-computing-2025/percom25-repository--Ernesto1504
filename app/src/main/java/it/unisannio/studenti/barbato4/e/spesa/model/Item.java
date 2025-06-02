package it.unisannio.studenti.barbato4.e.spesa.model;

import java.io.Serializable; //libreria per gestire oggetti serializzati, cioè trasformati in sequenze di byte
//per poter inviare oggetti in rete o memorizzarli in un file o un database
//classe che rappresenta un elemento della lista di spesa
import androidx.room.ColumnInfo;
import androidx.room.Entity; //libreria per gestire le entità di Room
import androidx.room.PrimaryKey; //libreria per gestire le chiavi primarie di Room

@Entity(tableName = "item") //indica che questa classe rappresenta una tabella di Room con il nome "item"
public class Item implements Serializable {
    @PrimaryKey(autoGenerate = true) //indica che questo campo è una chiave primaria e viene generato automaticamente
    public int id; //id dell'elemento della lista
    @ColumnInfo(name = "title")
    public String title; //titolo dell'elemento della lista

    //costruttore di default della classe Item
    public Item(){
    }

    //costruttore della classe Item, inizializza il campo title con il valore passato come parametro
    public Item(String title) {
        this.title = title;
    }

    //restituisce il valore del campo title
    public String getTitle() {
        return title;
    }

    //imposta il valore del campo title
    public void setTitle(String title){
        this.title=title;
    }
}