package it.unisannio.easylist.authservice.ui;

import android.app.Application;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;

import com.google.firebase.firestore.FirebaseFirestore;

public class FirebaseActivity extends Application {
    @Override
    public void onCreate() {
        super.onCreate();

        FirebaseApp.initializeApp(this);

        FirebaseAuth.getInstance().useEmulator("10.0.2.2", 9099);

        // Se usi Firestore, inizializzalo anche qui
        FirebaseFirestore.getInstance().useEmulator("10.0.2.2", 8182);
    }

}