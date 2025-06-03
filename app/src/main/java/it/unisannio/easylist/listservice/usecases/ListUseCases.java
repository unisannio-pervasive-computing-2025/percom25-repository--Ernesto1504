package it.unisannio.easylist.listservice.usecases;

import java.util.List;

import it.unisannio.easylist.listservice.model.Item;
import it.unisannio.easylist.listservice.model.ListEntity;
import it.unisannio.easylist.listservice.repository.ItemRepository;

import androidx.lifecycle.LiveData;

//Classe per gestire le operazioni di lista
public class ListUseCases {
    private final ItemRepository repository; //Classe per gestire gli oggetti Item

    //Costruttore
    public ListUseCases(ItemRepository repository) {
        this.repository = repository;
    }

    //Metodi per le operazioni di lista
    public void addItem(Item item) {
        repository.insert(item);
    }

    //Metodi per l'aggiunta di una lista
    public void addList(ListEntity list) {
        repository.insertList(list);
    }

    //Metodi per la cancellazione di una lista
    public void deleteItem(Item item) {
        repository.delete(item);
    }

    //Metodi per l'aggiornamento di una lista
    public void updateItem(Item item, String newName) {
        repository.update(item, newName);
    }

    //Metodi per prendere gli oggetti di una lista
    public LiveData<List<Item>> getItemsForList(int listId) {
        return repository.getItemsForList(listId);
    }

    //Metodi per prendere tutte le liste
    public LiveData<List<ListEntity>> getAllLists() {
        return repository.getAllLists();
    }
}
