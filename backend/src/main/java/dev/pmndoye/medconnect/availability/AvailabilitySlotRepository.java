package dev.pmndoye.medconnect.availability;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface AvailabilitySlotRepository extends JpaRepository<AvailabilitySlot, UUID> {

    List<AvailabilitySlot> findByDoctorIdOrderByStartTimeAsc(UUID doctorId);

    List<AvailabilitySlot> findByDoctorIdAndStatusOrderByStartTimeAsc(UUID doctorId, SlotStatus status);

    // Two intervals [start,end) overlap iff existing.start < newEnd AND existing.end > newStart
    List<AvailabilitySlot> findByDoctorIdAndStartTimeLessThanAndEndTimeGreaterThan(
            UUID doctorId, Instant newEnd, Instant newStart);
}
