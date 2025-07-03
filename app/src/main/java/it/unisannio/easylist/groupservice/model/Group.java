package it.unisannio.easylist.groupservice.model;

import java.util.List;

public class Group {
    // Modello per rappresentare un gruppo
    private String groupId;
    private String adminUserId;
    private String groupName;
    private List<String> memberUserIds;
    private String inviteCode;

    public Group() { } // Necessario per Firebase

    // Costruttore per inizializzare un gruppo
    public Group(String groupId, String adminUserId, String groupName, List<String> memberUserIds, String inviteCode) {
        this.groupId = groupId;
        this.adminUserId = adminUserId;
        this.groupName = groupName;
        this.memberUserIds = memberUserIds;
        this.inviteCode = inviteCode;
    }

    // Getters e setters

    public String getGroupId() {
        return groupId;
    }
    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getGroupName() {
        return groupName;
    }

    public String getInviteCode() {
        return inviteCode;
    }
}
