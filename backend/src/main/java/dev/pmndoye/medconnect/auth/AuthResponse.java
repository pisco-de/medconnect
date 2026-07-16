package dev.pmndoye.medconnect.auth;

public record AuthResponse(
        String token,
        String email,
        String fullName,
        String role
) {
}
