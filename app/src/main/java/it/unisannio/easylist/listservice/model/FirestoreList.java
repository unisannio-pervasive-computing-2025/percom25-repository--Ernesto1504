package it.unisannio.easylist.listservice.model;

public class FirestoreList {
    public String firestoreId;
    public String name;

    public FirestoreList() {} // necessario per Firestore

    public FirestoreList(String firestoreId, String name) {
        this.firestoreId = firestoreId;
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }
}
