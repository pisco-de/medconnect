package dev.pmndoye.medconnect.appointment;

import dev.pmndoye.medconnect.availability.AvailabilitySlot;
import dev.pmndoye.medconnect.availability.AvailabilitySlotRepository;
import dev.pmndoye.medconnect.common.ApiException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;
    @Mock
    private AvailabilitySlotRepository slotRepository;
    @InjectMocks
    private AppointmentService service;

    private final UUID patientId = UUID.randomUUID();
    private final UUID doctorId = UUID.randomUUID();

    private AvailabilitySlot openSlot() {
        Instant start = Instant.now().plus(1, ChronoUnit.DAYS);
        return new AvailabilitySlot(doctorId, start, start.plus(30, ChronoUnit.MINUTES));
    }

    @Test
    void bookingAnOpenSlotMarksItBookedAndCreatesAppointment() {
        AvailabilitySlot slot = openSlot();
        UUID slotId = UUID.randomUUID();
        when(slotRepository.findById(slotId)).thenReturn(Optional.of(slot));
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(inv -> inv.getArgument(0));

        Appointment appointment = service.book(patientId, slotId, "checkup");

        assertThat(slot.getStatus().name()).isEqualTo("BOOKED");
        assertThat(appointment.getPatientId()).isEqualTo(patientId);
        assertThat(appointment.getDoctorId()).isEqualTo(doctorId);
        verify(slotRepository).save(slot);
    }

    @Test
    void bookingAnAlreadyBookedSlotIsRejected() {
        AvailabilitySlot slot = openSlot();
        slot.markBooked();
        UUID slotId = UUID.randomUUID();
        when(slotRepository.findById(slotId)).thenReturn(Optional.of(slot));

        assertThatThrownBy(() -> service.book(patientId, slotId, "checkup"))
                .isInstanceOf(ApiException.class);
        verify(appointmentRepository, never()).save(any());
    }
}
