package it.unisannio.easylist.authservice.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import it.unisannio.easylist.common.FirebaseService;

public class UserHomeViewModel extends ViewModel {

    private FirebaseAuth mAuth;
    private MutableLiveData<FirebaseUser> currentUserLiveData = new MutableLiveData<>();

    public UserHomeViewModel() {
        mAuth = FirebaseService.getInstance().getAuth();
        loadCurrentUser();
    }

    private void loadCurrentUser() {
        FirebaseUser user = mAuth.getCurrentUser();
        currentUserLiveData.postValue(user);
    }

    public LiveData<FirebaseUser> getCurrentUser() {
        return currentUserLiveData;
    }

    public void refreshUser() {
        loadCurrentUser();
    }
}
