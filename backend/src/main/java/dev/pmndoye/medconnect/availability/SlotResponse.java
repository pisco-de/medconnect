package dev.pmndoye.medconnect.availability;

import java.time.Instant;
import java.util.UUID;

public record SlotResponse(
        UUID id,
        UUID doctorId,
        Instant startTime,
        Instant endTime,
        String status
) {
    public static SlotResponse from(AvailabilitySlot slot) {
        return new SlotResponse(
                slot.getId(),
                slot.getDoctorId(),
                slot.getStartTime(),
                slot.getEndTime(),
                slot.getStatus().name());
    }
}
