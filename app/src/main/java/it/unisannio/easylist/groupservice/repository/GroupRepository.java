package it.unisannio.easylist.groupservice.repository;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import it.unisannio.easylist.groupservice.model.Group;
import it.unisannio.easylist.groupservice.model.ShoppingList;

public class GroupRepository {

    private final FirebaseFirestore firestore = FirebaseFirestore.getInstance();
    private static final String COLLECTION_GROUPS = "groups";

    public LiveData<String> createGroup(String groupName) {
        MutableLiveData<String> inviteCodeLiveData = new MutableLiveData<>();

        String inviteCode = generateInviteCode();
        List<String> members = new ArrayList<>();
        String currentUserId = getCurrentUserId();
        members.add(currentUserId);

        Map<String, Object> groupData = new HashMap<>();
        groupData.put("adminUserId", currentUserId);
        groupData.put("groupName", groupName);
        groupData.put("memberUserIds", members);
        groupData.put("inviteCode", inviteCode);

        firestore.collection(COLLECTION_GROUPS)
                .add(groupData)
                .addOnSuccessListener(documentReference -> {
                    inviteCodeLiveData.setValue(inviteCode);
                })
                .addOnFailureListener(e -> {
                    Log.e("GroupRepository", "Errore creazione gruppo", e);  // GUARDA QUESTO LOG
                    inviteCodeLiveData.setValue(null);
                });

        return inviteCodeLiveData;
    }

    private String generateInviteCode() {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random rnd = new Random();
        StringBuilder code = new StringBuilder(6);
        for (int i = 0; i < 6; i++) {
            code.append(characters.charAt(rnd.nextInt(characters.length())));
        }
        return code.toString();
    }

    public LiveData<Boolean> joinGroupByInviteCode(String inviteCode) {
        MutableLiveData<Boolean> resultLiveData = new MutableLiveData<>();
        String currentUserId = getCurrentUserId();
        if (currentUserId == null) {
            Log.e("GroupRepository", "Utente non autenticato");
            resultLiveData.setValue(false);
            return resultLiveData;
        }

        firestore.collection(COLLECTION_GROUPS)
                .whereEqualTo("inviteCode", inviteCode)
                .limit(1)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        DocumentReference groupDoc = queryDocumentSnapshots.getDocuments().get(0).getReference();
                        groupDoc.update("memberUserIds", FieldValue.arrayUnion(currentUserId))
                                .addOnSuccessListener(aVoid -> resultLiveData.setValue(true))
                                .addOnFailureListener(e -> {
                                    Log.e("GroupRepository", "Errore aggiornamento membri gruppo", e);
                                    resultLiveData.setValue(false);
                                });
                    } else {
                        resultLiveData.setValue(false);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("GroupRepository", "Errore ricerca gruppo per codice invito", e);
                    resultLiveData.setValue(false);
                });

        return resultLiveData;
    }

    public LiveData<List<Group>> getUserGroups() {
        MutableLiveData<List<Group>> groupsLiveData = new MutableLiveData<>();
        String currentUserId = getCurrentUserId();

        firestore.collection(COLLECTION_GROUPS)
                .whereArrayContains("memberUserIds", currentUserId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Group> groups = new ArrayList<>();
                    for (var document : queryDocumentSnapshots.getDocuments()) {
                        Group group = document.toObject(Group.class);
                        if (group != null) {
                            group.setGroupId(document.getId());  // Imposta l'ID documento Firestore
                            groups.add(group);
                        }
                    }
                    groupsLiveData.setValue(groups);
                })
                .addOnFailureListener(e -> groupsLiveData.setValue(null));

        return groupsLiveData;
    }

    // Per shopping lists, supponendo che siano sottocollezioni dentro ogni gruppo

    public LiveData<List<ShoppingList>> getShoppingListsForGroup(String groupId) {
        MutableLiveData<List<ShoppingList>> listsLiveData = new MutableLiveData<>();

        firestore.collection(COLLECTION_GROUPS)
                .document(groupId)
                .collection("lists")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<ShoppingList> lists = new ArrayList<>();
                    for (var document : queryDocumentSnapshots.getDocuments()) {
                        ShoppingList list = document.toObject(ShoppingList.class);
                        if (list != null) {
                            list.setListId(document.getId());
                            lists.add(list);
                        }
                    }
                    listsLiveData.setValue(lists);
                })
                .addOnFailureListener(e -> listsLiveData.setValue(null));

        return listsLiveData;
    }

    public Task<DocumentReference> addShoppingListToGroup(String groupId, ShoppingList list) {
        return firestore.collection(COLLECTION_GROUPS)
                .document(groupId)
                .collection("lists")
                .add(list);
    }

    private String getCurrentUserId() {
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            return FirebaseAuth.getInstance().getCurrentUser().getUid();
        } else {
            return null;
        }
    }

    public LiveData<Group> getGroupById(String groupId) {
        MutableLiveData<Group> groupLiveData = new MutableLiveData<>();

        firestore.collection(COLLECTION_GROUPS)
                .document(groupId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Group group = documentSnapshot.toObject(Group.class);
                        if (group != null) {
                            group.setGroupId(documentSnapshot.getId());
                        }
                        groupLiveData.setValue(group);
                    } else {
                        groupLiveData.setValue(null);
                    }
                })
                .addOnFailureListener(e -> groupLiveData.setValue(null));

        return groupLiveData;
    }

}
