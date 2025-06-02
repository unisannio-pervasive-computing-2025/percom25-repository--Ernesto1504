package it.unisannio.easylist.listservice.usecases;

import java.util.List;

import it.unisannio.easylist.listservice.model.Item;
import it.unisannio.easylist.listservice.model.ListEntity;
import it.unisannio.easylist.listservice.repository.ItemRepository;

import androidx.lifecycle.LiveData;

public class ListUseCases {
    private final ItemRepository repository;

    public ListUseCases(ItemRepository repository) {
        this.repository = repository;
    }

    public void addItem(Item item) {
        repository.insert(item);
    }

    public void addList(ListEntity list) {
        repository.insertList(list);
    }

    public void deleteItem(Item item) {
        repository.delete(item);
    }

    public void updateItem(Item item, String newName) {
        repository.update(item, newName);
    }

    public LiveData<List<Item>> getItemsForList(int listId) {
        return repository.getItemsForList(listId);
    }

    public LiveData<List<ListEntity>> getAllLists() {
        return repository.getAllLists();
    }
}
