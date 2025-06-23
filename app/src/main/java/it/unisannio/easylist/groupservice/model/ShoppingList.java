package it.unisannio.easylist.groupservice.model;

import java.util.List;

public class ShoppingList {
    private String listId;
    private String name;
    private List<String> items;  // Nome prodotti o id dei prodotti
    private String createdBy;

    public ShoppingList() {}  // Necessario per Firebase

    public ShoppingList(String listId, String name, List<String> items, String createdBy) {
        this.listId = listId;
        this.name = name;
        this.items = items;
        this.createdBy = createdBy;
    }

    public String getListId() {
        return listId;
    }

    public void setListId(String listId) {
        this.listId = listId;
    }

    public String getName() {
        return name;
    }
}
