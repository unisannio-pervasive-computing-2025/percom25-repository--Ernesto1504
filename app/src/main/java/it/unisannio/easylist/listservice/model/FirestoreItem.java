package it.unisannio.easylist.listservice.model;

public class FirestoreItem {
    public String firestoreId;
    public String name;

    public FirestoreItem() {}

    public FirestoreItem(String firestoreId, String name) {
        this.firestoreId = firestoreId;
        this.name = name;
    }
}