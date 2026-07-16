package dev.pmndoye.medconnect.realtime;

import dev.pmndoye.medconnect.auth.User;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.UUID;

@Controller
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    /** Client sends to /app/appointments/{id}/chat; broadcast to /topic/appointments/{id}. */
    @MessageMapping("/appointments/{id}/chat")
    @SendTo("/topic/appointments/{id}")
    public ChatMessageResponse chat(@DestinationVariable UUID id, ChatMessagePayload payload, Principal principal) {
        User user = currentUser(principal);
        ChatMessage saved = chatService.save(id, user.getId(), payload.content());
        return ChatMessageResponse.from(saved, user.getFullName());
    }

    /** WebRTC signaling relay: /app/appointments/{id}/signal → /topic/appointments/{id}/signal. */
    @MessageMapping("/appointments/{id}/signal")
    @SendTo("/topic/appointments/{id}/signal")
    public SignalPayload signal(@DestinationVariable UUID id, SignalPayload payload) {
        return payload;
    }

    private static User currentUser(Principal principal) {
        if (principal instanceof Authentication auth && auth.getPrincipal() instanceof User user) {
            return user;
        }
        throw new IllegalStateException("No authenticated user on the WebSocket session");
    }
}
