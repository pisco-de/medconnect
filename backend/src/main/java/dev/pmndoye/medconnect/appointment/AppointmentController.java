package dev.pmndoye.medconnect.appointment;

import dev.pmndoye.medconnect.auth.User;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/appointments")
@Tag(name = "Appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<AppointmentResponse> book(@AuthenticationPrincipal User patient,
                                                    @Valid @RequestBody BookAppointmentRequest request) {
        Appointment appointment = appointmentService.book(patient.getId(), request.slotId(), request.reason());
        return ResponseEntity.status(HttpStatus.CREATED).body(AppointmentResponse.from(appointment));
    }

    @GetMapping
    public List<AppointmentResponse> listMine(@AuthenticationPrincipal User user) {
        return appointmentService.listMine(user).stream().map(AppointmentResponse::from).toList();
    }

    @PostMapping("/{id}/cancel")
    public AppointmentResponse cancel(@AuthenticationPrincipal User user, @PathVariable UUID id) {
        return AppointmentResponse.from(appointmentService.cancel(user, id));
    }
}
