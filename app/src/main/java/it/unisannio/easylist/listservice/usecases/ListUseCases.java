package it.unisannio.easylist.listservice.usecases;

import java.util.List;

import it.unisannio.easylist.listservice.model.Item;
import it.unisannio.easylist.listservice.model.ListEntity;
import it.unisannio.easylist.listservice.repository.ItemRepository;
import it.unisannio.easylist.listservice.repository.ListRepository;

import androidx.lifecycle.LiveData;

//Classe per gestire le operazioni di lista
public class ListUseCases {
    private final ItemRepository repository; //Classe per gestire gli oggetti Item

    private final ListRepository listRepository; //Classe per gestire gli oggetti List

    //Costruttore
    public ListUseCases(ItemRepository repository, ListRepository listRepository) {
        this.repository = repository;
        this.listRepository = listRepository;
    }

    //Metodi per le operazioni di lista
    public void addItem(Item item) {
        repository.insert(item);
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

    //Metodi per l'aggiunta di una lista
    public void addList(ListEntity list) {
        listRepository.insertList(list);
    }

    //Metodi per la cancellazione di una lista
    public void deleteList(ListEntity list) {
        listRepository.deleteList(list);
    }

    //Metodi per l'aggiornamento di una lista
    public void updateListName(int listId, String newName) {
        listRepository.updateListName(listId, newName);
    }

    public void updateQuantita(int itemId, int quantita) {
        repository.updateQuantita(itemId, quantita);
    }

    //Metodi per prendere tutte le liste
    public LiveData<List<ListEntity>> getAllLists() {
        return repository.getAllLists();
    }
}
