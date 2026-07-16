package dev.pmndoye.medconnect.availability;

import dev.pmndoye.medconnect.auth.User;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/availability")
@Tag(name = "Availability")
public class AvailabilityController {

    private final AvailabilityService availabilityService;

    public AvailabilityController(AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    @PostMapping
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<SlotResponse> create(@AuthenticationPrincipal User doctor,
                                               @Valid @RequestBody CreateSlotRequest request) {
        AvailabilitySlot slot = availabilityService.createSlot(doctor.getId(), request.startTime(), request.endTime());
        return ResponseEntity.status(HttpStatus.CREATED).body(SlotResponse.from(slot));
    }

    @GetMapping
    public List<SlotResponse> list(@RequestParam UUID doctorId,
                                   @RequestParam(defaultValue = "true") boolean onlyOpen) {
        return availabilityService.list(doctorId, onlyOpen).stream().map(SlotResponse::from).toList();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('DOCTOR')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal User doctor, @PathVariable UUID id) {
        availabilityService.deleteSlot(id, doctor.getId());
    }
}
