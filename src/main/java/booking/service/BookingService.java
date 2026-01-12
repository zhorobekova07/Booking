package booking.service;

import booking.dto.BookingRequest;
import booking.dto.BookingResponse;
import booking.entity.Booking;
import booking.entity.Event;
import booking.exception.ConflictException;
import booking.exception.NotFoundException;
import booking.repository.BookingRepository;
import booking.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final EventRepository eventRepository;
    private final BookingRepository bookingRepository;

    @Transactional
    public BookingResponse book(BookingRequest request) {

        // 1) блокирую событие (PESSIMISTIC_WRITE) — защита от гонок по местам
        Event event = eventRepository.findByIdForUpdate(request.eventId())
                .orElseThrow(() -> new NotFoundException("Event not found"));

        // 2) запрет повторного бронирования
        if (bookingRepository.existsByEvent_IdAndUserId(event.getId(), request.userId())) {
            throw new ConflictException("User already booked this event");
        }

        // 3) проверяю наличие мест
        long booked = bookingRepository.countByEvent_Id(event.getId());
        if (booked >= event.getTotalSeats()) {
            throw new ConflictException("No seats available");
        }

        // 4) создаю бронь
        Booking booking = new Booking();
        booking.setEvent(event);
        booking.setUserId(request.userId());
        booking.setCreatedAt(Instant.now());

        try {
            Booking saved = bookingRepository.save(booking);
            return new BookingResponse(saved.getId(), event.getId(), saved.getUserId());
        } catch (DataIntegrityViolationException ex) {
            // если вдруг параллельно успели создать booking с тем же (event_id, user_id)
            throw new ConflictException("User already booked this event");
        }
    }
}
