package de.tnickel.arnie.booking.service;

import de.tnickel.arnie.booking.model.Appointment;
import de.tnickel.arnie.booking.model.BookingSession;
import de.tnickel.arnie.booking.model.BookingStep;
import de.tnickel.arnie.booking.repository.AppointmentRepository;
import de.tnickel.arnie.booking.repository.BookingSessionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;

@Service
@ConditionalOnExpression("'${telegram.bot.token}' != 'YOUR_BOT_TOKEN_HERE' && '${telegram.bot.token}' != ''")
public class TelegramBotService extends TelegramLongPollingBot {

    private static final Logger log = LoggerFactory.getLogger(TelegramBotService.class);

    private final String botToken;
    private final String botUsername;
    private final AppointmentRepository appointmentRepository;
    private final BookingSessionRepository bookingSessionRepository;
    private final GoogleCalendarService googleCalendarService;

    private static final DateTimeFormatter GERMAN_DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public TelegramBotService(
            @Value("${telegram.bot.token}") String botToken,
            @Value("${telegram.bot.username}") String botUsername,
            AppointmentRepository appointmentRepository,
            BookingSessionRepository bookingSessionRepository,
            GoogleCalendarService googleCalendarService) {
        super(botToken);
        this.botToken = botToken;
        this.botUsername = botUsername;
        this.appointmentRepository = appointmentRepository;
        this.bookingSessionRepository = bookingSessionRepository;
        this.googleCalendarService = googleCalendarService;
        log.info("TelegramBotService initialized. Username: {}", botUsername);
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    public String getBotToken() {
        return botToken;
    }

    @Override
    public void onUpdateReceived(Update update) {
        log.info("=== Incoming Telegram Update! Update ID: {} ===", update.getUpdateId());
        if (update.hasMessage()) {
            log.info("Received message details: Chat ID={}, From={}, Text={}", 
                    update.getMessage().getChatId(), 
                    update.getMessage().getFrom().getUserName(), 
                    update.getMessage().getText());
        }
        if (update.hasMessage() && update.getMessage().hasText()) {
            handleTextMessage(update);
        } else if (update.hasCallbackQuery()) {
            handleCallbackQuery(update);
        } else {
            log.info("Received update that has no text message or callback query: {}", update);
        }
    }

    private void handleTextMessage(Update update) {
        String messageText = update.getMessage().getText().trim();
        String chatId = update.getMessage().getChatId().toString();
        log.info("Received text message from chatId {}: {}", chatId, messageText);

        // Fetch or create booking session
        BookingSession session = bookingSessionRepository.findById(chatId)
                .orElseGet(() -> bookingSessionRepository.save(new BookingSession(chatId)));

        // Handle commands first
        if (messageText.equalsIgnoreCase("/start") || messageText.equalsIgnoreCase("/help")) {
            session.reset();
            bookingSessionRepository.save(session);
            sendText(chatId, "Willkommen beim **Arnie Terminbuchungs-Bot**! 👋🤖\n\n" +
                    "Hier sind die verfügbaren Befehle:\n" +
                    "📅 `/book` - Einen neuen Termin buchen\n" +
                    "📋 `/list` - Deine gebuchten Termine anzeigen\n" +
                    "❌ `/cancel` - Aktuelle Buchung abbrechen");
            return;
        }

        if (messageText.equalsIgnoreCase("/cancel")) {
            session.reset();
            bookingSessionRepository.save(session);
            sendText(chatId, "Buchungsvorgang abgebrochen. Gib `/book` ein, um von vorn zu beginnen.");
            return;
        }

        if (messageText.equalsIgnoreCase("/list")) {
            session.reset();
            bookingSessionRepository.save(session);
            listAppointments(chatId);
            return;
        }

        if (messageText.equalsIgnoreCase("/book")) {
            session.reset();
            session.setStep(BookingStep.AWAITING_NAME);
            bookingSessionRepository.save(session);
            sendText(chatId, "Gerne! Wie ist dein Name für den Termin?");
            return;
        }

        // Process step-by-step chat flow
        switch (session.getStep()) {
            case AWAITING_NAME:
                session.setTempName(messageText);
                session.setStep(BookingStep.AWAITING_DATE);
                bookingSessionRepository.save(session);
                askForDate(chatId);
                break;

            case AWAITING_DATE:
                sendText(chatId, "Bitte wähle ein Datum über die Schaltflächen unten aus.");
                askForDate(chatId);
                break;

            case AWAITING_TIME:
                sendText(chatId, "Bitte wähle eine Uhrzeit über die Schaltflächen unten aus.");
                break;

            default:
                sendText(chatId, "Unbekannter Befehl. Gib `/book` ein, um einen Termin zu buchen.");
                break;
        }
    }

    private void handleCallbackQuery(Update update) {
        String callbackData = update.getCallbackQuery().getData();
        String chatId = update.getCallbackQuery().getMessage().getChatId().toString();
        Integer messageId = update.getCallbackQuery().getMessage().getMessageId();
        log.info("Received callback from chatId {}: {}", chatId, callbackData);

        BookingSession session = bookingSessionRepository.findById(chatId).orElse(null);
        if (session == null || session.getStep() == BookingStep.NONE) {
            sendText(chatId, "Deine Session ist abgelaufen. Bitte starte mit `/book` neu.");
            return;
        }

        if (callbackData.startsWith("date:")) {
            String dateString = callbackData.substring(5);
            LocalDate selectedDate = LocalDate.parse(dateString);
            session.setTempDate(selectedDate);
            session.setStep(BookingStep.AWAITING_TIME);
            bookingSessionRepository.save(session);

            editMessageText(chatId, messageId, "Gewähltes Datum: **" + selectedDate.format(GERMAN_DATE_FORMAT) + "**");
            askForTime(chatId, selectedDate);

        } else if (callbackData.startsWith("time:")) {
            String timeString = callbackData.substring(5);
            LocalTime selectedTime = LocalTime.parse(timeString);
            session.setTempTime(selectedTime);
            session.setStep(BookingStep.AWAITING_CONFIRMATION);
            bookingSessionRepository.save(session);

            editMessageText(chatId, messageId, "Gewählte Uhrzeit: **" + selectedTime.toString() + " Uhr**");
            askForConfirmation(chatId, session);

        } else if (callbackData.equals("confirm_yes")) {
            // Book the event
            try {
                editMessageText(chatId, messageId, "🔄 Termin wird in Google Calendar eingetragen...");
                
                String googleEventId = googleCalendarService.bookEvent(
                        session.getTempName(),
                        session.getTempDate(),
                        session.getTempTime()
                );

                Appointment appointment = new Appointment(
                        chatId,
                        session.getTempName(),
                        session.getTempDate(),
                        session.getTempTime()
                );
                appointment.setGoogleEventId(googleEventId);
                appointment.setStatus("CONFIRMED");
                appointmentRepository.save(appointment);

                sendText(chatId, "✅ **Termin erfolgreich gebucht!**\n\n" +
                        "👤 Name: " + session.getTempName() + "\n" +
                        "📅 Datum: " + session.getTempDate().format(GERMAN_DATE_FORMAT) + "\n" +
                        "🕒 Uhrzeit: " + session.getTempTime() + " Uhr\n\n" +
                        "Wir freuen uns auf dich!");

            } catch (Exception e) {
                log.error("Error booking appointment via bot: ", e);
                sendText(chatId, "❌ Bei der Buchung ist ein Fehler aufgetreten. Bitte versuche es später noch einmal.");
            } finally {
                session.reset();
                bookingSessionRepository.save(session);
            }

        } else if (callbackData.equals("confirm_no")) {
            session.reset();
            bookingSessionRepository.save(session);
            editMessageText(chatId, messageId, "❌ Buchung abgebrochen. Gib `/book` ein, um neu zu starten.");
        }
    }

    private void askForDate(String chatId) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText("Für welchen Tag möchtest du einen Termin buchen?");

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        // Generate next 5 business days (excluding weekends)
        LocalDate date = LocalDate.now();
        int added = 0;
        while (added < 5) {
            // Skip Sunday
            if (date.getDayOfWeek() == DayOfWeek.SUNDAY) {
                date = date.plusDays(1);
                continue;
            }

            String dayOfWeekGerman = date.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.GERMAN);
            String label = dayOfWeekGerman + " (" + date.format(DateTimeFormatter.ofPattern("dd.MM.")) + ")";
            
            InlineKeyboardButton button = new InlineKeyboardButton();
            button.setText(label);
            button.setCallbackData("date:" + date.toString());

            List<InlineKeyboardButton> row = new ArrayList<>();
            row.add(button);
            rows.add(row);

            date = date.plusDays(1);
            added++;
        }

