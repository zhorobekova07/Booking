package booking.repository;

import booking.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingRepository  extends JpaRepository<Booking,Long> {


    boolean existsByEvent_IdAndUserId(Long eventId, String userId);

    long countByEvent_Id(Long eventId);
}
