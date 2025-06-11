package it.unisannio.easylist.listservice.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;

import it.unisannio.easylist.listservice.data.AppDatabase;
import it.unisannio.easylist.listservice.model.Item;
import it.unisannio.easylist.listservice.repository.ItemRepository;

public class ItemViewModel extends AndroidViewModel {
    private final ItemRepository repository;

    public ItemViewModel(@NonNull Application application) {
        super(application);
        repository = new ItemRepository(application);
    }

    public void insert(Item item) {
        repository.insert(item);
    }

    public void update(Item item, String newName) {
        repository.update(item, newName);
    }

    public void updateQuantita(int itemId, int quantita) {
        repository.updateQuantita(itemId, quantita);
    }

    public void delete(Item item) {
        repository.delete(item);
    }
}

