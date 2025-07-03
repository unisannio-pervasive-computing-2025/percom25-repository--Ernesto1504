package it.unisannio.easylist.listservice.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import java.util.List;

import it.unisannio.easylist.listservice.model.Item;
import it.unisannio.easylist.listservice.repository.ItemRepository;
import it.unisannio.easylist.listservice.model.ListEntity;
import it.unisannio.easylist.listservice.repository.ListRepository;
import it.unisannio.easylist.listservice.usecases.ListUseCases;

//Classe per gestire gli oggetti Item
public class ListViewModel extends AndroidViewModel {
    private final ListUseCases useCases; //Classe per gestire le operazioni di lista
    private final MediatorLiveData<List<Item>> items = new MediatorLiveData<>(); //LiveData per gli oggetti Item
    private LiveData<List<Item>> currentSource; //LiveData corrente per gli oggetti Item


    //Costruttore
    public ListViewModel(@NonNull Application application) {
        super(application);
        ItemRepository repository = new ItemRepository(application);
        ListRepository listRepository = new ListRepository(application);
        useCases = new ListUseCases(repository, listRepository);
    }

    //Metodi per le operazioni di lista
    public LiveData<List<Item>> getItemsForList(int listId) {
        return useCases.getItemsForList(listId);
    }

    public LiveData<List<Item>> getItems() {
        return items;
    }

    // Metodo per caricare gli oggetti Item per una lista specifica
    public void loadItemsForList(int listId) {
        if (currentSource != null) {
            items.removeSource(currentSource);
        }
        currentSource = useCases.getItemsForList(listId);
        items.addSource(currentSource, items::setValue);
    }

    // Metodo per caricare tutti gli oggetti List
    public LiveData<List<ListEntity>> getAllLists() {
        return useCases.getAllLists();
    }

    public void insert(Item item) {
        useCases.addItem(item);
    }

    public void insertList(ListEntity list) {
        useCases.addList(list);
    }

    // Metodi per gestire gli oggetti Item e List
    public void delete(Item item) {
        useCases.deleteItem(item);
    }

    public void update(Item item, String newName) {
        useCases.updateItem(item, newName);
    }

    public void deleteList(ListEntity list) {
        useCases.deleteList(list);
    }

    public void updateListName(int listId, String newName) {
        useCases.updateListName(listId, newName);
    }

    public void updateQuantita(int itemId, int quantita) {
        useCases.updateQuantita(itemId, quantita);
    }

}

