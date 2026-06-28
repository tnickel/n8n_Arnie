package de.tnickel.arnie.booking.repository;

import de.tnickel.arnie.booking.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByTelegramChatId(String telegramChatId);
    List<Appointment> findByDate(LocalDate date);
    List<Appointment> findByDateBetween(LocalDate start, LocalDate end);
    List<Appointment> findByStatus(String status);
}
