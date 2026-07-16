package dev.pmndoye.medconnect.doctor;

import dev.pmndoye.medconnect.auth.User;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/doctors")
@Tag(name = "Doctors")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @GetMapping
    public List<DoctorResponse> list(@RequestParam(required = false) String specialty) {
        return doctorService.list(specialty);
    }

    @GetMapping("/{id}")
    public DoctorResponse get(@PathVariable UUID id) {
        return doctorService.getByUserId(id);
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('DOCTOR')")
    public DoctorResponse updateMyProfile(@AuthenticationPrincipal User doctor,
                                          @Valid @RequestBody UpdateProfileRequest request) {
        return doctorService.upsertMyProfile(doctor, request.specialty(), request.bio());
    }
}
