package vn.edu.ute.supportchat.controller;

import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import vn.edu.ute.supportchat.model.ChatMessage;
import vn.edu.ute.supportchat.service.SupportChatService;

import java.util.Map;

@Controller
public class ChatWebSocketController {

    private final SupportChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatWebSocketController(SupportChatService chatService, SimpMessagingTemplate messagingTemplate) {
        this.chatService = chatService;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/chat.sendMessage/{roomId}")
    public void sendMessage(@DestinationVariable String roomId, @Payload ChatMessage message) {
        if (message.getContent() == null || message.getContent().isBlank()) {
            return;
        }
        message.setType(ChatMessage.MessageType.CHAT);
        ChatMessage saved = chatService.addMessage(roomId, message);
        messagingTemplate.convertAndSend("/topic/room." + roomId, saved);
        messagingTemplate.convertAndSend("/topic/support.rooms", chatService.getAllRooms());
    }

    @MessageMapping("/chat.agentJoin/{roomId}")
    public void agentJoin(@DestinationVariable String roomId, @Payload Map<String, String> payload) {
        String agentName = payload.getOrDefault("agentName", "Nhân viên hỗ trợ");
        ChatMessage joinMsg = chatService.assignAgent(roomId, agentName);
        if (joinMsg != null) {
            messagingTemplate.convertAndSend("/topic/room." + roomId, joinMsg);
        }
        messagingTemplate.convertAndSend("/topic/support.rooms", chatService.getAllRooms());
    }

    @MessageMapping("/chat.typing/{roomId}")
    public void typing(@DestinationVariable String roomId, @Payload ChatMessage typingMessage) {
        typingMessage.setRoomId(roomId);
        typingMessage.setType(ChatMessage.MessageType.TYPING);
        messagingTemplate.convertAndSend("/topic/room." + roomId, typingMessage);
    }

    @MessageMapping("/chat.closeRoom/{roomId}")
    public void closeRoom(@DestinationVariable String roomId, @Payload Map<String, String> payload) {
        String closedBy = payload.getOrDefault("closedBy", "Hệ thống");
        ChatMessage closeMsg = chatService.closeRoom(roomId, closedBy);
        if (closeMsg != null) {
            messagingTemplate.convertAndSend("/topic/room." + roomId, closeMsg);
            messagingTemplate.convertAndSend("/topic/support.rooms", chatService.getAllRooms());
        }
    }
}
