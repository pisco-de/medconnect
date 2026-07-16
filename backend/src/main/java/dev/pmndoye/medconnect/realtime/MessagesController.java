package dev.pmndoye.medconnect.realtime;

import dev.pmndoye.medconnect.auth.User;
import dev.pmndoye.medconnect.common.ApiException;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/appointments/{id}/messages")
@Tag(name = "Chat history")
public class MessagesController {

    private final ChatService chatService;

    public MessagesController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping
    public List<ChatMessageResponse> history(@AuthenticationPrincipal User user, @PathVariable UUID id) {
        if (!chatService.isParty(id, user.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Not your appointment");
        }
        return chatService.history(id).stream()
                .map(message -> ChatMessageResponse.from(message, null))
                .toList();
    }
}
