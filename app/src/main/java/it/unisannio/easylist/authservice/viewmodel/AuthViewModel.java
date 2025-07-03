package it.unisannio.easylist.authservice.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseUser;

import it.unisannio.easylist.authservice.repository.AuthRepository;

public class AuthViewModel extends ViewModel {

    // Repository per la gestione dell'autenticazione
    private final AuthRepository authRepository;
    // LiveData per l'utente autenticato e gli errori
    private final MutableLiveData<FirebaseUser> userLiveData = new MutableLiveData<>();
    // LiveData per gli errori di autenticazione
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    // Costruttore del ViewModel
    public AuthViewModel() {
        authRepository = new AuthRepository();
    }

    public LiveData<FirebaseUser> getUser() {
        return userLiveData;
    }

    public LiveData<String> getError() {
        return errorLiveData;
    }

    // Metodi per il login
    public void login(String email, String password) {
        authRepository.login(email, password, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(FirebaseUser user) {
                userLiveData.postValue(user);
            }

            @Override
            public void onFailure(Exception e) {
                errorLiveData.postValue(e.getMessage());
            }
        });
    }

    // Metodo per la registrazione di un nuovo utente
    public void register(String email, String password) {
        authRepository.register(email, password, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(FirebaseUser user) {
                userLiveData.postValue(user);
            }

            @Override
            public void onFailure(Exception e) {
                errorLiveData.postValue(e.getMessage());
            }
        });
    }
}

