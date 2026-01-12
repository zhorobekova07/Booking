package booking.dto;

public record BookingResponse(
        Long bookingId,
        Long eventId,
        String userId
) {
}
