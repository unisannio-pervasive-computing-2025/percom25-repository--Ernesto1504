package it.unisannio.easylist.groupservice.model;

import java.util.List;

public class Group {
    private String groupId;
    private String adminUserId;
    private String groupName;
    private List<String> memberUserIds;
    private String inviteCode;

    public Group() { } // Necessario per Firebase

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

    public String getAdminUserId() {
        return adminUserId;
    }
    public void setAdminUserId(String adminUserId) {
        this.adminUserId = adminUserId;
    }

    public String getGroupName() {
        return groupName;
    }
    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public List<String> getMemberUserIds() {
        return memberUserIds;
    }
    public void setMemberUserIds(List<String> memberUserIds) {
        this.memberUserIds = memberUserIds;
    }

    public String getInviteCode() {
        return inviteCode;
    }
    public void setInviteCode(String inviteCode) {
        this.inviteCode = inviteCode;
    }
}
