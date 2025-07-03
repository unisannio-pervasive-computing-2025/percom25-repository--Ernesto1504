package it.unisannio.easylist.groupservice.repository;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import it.unisannio.easylist.common.FirebaseService;
import it.unisannio.easylist.groupservice.model.Group;
import it.unisannio.easylist.groupservice.model.ShoppingList;
import it.unisannio.easylist.listservice.model.FirestoreItem;

public class GroupRepository {

    private final FirebaseFirestore firestore = FirebaseFirestore.getInstance();
    private static final String COLLECTION_GROUPS = "groups";
    private static final String SUBCOLLECTION_LISTS = "lists";
    private final FirebaseService firebaseService = FirebaseService.getInstance();

    private String getCurrentUserId() {
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            return FirebaseAuth.getInstance().getCurrentUser().getUid();
        } else {
            return null;
        }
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

    public LiveData<String> createGroup(String groupName) {
        MutableLiveData<String> inviteCodeLiveData = new MutableLiveData<>();

        String inviteCode = generateInviteCode();
        String currentUserId = getCurrentUserId();
        if (currentUserId == null) {
            inviteCodeLiveData.setValue(null);
            return inviteCodeLiveData;
        }

        List<String> members = new ArrayList<>();
        members.add(currentUserId);

        Map<String, Object> groupData = new HashMap<>();
        groupData.put("adminUserId", currentUserId);
        groupData.put("groupName", groupName);
        groupData.put("memberUserIds", members);
        groupData.put("inviteCode", inviteCode);

        firestore.collection(COLLECTION_GROUPS)
                .add(groupData)
                .addOnSuccessListener(documentReference -> inviteCodeLiveData.setValue(inviteCode))
                .addOnFailureListener(e -> {
                    Log.e("GroupRepository", "Errore creazione gruppo", e);
                    inviteCodeLiveData.setValue(null);
                });

        return inviteCodeLiveData;
    }

    public LiveData<Boolean> joinGroupByInviteCode(String inviteCode) {
        MutableLiveData<Boolean> resultLiveData = new MutableLiveData<>();
        String currentUserId = getCurrentUserId();
        if (currentUserId == null) {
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
                    Log.e("GroupRepository", "Errore ricerca gruppo con codice invito", e);
                    resultLiveData.setValue(false);
                });

        return resultLiveData;
    }

    public LiveData<List<Group>> getUserGroups() {
        MutableLiveData<List<Group>> groupsLiveData = new MutableLiveData<>();
        String currentUserId = getCurrentUserId();
        if (currentUserId == null) {
            groupsLiveData.setValue(new ArrayList<>());
            return groupsLiveData;
        }

        firestore.collection(COLLECTION_GROUPS)
                .whereArrayContains("memberUserIds", currentUserId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Group> groups = new ArrayList<>();
                    for (var document : queryDocumentSnapshots.getDocuments()) {
                        Group group = document.toObject(Group.class);
                        if (group != null) {
                            group.setGroupId(document.getId());
                            groups.add(group);
                        }
                    }
                    groupsLiveData.setValue(groups);
                })
                .addOnFailureListener(e -> {
                    Log.e("GroupRepository", "Errore caricamento gruppi utente", e);
                    groupsLiveData.setValue(null);
                });

        return groupsLiveData;
    }

    public LiveData<List<ShoppingList>> getShoppingListsForGroup(String groupId) {
        MutableLiveData<List<ShoppingList>> listsLiveData = new MutableLiveData<>();

        firestore.collection(COLLECTION_GROUPS)
                .document(groupId)
                .collection(SUBCOLLECTION_LISTS)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<ShoppingList> lists = new ArrayList<>();
                    for (var document : queryDocumentSnapshots.getDocuments()) {
                        try {
                            ShoppingList list = ShoppingList.fromDocument(document);
                            lists.add(list);
                        } catch (Exception e) {
                            Log.e("GroupRepository", "Errore parsing lista: " + document.getId(), e);
                        }
                    }
                    listsLiveData.setValue(lists);
                })
                .addOnFailureListener(e -> {
                    Log.e("GroupRepository", "Errore caricamento liste gruppo", e);
                    listsLiveData.setValue(null);
                });

        return listsLiveData;
    }

    public Task<DocumentReference> addShoppingListToGroup(String groupId, ShoppingList shoppingList) {
        CollectionReference listsRef = firestore.collection(COLLECTION_GROUPS)
                .document(groupId)
                .collection(SUBCOLLECTION_LISTS);

        Map<String, Object> data = new HashMap<>();
        data.put("name", shoppingList.getName());
        data.put("ownerUserId", shoppingList.getUserId());

        List<Map<String, Object>> itemsMap = new ArrayList<>();
        for (FirestoreItem item : shoppingList.getItems()) {
            Map<String, Object> itemMap = new HashMap<>();
            itemMap.put("firestoreId", item.firestoreId);
            itemMap.put("name", item.name);
            itemMap.put("itemKey", item.itemKey);
            itemMap.put("price", item.price);
            itemMap.put("quantity", item.quantity);
            itemsMap.add(itemMap);
        }
        data.put("items", itemsMap);

        return listsRef.add(data);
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
                .addOnFailureListener(e -> {
                    Log.e("GroupRepository", "Errore caricamento gruppo", e);
                    groupLiveData.setValue(null);
                });

        return groupLiveData;
    }

    public Task<Void> updateGroupName(String groupId, String newName) {
        if (groupId == null || newName == null || newName.isEmpty()) {
            return Tasks.forException(new IllegalArgumentException("Invalid groupId or newName"));
        }
        Map<String, Object> updates = new HashMap<>();
        updates.put("groupName", newName);
        return firebaseService.getFirestore()
                .collection("groups")
                .document(groupId)
                .update(updates);
    }

    public Task<Void> deleteGroup(String groupId) {
        WriteBatch batch = firebaseService.getFirestore().batch();

        DocumentReference groupDocRef = firebaseService.getFirestore()
                .collection("groups")
                .document(groupId);

        batch.delete(groupDocRef);

        // Se vuoi eliminare sottodocumenti, aggiungili al batch (come sopra)

        return batch.commit();
    }

}
