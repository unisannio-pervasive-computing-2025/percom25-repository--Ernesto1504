package it.unisannio.easylist.common;

import android.util.Log;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.auth.FirebaseAuth;
public class FirebaseService {

    // Singleton instance di FirebaseService
    private static FirebaseService instance;
    // Istanze dei servizi Firebase
    private final FirebaseFirestore firestore;
    private final FirebaseStorage storage;
    private final FirebaseAuth auth;

    // Costruttore privato per inizializzare i servizi Firebase
    private FirebaseService() {
        firestore = FirebaseFirestore.getInstance();
        firestore.useEmulator("10.0.2.2", 8182);

        storage = FirebaseStorage.getInstance();
        storage.useEmulator("10.0.2.2", 9199);

        auth = FirebaseAuth.getInstance();
        auth.useEmulator("10.0.2.2", 9099);

        Log.d("FirebaseService", "FirebaseService initialized with emulators");
    }

    // Metodo per ottenere l'istanza singleton di FirebaseService
    public static synchronized FirebaseService getInstance() {
        if (instance == null) {
            instance = new FirebaseService();
        }
        return instance;
    }

    // Metodi per ottenere le istanze dei servizi Firebase
    public FirebaseFirestore getFirestore() {
        return firestore;
    }

    public FirebaseStorage getStorage() {
        return storage;
    }
    public FirebaseAuth getAuth() {
        return auth;
    }
}

