package dev.pmndoye.medconnect.realtime;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, UUID> {

    List<ChatMessage> findByAppointmentIdOrderByCreatedAtAsc(UUID appointmentId);
}
