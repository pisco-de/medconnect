package dev.pmndoye.medconnect.realtime;

/**
 * WebRTC signaling envelope relayed between the two parties of an appointment.
 * {@code type} is offer / answer / ice-candidate; {@code data} is the opaque SDP or ICE payload.
 */
public record SignalPayload(
        String type,
        String senderId,
        Object data
) {
}
