package it.unisannio.easylist.authservice.repository;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import it.unisannio.easylist.common.FirebaseService;

public class AuthRepository {
    // Repository per la gestione dell'autenticazione con Firebase
    private final FirebaseAuth mAuth;
    // Singleton per l'istanza di FirebaseAuth
    public AuthRepository() {
        mAuth = FirebaseService.getInstance().getAuth();
    }

    // Metodo per il login con email e password
    public void login(String email, String password, AuthCallback callback) {
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> callback.onSuccess(mAuth.getCurrentUser()))
                .addOnFailureListener(callback::onFailure);
    }

    // Metodo per la registrazione con email e password
    public void register(String email, String password, AuthCallback callback) {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> callback.onSuccess(mAuth.getCurrentUser()))
                .addOnFailureListener(callback::onFailure);
    }

    // Metodo per il logout
    public interface AuthCallback {
        void onSuccess(FirebaseUser user);
        void onFailure(Exception e);
    }
}
