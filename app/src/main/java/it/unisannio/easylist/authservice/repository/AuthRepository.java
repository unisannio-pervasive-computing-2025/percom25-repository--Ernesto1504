package it.unisannio.easylist.authservice.repository;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import it.unisannio.easylist.common.FirebaseService;

public class AuthRepository {
    private FirebaseAuth mAuth;

    public AuthRepository() {
        mAuth = FirebaseService.getInstance().getAuth();
    }

    public void login(String email, String password, AuthCallback callback) {
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> callback.onSuccess(mAuth.getCurrentUser()))
                .addOnFailureListener(callback::onFailure);
    }

    public void register(String email, String password, AuthCallback callback) {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> callback.onSuccess(mAuth.getCurrentUser()))
                .addOnFailureListener(callback::onFailure);
    }

    public FirebaseUser getCurrentUser() {
        return mAuth.getCurrentUser();
    }

    public interface AuthCallback {
        void onSuccess(FirebaseUser user);
        void onFailure(Exception e);
    }
}
