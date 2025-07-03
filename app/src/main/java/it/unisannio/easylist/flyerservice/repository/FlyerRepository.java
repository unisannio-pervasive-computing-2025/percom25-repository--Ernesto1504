package it.unisannio.easylist.flyerservice.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.List;

import it.unisannio.easylist.common.FirebaseService;

public class FlyerRepository {
    private final StorageReference flyersRef;

    //Responsabile per la gestione dei dati dei volantini
    public FlyerRepository() {
        flyersRef = FirebaseService.getInstance()
                .getStorage()
                .getReference("flyers");
    }

    // Metodo per ottenere i nomi dei volantini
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
