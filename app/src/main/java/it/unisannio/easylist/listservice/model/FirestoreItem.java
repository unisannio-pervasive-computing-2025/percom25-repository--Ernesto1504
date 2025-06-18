package it.unisannio.easylist.listservice.model;

// Classe per gestire gli oggetti Item di firebase
public class FirestoreItem {
    public String firestoreId;
    public String name;       // Nome completo es: "uova (Bio Coop)"
    public String itemKey;    // Nome normalizzato es: "uova"
    public double price;
    public int quantity;

    public FirestoreItem() {}

    // Costruttore con parametri
    public FirestoreItem(String firestoreId, String name, String itemKey, double price, int quantity) {
        this.firestoreId = firestoreId;
        this.name = name;
        this.itemKey = itemKey;
        this.price = price;
        this.quantity = quantity;
    }

}
