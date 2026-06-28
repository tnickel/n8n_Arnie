package de.tnickel.arnie.booking.service;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.model.Event;
import com.google.api.services.calendar.model.EventDateTime;
import com.google.api.services.calendar.model.Events;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.UserCredentials;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.time.*;
import java.util.*;

@Service
public class GoogleCalendarService {

    private static final Logger log = LoggerFactory.getLogger(GoogleCalendarService.class);

    @Value("${google.calendar.client-id:}")
    private String clientId;

    @Value("${google.calendar.client-secret:}")
    private String clientSecret;

    @Value("${google.calendar.refresh-token:}")
    private String refreshToken;

    @Value("${google.calendar.id:primary}")
    private String calendarId;

    private Calendar calendarService;
    private boolean isMockMode = false;

    // Define standard business hours: 09:00 to 17:00, hourly slots
    private static final List<LocalTime> WORK_SLOTS = Arrays.asList(
            LocalTime.of(9, 0),
            LocalTime.of(10, 0),
            LocalTime.of(11, 0),
            LocalTime.of(12, 0),
            LocalTime.of(13, 0),
            LocalTime.of(14, 0),
            LocalTime.of(15, 0),
            LocalTime.of(16, 0)
    );

    // Mock storage for local demo testing when google credentials are not set
    private final Set<String> mockBookedSlots = new HashSet<>();

    @PostConstruct
    public void init() {
        if (clientId == null || clientId.isEmpty() ||
                clientSecret == null || clientSecret.isEmpty() ||
                refreshToken == null || refreshToken.isEmpty()) {
            log.warn("Google Calendar OAuth2 credentials are not fully configured. Falling back to MOCK calendar behavior.");
            isMockMode = true;
            return;
        }

        try {
            log.info("Initializing Google Calendar client with OAuth2 credentials.");
            
            GoogleCredentials credentials = UserCredentials.newBuilder()
                    .setClientId(clientId)
                    .setClientSecret(clientSecret)
                    .setRefreshToken(refreshToken)
                    .build();

            calendarService = new Calendar.Builder(
                    GoogleNetHttpTransport.newTrustedTransport(),
                    GsonFactory.getDefaultInstance(),
                    new HttpCredentialsAdapter(credentials))
                    .setApplicationName("Arnie Booking Service")
                    .build();
            log.info("Google Calendar client successfully initialized (Live Mode).");
        } catch (IOException | GeneralSecurityException e) {
            log.error("Could not initialize Google Calendar: {}. Falling back to MOCK behavior.", e.getMessage());
            isMockMode = true;
        }
    }

    /**
     * Returns a list of free time slots for the given date.
     */
    public List<LocalTime> getFreeSlots(LocalDate date) {
        if (isMockMode) {
            log.info("Mock mode: calculating free slots for {}", date);
            List<LocalTime> freeSlots = new ArrayList<>();
            for (LocalTime slot : WORK_SLOTS) {
                String key = date.toString() + "T" + slot.toString();
                if (!mockBookedSlots.contains(key)) {
                    freeSlots.add(slot);
                }
            }
            return freeSlots;
        }

        try {
            // Calculate start and end of the day in UTC/Local zone offset
            ZoneId zoneId = ZoneId.systemDefault();
            ZonedDateTime startOfDay = date.atStartOfDay(zoneId);
            ZonedDateTime endOfDay = date.atTime(LocalTime.MAX).atZone(zoneId);

            log.info("Fetching events from Google Calendar for range: {} to {}", startOfDay, endOfDay);

            Events events = calendarService.events().list(calendarId)
                    .setTimeMin(new com.google.api.client.util.DateTime(startOfDay.toInstant().toEpochMilli()))
                    .setTimeMax(new com.google.api.client.util.DateTime(endOfDay.toInstant().toEpochMilli()))
                    .setSingleEvents(true)
                    .setOrderBy("startTime")
                    .execute();

            List<Event> items = events.getItems();
            List<LocalTime> freeSlots = new ArrayList<>();

            for (LocalTime slot : WORK_SLOTS) {
                LocalDateTime slotStart = LocalDateTime.of(date, slot);
                LocalDateTime slotEnd = slotStart.plusHours(1);

                boolean overlaps = false;
                for (Event event : items) {
                    LocalDateTime eventStart = convertToLocalDateTime(event.getStart(), zoneId);
                    LocalDateTime eventEnd = convertToLocalDateTime(event.getEnd(), zoneId);

                    if (eventStart != null && eventEnd != null) {
                        // Check if slot overlaps with event
                        if (slotStart.isBefore(eventEnd) && eventStart.isBefore(slotEnd)) {
                            overlaps = true;
                            break;
                        }
                    }
                }
                if (!overlaps) {
                    freeSlots.add(slot);
                }
            }
            return freeSlots;
        } catch (IOException e) {
            log.error("Failed to fetch events from Google Calendar API: {}", e.getMessage(), e);
            // Fall back to empty list or mock list on API failure
            return Collections.emptyList();
        }
    }

