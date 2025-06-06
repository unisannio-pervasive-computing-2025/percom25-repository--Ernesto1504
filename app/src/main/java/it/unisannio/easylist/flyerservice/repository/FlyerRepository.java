package it.unisannio.easylist.flyerservice.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.List;

public class FlyerRepository {

    private final FirebaseStorage storage;
    private final StorageReference flyersRef;

    public FlyerRepository() {
        storage = FirebaseStorage.getInstance();
        storage.useEmulator("10.0.2.2", 9199); // Firebase emulator
        flyersRef = storage.getReference("flyers");
    }

    public LiveData<List<String>> getFlyerNames() {
        MutableLiveData<List<String>> flyerNamesLiveData = new MutableLiveData<>();
        flyersRef.listAll().addOnSuccessListener(result -> {
            List<String> names = new ArrayList<>();
            result.getItems().forEach(item -> names.add(item.getName()));
            flyerNamesLiveData.setValue(names);
        }).addOnFailureListener(e -> flyerNamesLiveData.setValue(null));
        return flyerNamesLiveData;
    }
}
