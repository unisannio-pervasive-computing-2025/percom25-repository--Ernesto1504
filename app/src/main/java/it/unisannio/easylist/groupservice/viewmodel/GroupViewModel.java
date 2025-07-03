package it.unisannio.easylist.groupservice.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;

import java.util.List;

import it.unisannio.easylist.groupservice.model.Group;
import it.unisannio.easylist.groupservice.model.ShoppingList;
import it.unisannio.easylist.groupservice.repository.GroupRepository;
import it.unisannio.easylist.common.FirebaseService;

/**
 * ViewModel che gestisce la logica relativa ai gruppi e alle liste della spesa.
 */
public class GroupViewModel extends ViewModel {

    private final GroupRepository repository = new GroupRepository();
    private final FirebaseService firebaseService = FirebaseService.getInstance();

    /** Crea un nuovo gruppo. */
    public LiveData<String> createGroup(String groupName) {
        return repository.createGroup(groupName);
    }

    /** Unisce l'utente corrente a un gruppo tramite codice invito. */
    public LiveData<Boolean> joinGroupByInviteCode(String inviteCode) {
        return repository.joinGroupByInviteCode(inviteCode);
    }

    /** Restituisce i gruppi a cui l'utente appartiene. */
    public LiveData<List<Group>> getUserGroups() {
        return repository.getUserGroups();
    }

    /** Ottiene un gruppo specifico tramite ID. */
    public LiveData<Group> getGroupById(String groupId) {
        return repository.getGroupById(groupId);
    }

    /** Ottiene le liste della spesa di un gruppo. */
    public LiveData<List<ShoppingList>> getShoppingListsForGroup(String groupId) {
        return repository.getShoppingListsForGroup(groupId);
    }

    /** Aggiunge una nuova lista della spesa a un gruppo. */
    public Task<DocumentReference> addShoppingListToGroup(String groupId, ShoppingList list) {
        return repository.addShoppingListToGroup(groupId, list);
    }

    /** Aggiorna il nome del gruppo. */
    public Task<Void> updateGroupName(String groupId, String newName) {
        return repository.updateGroupName(groupId, newName);
    }

    public Task<Void> deleteGroup(String groupId) {
        return repository.deleteGroup(groupId);
    }
}