    /**
     * Books a slot in Google Calendar. Returns the event ID or a mock ID.
     */
    public String bookEvent(String customerName, LocalDate date, LocalTime time) {
        String description = "Termin gebucht via Telegram Bot";
        String summary = "Termin: " + customerName;

        if (isMockMode) {
            String key = date.toString() + "T" + time.toString();
            mockBookedSlots.add(key);
            String mockEventId = "mock-event-" + UUID.randomUUID().toString();
            log.info("Mock mode: booking event '{}' for {}T{} with mock ID {}", summary, date, time, mockEventId);
            return mockEventId;
        }

        try {
            ZoneId zoneId = ZoneId.systemDefault();
            ZonedDateTime startZoned = LocalDateTime.of(date, time).atZone(zoneId);
            ZonedDateTime endZoned = startZoned.plusHours(1);

            Event event = new Event()
                    .setSummary(summary)
                    .setDescription(description);

            event.setStart(new EventDateTime()
                    .setDateTime(new com.google.api.client.util.DateTime(Date.from(startZoned.toInstant())))
                    .setTimeZone(zoneId.getId()));

            event.setEnd(new EventDateTime()
                    .setDateTime(new com.google.api.client.util.DateTime(Date.from(endZoned.toInstant())))
                    .setTimeZone(zoneId.getId()));

            log.info("Inserting calendar event for {}", startZoned);
            Event createdEvent = calendarService.events().insert(calendarId, event).execute();
            log.info("Calendar event created. ID: {}", createdEvent.getId());
            return createdEvent.getId();
        } catch (IOException e) {
            log.error("Failed to create Google Calendar event: {}", e.getMessage(), e);
            throw new RuntimeException("Google Calendar integration failed: " + e.getMessage(), e);
        }
    }

    /**
     * Cancels/deletes an event from Google Calendar.
     */
    public void deleteEvent(String googleEventId, LocalDate date, LocalTime time) {
        if (isMockMode) {
            String key = date.toString() + "T" + time.toString();
            mockBookedSlots.remove(key);
            log.info("Mock mode: deleting event with ID {} for {}T{}", googleEventId, date, time);
            return;
        }

        try {
            log.info("Deleting calendar event with ID: {}", googleEventId);
            calendarService.events().delete(calendarId, googleEventId).execute();
            log.info("Calendar event successfully deleted.");
        } catch (IOException e) {
            log.error("Failed to delete Google Calendar event: {}", e.getMessage(), e);
        }
    }

    private LocalDateTime convertToLocalDateTime(EventDateTime edt, ZoneId zoneId) {
        if (edt == null) return null;
        if (edt.getDateTime() != null) {
            return LocalDateTime.ofInstant(Instant.ofEpochMilli(edt.getDateTime().getValue()), zoneId);
        } else if (edt.getDate() != null) {
            // Whole day event
            return LocalDate.parse(edt.getDate().toString()).atStartOfDay();
        }
        return null;
    }

    public boolean testConnection() {
        if (isMockMode || calendarService == null) return false;
        try {
            calendarService.calendars().get(calendarId).execute();
            return true;
        } catch (Exception e) {
            log.warn("Google Calendar connection test failed: {}", e.getMessage());
            return false;
        }
    }

    public boolean isMockMode() {
        return isMockMode;
    }
}
