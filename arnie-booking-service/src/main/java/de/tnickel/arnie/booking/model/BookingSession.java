package de.tnickel.arnie.booking.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

@Entity
@Table(name = "booking_sessions")
public class BookingSession {

    @Id
    @Column(name = "telegram_chat_id", nullable = false)
    private String telegramChatId;

    @Enumerated(EnumType.STRING)
    @Column(name = "current_step", nullable = false)
    private BookingStep step = BookingStep.NONE;

    @Column(name = "temp_name")
    private String tempName;

    @Column(name = "temp_date")
    private LocalDate tempDate;

    @Column(name = "temp_time")
    private LocalTime tempTime;

    @Column(name = "last_interaction", nullable = false)
    private LocalDateTime lastInteraction = LocalDateTime.now();

    public BookingSession() {
    }

    public BookingSession(String telegramChatId) {
        this.telegramChatId = telegramChatId;
    }

    // Getters and Setters
    public String getTelegramChatId() {
        return telegramChatId;
    }

    public void setTelegramChatId(String telegramChatId) {
        this.telegramChatId = telegramChatId;
    }

    public BookingStep getStep() {
        return step;
    }

    public void setStep(BookingStep step) {
        this.step = step;
        this.lastInteraction = LocalDateTime.now();
    }

    public String getTempName() {
        return tempName;
    }

    public void setTempName(String tempName) {
        this.tempName = tempName;
        this.lastInteraction = LocalDateTime.now();
    }

    public LocalDate getTempDate() {
        return tempDate;
    }

    public void setTempDate(LocalDate tempDate) {
        this.tempDate = tempDate;
        this.lastInteraction = LocalDateTime.now();
    }

    public LocalTime getTempTime() {
        return tempTime;
    }

    public void setTempTime(LocalTime tempTime) {
        this.tempTime = tempTime;
        this.lastInteraction = LocalDateTime.now();
    }

    public LocalDateTime getLastInteraction() {
        return lastInteraction;
    }

    public void setLastInteraction(LocalDateTime lastInteraction) {
        this.lastInteraction = lastInteraction;
    }
    
    @Lob
    @Column(name = "chat_history", length = 100000)
    private String chatHistoryJson;

    public String getChatHistoryJson() {
        return chatHistoryJson;
    }

    public void setChatHistoryJson(String chatHistoryJson) {
        this.chatHistoryJson = chatHistoryJson;
        this.lastInteraction = LocalDateTime.now();
    }
    
    public void reset() {
        this.step = BookingStep.NONE;
        this.tempName = null;
        this.tempDate = null;
        this.tempTime = null;
        this.chatHistoryJson = null;
        this.lastInteraction = LocalDateTime.now();
    }
}
