package dev.pmndoye.medconnect.realtime;

import dev.pmndoye.medconnect.appointment.AppointmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ChatService {

    private final ChatMessageRepository messageRepository;
    private final AppointmentRepository appointmentRepository;

    public ChatService(ChatMessageRepository messageRepository, AppointmentRepository appointmentRepository) {
        this.messageRepository = messageRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Transactional
    public ChatMessage save(UUID appointmentId, UUID senderId, String content) {
        return messageRepository.save(new ChatMessage(appointmentId, senderId, content));
    }

    public List<ChatMessage> history(UUID appointmentId) {
        return messageRepository.findByAppointmentIdOrderByCreatedAtAsc(appointmentId);
    }

    /** True if the user is the doctor or the patient of the appointment. */
    public boolean isParty(UUID appointmentId, UUID userId) {
        return appointmentRepository.findById(appointmentId)
                .map(a -> a.getDoctorId().equals(userId) || a.getPatientId().equals(userId))
                .orElse(false);
    }
}
