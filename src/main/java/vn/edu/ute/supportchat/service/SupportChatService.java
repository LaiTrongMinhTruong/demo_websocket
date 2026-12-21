package vn.edu.ute.supportchat.service;

import org.springframework.stereotype.Service;
import vn.edu.ute.supportchat.model.ChatMessage;
import vn.edu.ute.supportchat.model.SupportRoom;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class SupportChatService {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private final AtomicInteger roomSequence = new AtomicInteger(1000);
    private final Map<String, SupportRoom> rooms = new ConcurrentHashMap<>();
    private final Map<String, List<ChatMessage>> roomMessages = new ConcurrentHashMap<>();

    public SupportRoom createRoom(String customerName, String category) {
        String roomId = "SUP-" + roomSequence.incrementAndGet();
        String safeName = (customerName == null || customerName.isBlank()) ? "Khách hàng" : customerName.trim();
        String safeCategory = (category == null || category.isBlank()) ? "Tư vấn chung" : category.trim();

        SupportRoom room = new SupportRoom(roomId, safeName, safeCategory);
        rooms.put(roomId, room);

        List<ChatMessage> messages = new CopyOnWriteArrayList<>();
        ChatMessage welcome = new ChatMessage(
                roomId,
                "Hệ thống",
                ChatMessage.SenderRole.SYSTEM,
                ChatMessage.MessageType.JOIN,
                "Xin chào " + safeName + "! Yêu cầu [" + safeCategory + "] đã được tạo (Mã: " + roomId + "). Vui lòng đợi nhân viên hỗ trợ kết nối trong giây lát."
        );
        messages.add(welcome);
        roomMessages.put(roomId, messages);
        return room;
    }

    public List<SupportRoom> getAllRooms() {
        List<SupportRoom> list = new ArrayList<>(rooms.values());
        list.sort(Comparator.comparing(SupportRoom::getRoomId).reversed());
        return list;
    }

    public Optional<SupportRoom> getRoom(String roomId) {
        return Optional.ofNullable(rooms.get(roomId));
    }

    public List<ChatMessage> getMessages(String roomId) {
        return roomMessages.getOrDefault(roomId, Collections.emptyList());
    }

    public ChatMessage addMessage(String roomId, ChatMessage message) {
        if (message.getId() == null || message.getId().isBlank()) {
            message.setId(UUID.randomUUID().toString());
        }
        String now = LocalDateTime.now().format(TIME_FMT);
        message.setTimestamp(now);
        message.setRoomId(roomId);

        roomMessages.computeIfAbsent(roomId, k -> new CopyOnWriteArrayList<>()).add(message);

        SupportRoom room = rooms.get(roomId);
        if (room != null && message.getType() == ChatMessage.MessageType.CHAT) {
            room.setLastMessage(message.getSender() + ": " + message.getContent());
            room.setLastMessageTime(now);
            if (message.getSenderRole() == ChatMessage.SenderRole.CUSTOMER) {
                room.setUnreadCount(room.getUnreadCount() + 1);
            } else if (message.getSenderRole() == ChatMessage.SenderRole.AGENT) {
                room.setUnreadCount(0);
            }
        }
        return message;
    }

    public ChatMessage assignAgent(String roomId, String agentName) {
        SupportRoom room = rooms.get(roomId);
        if (room == null) {
            return null;
        }
        String safeAgent = (agentName == null || agentName.isBlank()) ? "Nhân viên hỗ trợ" : agentName.trim();
        boolean alreadyAssigned = safeAgent.equals(room.getAssignedAgent())
                && room.getStatus() == SupportRoom.RoomStatus.ACTIVE;

        room.setAssignedAgent(safeAgent);
        if (room.getStatus() == SupportRoom.RoomStatus.WAITING) {
            room.setStatus(SupportRoom.RoomStatus.ACTIVE);
        }
        room.setUnreadCount(0);

        if (alreadyAssigned) {
            return null;
        }

        ChatMessage joinMsg = new ChatMessage(
                roomId,
                "Hệ thống",
                ChatMessage.SenderRole.SYSTEM,
                ChatMessage.MessageType.JOIN,
                "Nhân viên " + safeAgent + " đã tham gia phòng hỗ trợ."
        );
        roomMessages.computeIfAbsent(roomId, k -> new CopyOnWriteArrayList<>()).add(joinMsg);
        return joinMsg;
    }

    public ChatMessage closeRoom(String roomId, String closedBy) {
        SupportRoom room = rooms.get(roomId);
        if (room == null || room.getStatus() == SupportRoom.RoomStatus.CLOSED) {
            return null;
        }
        room.setStatus(SupportRoom.RoomStatus.CLOSED);
        room.setUnreadCount(0);
        String actor = (closedBy == null || closedBy.isBlank()) ? "Hệ thống" : closedBy.trim();
        ChatMessage closeMsg = new ChatMessage(
                roomId,
                "Hệ thống",
                ChatMessage.SenderRole.SYSTEM,
                ChatMessage.MessageType.CLOSE,
                "Phiên hỗ trợ đã được kết thúc bởi " + actor + ". Cảm ơn quý khách đã sử dụng dịch vụ!"
        );
        roomMessages.computeIfAbsent(roomId, k -> new CopyOnWriteArrayList<>()).add(closeMsg);
        room.setLastMessage("Phiên hỗ trợ đã kết thúc");
        room.setLastMessageTime(LocalDateTime.now().format(TIME_FMT));
        return closeMsg;
    }
}
