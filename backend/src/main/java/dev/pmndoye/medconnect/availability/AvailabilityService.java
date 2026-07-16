package dev.pmndoye.medconnect.availability;

import dev.pmndoye.medconnect.common.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class AvailabilityService {

    private final AvailabilitySlotRepository slotRepository;

    public AvailabilityService(AvailabilitySlotRepository slotRepository) {
        this.slotRepository = slotRepository;
    }

    @Transactional
    public AvailabilitySlot createSlot(UUID doctorId, Instant startTime, Instant endTime) {
        if (!endTime.isAfter(startTime)) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "endTime must be after startTime");
        }
        List<AvailabilitySlot> overlapping = slotRepository
                .findByDoctorIdAndStartTimeLessThanAndEndTimeGreaterThan(doctorId, endTime, startTime);
        if (!overlapping.isEmpty()) {
            throw new ApiException(HttpStatus.CONFLICT, "This slot overlaps an existing one");
        }
        return slotRepository.save(new AvailabilitySlot(doctorId, startTime, endTime));
    }

    public List<AvailabilitySlot> list(UUID doctorId, boolean onlyOpen) {
        return onlyOpen
                ? slotRepository.findByDoctorIdAndStatusOrderByStartTimeAsc(doctorId, SlotStatus.OPEN)
                : slotRepository.findByDoctorIdOrderByStartTimeAsc(doctorId);
    }

    @Transactional
    public void deleteSlot(UUID slotId, UUID doctorId) {
        AvailabilitySlot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Slot not found"));
        if (!slot.getDoctorId().equals(doctorId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Not your slot");
        }
        if (!slot.isOpen()) {
            throw new ApiException(HttpStatus.CONFLICT, "Cannot delete a booked slot");
        }
        slotRepository.delete(slot);
    }
}
