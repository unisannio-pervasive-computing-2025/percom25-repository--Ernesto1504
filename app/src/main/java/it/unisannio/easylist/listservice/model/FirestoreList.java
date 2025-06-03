package it.unisannio.easylist.listservice.model;

//Classe per gestire le liste di firebase
public class FirestoreList {
    public String firestoreId;
    public String name;

    public FirestoreList() {}

    // Costruttore con parametri
    public FirestoreList(String firestoreId, String name) {
        this.firestoreId = firestoreId;
        this.name = name;
    }

    // Metodo toString per la rappresentazione in stringa dell'oggetto
    @Override
    public String toString() {
        return name;
    }
}
