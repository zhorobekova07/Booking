package booking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "bookings",
        // один и тот же пользователь не может забронировать одно и тоже событие дважды.
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_bookings_event_user", columnNames = {"event_id", "user_id"})
        },
        // индексы - ускорители запросов
        indexes = {
                @Index(name = "idx_bookings_event_id", columnList = "event_id"),
                @Index(name = "idx_bookings_user_id", columnList = "user_id")
        })
@Setter
@Getter
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false) // бронирование не может существовать без события
    private Event event;
    private String userId;
    private Instant createdAt;
}
