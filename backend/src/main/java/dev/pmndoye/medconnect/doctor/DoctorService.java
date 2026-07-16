package dev.pmndoye.medconnect.doctor;

import dev.pmndoye.medconnect.auth.Role;
import dev.pmndoye.medconnect.auth.User;
import dev.pmndoye.medconnect.auth.UserRepository;
import dev.pmndoye.medconnect.common.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DoctorService {

    private final UserRepository userRepository;
    private final DoctorProfileRepository profileRepository;

    public DoctorService(UserRepository userRepository, DoctorProfileRepository profileRepository) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
    }

    public List<DoctorResponse> list(String specialty) {
        Map<UUID, DoctorProfile> profiles = profileRepository.findAll().stream()
                .collect(Collectors.toMap(DoctorProfile::getDoctorId, Function.identity()));
        return userRepository.findByRole(Role.DOCTOR).stream()
                .map(doctor -> DoctorResponse.from(doctor, profiles.get(doctor.getId())))
                .filter(d -> specialty == null || specialty.isBlank()
                        || (d.specialty() != null && d.specialty().equalsIgnoreCase(specialty)))
                .toList();
    }

    public DoctorResponse getByUserId(UUID doctorId) {
        User doctor = userRepository.findById(doctorId)
                .filter(u -> u.getRole() == Role.DOCTOR)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Doctor not found"));
        return DoctorResponse.from(doctor, profileRepository.findByDoctorId(doctorId).orElse(null));
    }

    @Transactional
    public DoctorResponse upsertMyProfile(User doctor, String specialty, String bio) {
        DoctorProfile profile = profileRepository.findByDoctorId(doctor.getId())
                .map(existing -> {
                    existing.setSpecialty(specialty);
                    existing.setBio(bio);
                    return existing;
                })
                .orElseGet(() -> new DoctorProfile(doctor.getId(), specialty, bio));
        profileRepository.save(profile);
        return DoctorResponse.from(doctor, profile);
    }
}
