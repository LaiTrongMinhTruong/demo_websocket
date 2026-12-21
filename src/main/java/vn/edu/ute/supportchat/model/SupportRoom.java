package vn.edu.ute.supportchat.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SupportRoom {

    public enum RoomStatus {
        WAITING,
        ACTIVE,
        CLOSED
    }

    private String roomId;
    private String customerName;
    private String category;
    private String assignedAgent;
    private RoomStatus status;
    private String createdAt;
    private String lastMessage;
    private String lastMessageTime;
    private int unreadCount;

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    public SupportRoom() {
    }

    public SupportRoom(String roomId, String customerName, String category) {
        this.roomId = roomId;
        this.customerName = customerName;
        this.category = category;
        this.status = RoomStatus.WAITING;
        String now = LocalDateTime.now().format(TIME_FMT);
        this.createdAt = now;
        this.lastMessageTime = now;
        this.lastMessage = "Khách hàng vừa mở phiên hỗ trợ";
        this.unreadCount = 1;
    }

    public String getRoomId() {
        return roomId;
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getAssignedAgent() {
        return assignedAgent;
    }

    public void setAssignedAgent(String assignedAgent) {
        this.assignedAgent = assignedAgent;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public void setStatus(RoomStatus status) {
        this.status = status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }

    public String getLastMessageTime() {
        return lastMessageTime;
    }

    public void setLastMessageTime(String lastMessageTime) {
        this.lastMessageTime = lastMessageTime;
    }

    public int getUnreadCount() {
        return unreadCount;
    }

    public void setUnreadCount(int unreadCount) {
        this.unreadCount = unreadCount;
    }
}