        markup.setKeyboard(rows);
        message.setReplyMarkup(markup);

        try {
            execute(message);
        } catch (TelegramApiException e) {
            log.error("Failed to send date selection keyboard: ", e);
        }
    }

    private void askForTime(String chatId, LocalDate date) {
        List<LocalTime> freeSlots = googleCalendarService.getFreeSlots(date);

        SendMessage message = new SendMessage();
        message.setChatId(chatId);

        if (freeSlots.isEmpty()) {
            message.setText("An diesem Tag sind leider keine Termine mehr frei. Bitte wähle ein anderes Datum über `/book`.");
            try {
                execute(message);
            } catch (TelegramApiException e) {
                log.error("Failed to send empty slots message: ", e);
            }
            return;
        }

        message.setText("Welche Uhrzeit passt dir?");

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        List<InlineKeyboardButton> currentRow = new ArrayList<>();

        for (int i = 0; i < freeSlots.size(); i++) {
            LocalTime slot = freeSlots.get(i);
            InlineKeyboardButton button = new InlineKeyboardButton();
            button.setText(slot.toString() + " Uhr");
            button.setCallbackData("time:" + slot.toString());

            currentRow.add(button);

            // 3 buttons per row
            if (currentRow.size() == 3 || i == freeSlots.size() - 1) {
                rows.add(currentRow);
                currentRow = new ArrayList<>();
            }
        }

        markup.setKeyboard(rows);
        message.setReplyMarkup(markup);

        try {
            execute(message);
        } catch (TelegramApiException e) {
            log.error("Failed to send time selection keyboard: ", e);
        }
    }

    private void askForConfirmation(String chatId, BookingSession session) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText("Bitte bestätige deine Termindaten:\n\n" +
                "👤 Name: " + session.getTempName() + "\n" +
                "📅 Datum: " + session.getTempDate().format(GERMAN_DATE_FORMAT) + "\n" +
                "🕒 Uhrzeit: " + session.getTempTime() + " Uhr\n\n" +
                "Stimmen diese Angaben?");

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        List<InlineKeyboardButton> row = new ArrayList<>();

        InlineKeyboardButton yesBtn = new InlineKeyboardButton();
        yesBtn.setText("Ja, buchen ✅");
        yesBtn.setCallbackData("confirm_yes");

        InlineKeyboardButton noBtn = new InlineKeyboardButton();
        noBtn.setText("Nein, abbrechen ❌");
        noBtn.setCallbackData("confirm_no");

        row.add(yesBtn);
        row.add(noBtn);
        rows.add(row);

        markup.setKeyboard(rows);
        message.setReplyMarkup(markup);

        try {
            execute(message);
        } catch (TelegramApiException e) {
            log.error("Failed to send confirmation keyboard: ", e);
        }
    }

    private void listAppointments(String chatId) {
        List<Appointment> list = appointmentRepository.findByTelegramChatId(chatId);
        if (list.isEmpty()) {
            sendText(chatId, "Du hast aktuell keine gebuchten Termine.");
            return;
        }

        StringBuilder sb = new StringBuilder("Deine anstehenden Termine:\n\n");
        for (Appointment app : list) {
            if ("CONFIRMED".equals(app.getStatus())) {
                sb.append("📅 ").append(app.getDate().format(GERMAN_DATE_FORMAT))
                        .append(" um ").append(app.getTime()).append(" Uhr (Name: ")
                        .append(app.getCustomerName()).append(")\n");
            }
        }
        sendText(chatId, sb.toString());
    }

    private void sendText(String chatId, String text) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(text);
        message.setParseMode("Markdown");
        try {
            execute(message);
        } catch (TelegramApiException e) {
            log.error("Failed to send message to chatId {}: {}", chatId, text, e);
        }
    }

    private void editMessageText(String chatId, Integer messageId, String newText) {
        EditMessageText edit = new EditMessageText();
        edit.setChatId(chatId);
        edit.setMessageId(messageId);
        edit.setText(newText);
        edit.setParseMode("Markdown");
        try {
            execute(edit);
        } catch (TelegramApiException e) {
            log.error("Failed to edit message in chatId {}: {}", chatId, e.getMessage());
        }
    }

    public boolean testConnection() {
        try {
            var me = getMe();
            return me != null && me.getUserName() != null;
        } catch (Exception e) {
            log.warn("Telegram Bot connection test failed: {}", e.getMessage());
            return false;
        }
    }
}
