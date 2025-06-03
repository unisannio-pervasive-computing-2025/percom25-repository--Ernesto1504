package it.unisannio.easylist.authservice.ui;

import android.app.Application;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;

import com.google.firebase.firestore.FirebaseFirestore;

//Classe per inizializzare Firebase
public class FirebaseActivity extends Application {
    @Override
    public void onCreate() {
        super.onCreate();

        // Inizializza Firebase
        FirebaseApp.initializeApp(this);

        FirebaseAuth.getInstance().useEmulator("10.0.2.2", 9099);

        FirebaseFirestore.getInstance().useEmulator("10.0.2.2", 8182);
    }

}