package dev.pmndoye.medconnect.doctor;

import jakarta.validation.constraints.NotBlank;

public record UpdateProfileRequest(
        @NotBlank String specialty,
        String bio
) {
}
