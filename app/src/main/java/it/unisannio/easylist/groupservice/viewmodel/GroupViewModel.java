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
    // ViewModel per gestire la logica dei gruppi e delle liste della spesa
    private final GroupRepository repository = new GroupRepository();

    // Metodo per creare un nuovo gruppo
    public LiveData<String> createGroup(String groupName) {
        return repository.createGroup(groupName);
    }

    // Metodo per aggiungere un utente a un gruppo tramite codice di invito
    public LiveData<Boolean> joinGroupByInviteCode(String inviteCode) {
        return repository.joinGroupByInviteCode(inviteCode);
    }

    // Metodo per aggiungere un utente a un gruppo tramite ID del gruppo
    public LiveData<List<Group>> getUserGroups() {
        return repository.getUserGroups();
    }

    // Metodo per ottenere i dettagli di un gruppo specifico
    public LiveData<List<ShoppingList>> getShoppingListsForGroup(String groupId) {
        return repository.getShoppingListsForGroup(groupId);
    }

    // Metodo per aggiungere una lista della spesa a un gruppo
    public Task<DocumentReference> addShoppingListToGroup(String groupId, ShoppingList list) {
        return repository.addShoppingListToGroup(groupId, list);
    }

    // Metodo per rimuovere una lista della spesa da un gruppo
    public LiveData<Group> getGroupById(String groupId) {
        return repository.getGroupById(groupId);
    }
}
