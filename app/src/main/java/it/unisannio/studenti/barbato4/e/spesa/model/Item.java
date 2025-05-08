package it.unisannio.studenti.barbato4.e.spesa.model;

import java.io.Serializable; //libreria per gestire oggetti serializzati, cioè trasformati in sequenze di byte
//per poter inviare oggetti in rete o memorizzarli in un file o un database
//classe che rappresenta un elemento della lista di spesa
public class Item implements Serializable {
    private String title; //titolo dell'elemento della lista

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