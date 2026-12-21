package vn.edu.ute.supportchat.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;
import vn.edu.ute.supportchat.model.ChatMessage;
import vn.edu.ute.supportchat.model.SupportRoom;
import vn.edu.ute.supportchat.service.SupportChatService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rooms")
public class SupportRoomRestController {

    private final SupportChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    public SupportRoomRestController(SupportChatService chatService, SimpMessagingTemplate messagingTemplate) {
        this.chatService = chatService;
        this.messagingTemplate = messagingTemplate;
    }

    @GetMapping
    public List<SupportRoom> getAllRooms() {
        return chatService.getAllRooms();
    }

    @PostMapping
    public SupportRoom createRoom(@RequestBody Map<String, String> body) {
        String customerName = body.get("customerName");
        String category = body.get("category");
        SupportRoom room = chatService.createRoom(customerName, category);
        messagingTemplate.convertAndSend("/topic/support.rooms", chatService.getAllRooms());
        return room;
    }

    @GetMapping("/{roomId}/messages")
    public ResponseEntity<List<ChatMessage>> getRoomMessages(@PathVariable String roomId) {
        if (chatService.getRoom(roomId).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(chatService.getMessages(roomId));
    }
}
