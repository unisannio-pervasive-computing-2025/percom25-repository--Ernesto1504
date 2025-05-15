package it.unisannio.studenti.barbato4.e.spesa.ui;

import android.app.Application;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

public class MainActivity extends Application {
    @Override
    public void onCreate() {
        super.onCreate();

        // Configura Firebase emulatori PRIMA che qualsiasi istanza venga usata
        FirebaseAuth.getInstance().useEmulator("10.0.2.2", 9099);
        FirebaseDatabase.getInstance().useEmulator("10.0.2.2", 9100);
    }
}
