package de.tnickel.arnie.booking.repository;

import de.tnickel.arnie.booking.model.BookingSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingSessionRepository extends JpaRepository<BookingSession, String> {
}
