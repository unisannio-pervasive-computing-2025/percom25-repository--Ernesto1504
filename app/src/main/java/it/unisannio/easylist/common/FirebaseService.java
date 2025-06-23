package it.unisannio.easylist.common;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.auth.FirebaseAuth;

import com.google.firebase.database.FirebaseDatabase;

public class FirebaseService {

    private static FirebaseService instance;

    private final FirebaseFirestore firestore;
    private final FirebaseStorage storage;
    private final FirebaseAuth auth;
    private final FirebaseDatabase database;

    private FirebaseService() {
        firestore = FirebaseFirestore.getInstance();
        firestore.useEmulator("10.0.2.2", 8182);

        storage = FirebaseStorage.getInstance();
        storage.useEmulator("10.0.2.2", 9199);

        auth = FirebaseAuth.getInstance();
        auth.useEmulator("10.0.2.2", 9099);

        database = FirebaseDatabase.getInstance();
        database.useEmulator("10.0.2.2", 9100); // Porta predefinita per Realtime Database Emulator
    }

    public static synchronized FirebaseService getInstance() {
        if (instance == null) {
            instance = new FirebaseService();
        }
        return instance;
    }

    public FirebaseFirestore getFirestore() {
        return firestore;
    }

    public FirebaseStorage getStorage() {
        return storage;
    }

    public FirebaseAuth getAuth() {
        return auth;
    }

    public FirebaseDatabase getDatabase() {
        return database;
    }
}

