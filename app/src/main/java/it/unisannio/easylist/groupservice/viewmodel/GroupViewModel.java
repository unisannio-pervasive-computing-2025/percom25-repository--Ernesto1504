package it.unisannio.easylist.groupservice.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;

import java.util.List;

import it.unisannio.easylist.groupservice.model.Group;
import it.unisannio.easylist.groupservice.model.ShoppingList;
import it.unisannio.easylist.groupservice.repository.GroupRepository;

public class GroupViewModel extends ViewModel {

    private final GroupRepository repository;

    public GroupViewModel() {
        repository = new GroupRepository();
    }

    public LiveData<String> createGroup(String groupName) {
        return repository.createGroup(groupName);
    }

    public LiveData<Boolean> joinGroupByInviteCode(String inviteCode) {
        return repository.joinGroupByInviteCode(inviteCode);
    }

    public LiveData<List<Group>> getUserGroups() {
        return repository.getUserGroups();
    }

    public LiveData<List<ShoppingList>> getShoppingListsForGroup(String groupId) {
        return repository.getShoppingListsForGroup(groupId);
    }

    public Task<DocumentReference> addShoppingListToGroup(String groupId, ShoppingList list) {
        return repository.addShoppingListToGroup(groupId, list);
    }

    public LiveData<Group> getGroupById(String groupId) {
        return repository.getGroupById(groupId);
    }

}
