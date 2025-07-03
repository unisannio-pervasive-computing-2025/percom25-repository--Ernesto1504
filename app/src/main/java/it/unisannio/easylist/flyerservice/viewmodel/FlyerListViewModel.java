package it.unisannio.easylist.flyerservice.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

import it.unisannio.easylist.flyerservice.repository.FlyerRepository;

public class FlyerListViewModel extends ViewModel {

    // ViewModel per la lista dei volantini
    private final FlyerRepository repository = new FlyerRepository();
    private final LiveData<List<String>> flyerNames = repository.getFlyerNames();
    public LiveData<List<String>> getFlyerNames() {
        return flyerNames;
    }
}
