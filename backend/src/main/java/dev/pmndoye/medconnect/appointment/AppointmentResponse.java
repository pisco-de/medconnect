package dev.pmndoye.medconnect.appointment;

import java.time.Instant;
import java.util.UUID;

public record AppointmentResponse(
        UUID id,
        UUID slotId,
        UUID doctorId,
        UUID patientId,
        String status,
        String reason,
        Instant startTime,
        Instant endTime,
        Instant createdAt
) {
    public static AppointmentResponse from(Appointment a) {
        return new AppointmentResponse(
                a.getId(), a.getSlotId(), a.getDoctorId(), a.getPatientId(),
                a.getStatus().name(), a.getReason(), a.getStartTime(), a.getEndTime(), a.getCreatedAt());
    }
}
