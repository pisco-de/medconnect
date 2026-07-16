package dev.pmndoye.medconnect.realtime;

import java.time.Instant;
import java.util.UUID;

public record ChatMessageResponse(
        UUID id,
        UUID appointmentId,
        UUID senderId,
        String senderName,
        String content,
        Instant createdAt
) {
    public static ChatMessageResponse from(ChatMessage message, String senderName) {
        return new ChatMessageResponse(
                message.getId(),
                message.getAppointmentId(),
                message.getSenderId(),
                senderName,
                message.getContent(),
                message.getCreatedAt());
    }
}
