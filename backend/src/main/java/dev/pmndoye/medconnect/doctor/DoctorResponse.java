package dev.pmndoye.medconnect.doctor;

import dev.pmndoye.medconnect.auth.User;

import java.util.UUID;

public record DoctorResponse(
        UUID id,
        String fullName,
        String specialty,
        String bio
) {
    public static DoctorResponse from(User doctor, DoctorProfile profile) {
        return new DoctorResponse(
                doctor.getId(),
                doctor.getFullName(),
                profile == null ? null : profile.getSpecialty(),
                profile == null ? null : profile.getBio());
    }
}
