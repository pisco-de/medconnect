package dev.pmndoye.medconnect.appointment;

import dev.pmndoye.medconnect.auth.Role;
import dev.pmndoye.medconnect.auth.User;
import dev.pmndoye.medconnect.availability.AvailabilitySlot;
import dev.pmndoye.medconnect.availability.AvailabilitySlotRepository;
import dev.pmndoye.medconnect.common.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final AvailabilitySlotRepository slotRepository;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              AvailabilitySlotRepository slotRepository) {
        this.appointmentRepository = appointmentRepository;
        this.slotRepository = slotRepository;
    }

    @Transactional
    public Appointment book(UUID patientId, UUID slotId, String reason) {
        AvailabilitySlot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Slot not found"));
        if (!slot.isOpen()) {
            throw new ApiException(HttpStatus.CONFLICT, "This slot is no longer available");
        }
        slot.markBooked();
        slotRepository.save(slot); // optimistic lock guards against concurrent booking

        Appointment appointment = new Appointment(
                slot.getId(), slot.getDoctorId(), patientId, reason,
                slot.getStartTime(), slot.getEndTime());
        return appointmentRepository.save(appointment);
    }

    @Transactional
    public Appointment cancel(User user, UUID appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Appointment not found"));

        boolean isParty = appointment.getPatientId().equals(user.getId())
                || appointment.getDoctorId().equals(user.getId());
        if (!isParty) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Not your appointment");
        }
        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new ApiException(HttpStatus.CONFLICT, "Only booked appointments can be cancelled");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        slotRepository.findById(appointment.getSlotId()).ifPresent(AvailabilitySlot::markOpen);
        return appointment;
    }

    public List<Appointment> listMine(User user) {
        return switch (user.getRole()) {
            case DOCTOR -> appointmentRepository.findByDoctorIdOrderByStartTimeDesc(user.getId());
            case PATIENT -> appointmentRepository.findByPatientIdOrderByStartTimeDesc(user.getId());
            case ADMIN -> appointmentRepository.findAll();
        };
    }
}
