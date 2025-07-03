package it.unisannio.easylist.listservice.model;

import java.util.HashMap;
import java.util.Map;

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

    // Getters e Setters
    public String getFirestoreId() {
        return firestoreId;
    }
    public void setFirestoreId(String firestoreId) {
        this.firestoreId = firestoreId;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getItemKey() {
        return itemKey;
    }
    public void setItemKey(String itemKey) {
        this.itemKey = itemKey;
    }
    public double getPrice() {
        return price;
    }
    public void setPrice(double price) {
        this.price = price;
    }
    public int getQuantity() {
        return quantity;
    }
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Map<String, Object> fromMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("firestoreId", firestoreId);
        map.put("name", name);
        map.put("itemKey", itemKey);
        map.put("price", price);
        map.put("quantity", quantity);
        return map;
    }

}
