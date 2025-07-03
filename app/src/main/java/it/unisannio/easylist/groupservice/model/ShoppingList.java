package it.unisannio.easylist.groupservice.model;

import android.util.Log;

import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import it.unisannio.easylist.listservice.model.FirestoreItem;

public class ShoppingList {
    private String id;
    private String name;
    private String userId;
    private List<FirestoreItem> items;

    public ShoppingList() {
        items = new ArrayList<>();
    }

    public ShoppingList(String id, String name, String userId, List<FirestoreItem> items) {
        this.id = id;
        this.name = name;
        this.userId = userId;
        this.items = items != null ? items : new ArrayList<>();
    }

    // Getters e Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public List<FirestoreItem> getItems() {
        return items;
    }

    public void setItems(List<FirestoreItem> items) {
        this.items = items;
    }

    public static ShoppingList fromDocument(DocumentSnapshot document) {
        if (document == null || !document.exists()) {
            return null;
        }

        String id = document.getId();
        String name = document.getString("name");
        String userId = document.getString("ownerId");

        List<FirestoreItem> items = new ArrayList<>();

        Object itemsObj = document.get("items");
        if (itemsObj instanceof List) {
            List<Map<String, Object>> rawItems = (List<Map<String, Object>>) itemsObj;
            for (Map<String, Object> rawItem : rawItems) {
                FirestoreItem item = new FirestoreItem();
                item.setFirestoreId((String) rawItem.get("firestoreId"));
                item.setName((String) rawItem.get("name"));
                item.setItemKey((String) rawItem.get("itemKey"));

                Object priceObj = rawItem.get("price");
                if (priceObj instanceof Number) {
                    item.setPrice(((Number) priceObj).doubleValue());
                }

                Object quantityObj = rawItem.get("quantity");
                if (quantityObj instanceof Number) {
                    item.setQuantity(((Number) quantityObj).intValue());
                }

                items.add(item);
            }
        } else {
            Log.w("ShoppingList", "Campo 'items' assente o non nel formato corretto per il documento " + id);
        }

        return new ShoppingList(id, name, userId, items);
    }
}
