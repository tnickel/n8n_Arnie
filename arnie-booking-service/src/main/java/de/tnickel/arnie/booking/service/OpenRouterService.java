package de.tnickel.arnie.booking.service;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.tnickel.arnie.booking.model.Appointment;
import de.tnickel.arnie.booking.model.BookingSession;
import de.tnickel.arnie.booking.repository.AppointmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class OpenRouterService {

    private static final Logger log = LoggerFactory.getLogger(OpenRouterService.class);
    private static final DateTimeFormatter GERMAN_DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    @Value("${openrouter.api.key:}")
    private String apiKey;

    @Value("${openrouter.api.url:https://openrouter.ai/api/v1}")
    private String apiUrl;

    @Value("${openrouter.model:openai/gpt-4o-mini}")
    private String modelName;

    private final GoogleCalendarService googleCalendarService;
    private final AppointmentRepository appointmentRepository;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public OpenRouterService(GoogleCalendarService googleCalendarService, AppointmentRepository appointmentRepository) {
        this.googleCalendarService = googleCalendarService;
        this.appointmentRepository = appointmentRepository;
        this.httpClient = HttpClient.newBuilder().build();
        this.objectMapper = new ObjectMapper()
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                .setSerializationInclusion(JsonInclude.Include.NON_NULL);
    }

    public String processMessage(BookingSession session, String userMessage) {
        if (apiKey == null || apiKey.isEmpty()) {
            log.warn("OpenRouter API Key is not configured. Falling back to static message.");
            return "Entschuldigung, die KI-Verbindung ist derzeit nicht konfiguriert.";
        }

        try {
            // Load or initialize chat history
            List<Map<String, Object>> messages = loadHistory(session.getChatHistoryJson());
            if (messages.isEmpty()) {
                messages.add(createSystemMessage());
            }

            // Append user message
            messages.add(Map.of("role", "user", "content", userMessage));

            // Call LLM loop (handles potential function calling)
            String assistantReply = executeChatLoop(messages, session.getTelegramChatId());

            // Save history
            session.setChatHistoryJson(objectMapper.writeValueAsString(messages));

            return assistantReply;
        } catch (Exception e) {
            log.error("Error during OpenRouter processing", e);
            return "Bei der Verarbeitung deiner Nachricht ist ein Fehler aufgetreten. Bitte versuche es noch einmal.";
        }
    }

    private List<Map<String, Object>> loadHistory(String json) {
        if (json == null || json.isEmpty()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(json, List.class);
        } catch (IOException e) {
            log.warn("Failed to parse chat history JSON, starting fresh: {}", e.getMessage());
            return new ArrayList<>();
        }
    }

    private Map<String, Object> createSystemMessage() {
        String todayGerman = LocalDate.now().format(GERMAN_DATE_FORMAT);
        String todayIso = LocalDate.now().toString();

        String systemPrompt = "Du bist ein freundlicher, humorvoller und hilfsbereiter Termin-Buchungs-Assistent namens 'Arnie' für einen Google Kalender.\n" +
                "Antworte immer auf Deutsch und sei höflich.\n" +
                "Heute ist der " + todayGerman + ".\n\n" +
                "Dein Buchungsablauf:\n" +
                "1. Ermittle das gewünschte Datum. Wenn der Nutzer 'heute', 'morgen', 'nächsten Montag' o.ä. schreibt, berechne das korrekte Datum (Format YYYY-MM-DD) selbst basierend auf dem heutigen Datum (" + todayIso + ").\n" +
                "2. Rufe das Tool 'get_available_slots' auf, um die Verfügbarkeit für dieses Datum zu prüfen.\n" +
                "3. Nenne dem Nutzer die freien Zeiten übersichtlich und frage nach der gewünschten Uhrzeit und dem Namen der Person.\n" +
                "4. Wenn du Name, Datum und Uhrzeit hast, rufe das Tool 'create_appointment' auf, um den Termin einzutragen.\n" +
                "5. Bestätige dem Nutzer den eingetragenen Termin abschließend freundlich.\n\n" +
                "WICHTIG: Antworte kurz und präzise. Rufe Tools direkt auf, sobald du die Parameter dafür hast. Nenne dem Nutzer niemals rohe JSON-Antworten.";

        return Map.of("role", "system", "content", systemPrompt);
    }

    private String executeChatLoop(List<Map<String, Object>> messages, String chatId) throws Exception {
        int maxIterations = 5;
        for (int i = 0; i < maxIterations; i++) {
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", modelName);
            requestBody.put("messages", messages);
            requestBody.put("tools", getToolsSpec());

            String jsonPayload = objectMapper.writeValueAsString(requestBody);
            log.debug("Sending payload to OpenRouter: {}", jsonPayload);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl + "/chat/completions"))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                log.error("OpenRouter API returned error. Code: {}, Body: {}", response.statusCode(), response.body());
                throw new RuntimeException("OpenRouter API error: " + response.statusCode());
            }

            Map<String, Object> responseMap = objectMapper.readValue(response.body(), Map.class);
            List<Map<String, Object>> choices = (List<Map<String, Object>>) responseMap.get("choices");
            if (choices == null || choices.isEmpty()) {
                throw new RuntimeException("Empty response choices from OpenRouter");
            }

            Map<String, Object> choice = choices.get(0);
            Map<String, Object> assistantMessage = (Map<String, Object>) choice.get("message");
            messages.add(assistantMessage);

            List<Map<String, Object>> toolCalls = (List<Map<String, Object>>) assistantMessage.get("tool_calls");
            if (toolCalls == null || toolCalls.isEmpty()) {
                // No tool calls, assistant finished replying
                return (String) assistantMessage.get("content");
            }

            // Execute all requested tool calls
            for (Map<String, Object> toolCall : toolCalls) {
                String callId = (String) toolCall.get("id");
                Map<String, Object> function = (Map<String, Object>) toolCall.get("function");
                String name = (String) function.get("name");
                String argumentsStr = (String) function.get("arguments");

                log.info("LLM requested Tool call: {} with arguments: {}", name, argumentsStr);
                Map<String, Object> arguments = objectMapper.readValue(argumentsStr, Map.class);

                String result;
                try {
                    result = executeTool(name, arguments, chatId);
                } catch (Exception e) {
                    log.error("Error executing tool {}", name, e);
                    result = "{\"error\": \"" + e.getMessage() + "\"}";
                }

                messages.add(Map.of(
                        "role", "tool",
                        "tool_call_id", callId,
                        "name", name,
                        "content", result
                ));
            }
        }
        throw new RuntimeException("Max LLM loop iterations exceeded");
    }

    private String executeTool(String name, Map<String, Object> arguments, String chatId) throws Exception {
        if ("get_available_slots".equals(name)) {
            String dateStr = (String) arguments.get("date");
            LocalDate date = LocalDate.parse(dateStr);
            List<LocalTime> freeSlots = googleCalendarService.getAvailableSlots(date);
            
            List<String> formattedSlots = freeSlots.stream()
                    .map(t -> t.toString())
                    .toList();
            
            Map<String, Object> res = Map.of("date", dateStr, "available_slots", formattedSlots);
            return objectMapper.writeValueAsString(res);
        } else if ("create_appointment".equals(name)) {
            String customerName = (String) arguments.get("customerName");
            String dateStr = (String) arguments.get("date");
            String timeStr = (String) arguments.get("time");

            LocalDate date = LocalDate.parse(dateStr);
            LocalTime time = LocalTime.parse(timeStr);

            log.info("Booking appointment via Tool: {} on {} at {}", customerName, date, time);

            // Buchen über Google Calendar
            String googleEventId = googleCalendarService.createEvent(date, time, "Termin: " + customerName, "Gebucht über Telegram Bot");

            // Speichern in lokaler H2-Datenbank
            Appointment appointment = new Appointment();
            appointment.setCustomerName(customerName);
            appointment.setDate(date);
            appointment.setTime(time);
            appointment.setTelegramChatId(chatId);
            appointment.setStatus("CONFIRMED");
            appointment.setGoogleEventId(googleEventId);
            appointmentRepository.save(appointment);

            Map<String, Object> res = Map.of("status", "success", "message", "Termin erfolgreich gebucht.");
            return objectMapper.writeValueAsString(res);
        }
        throw new IllegalArgumentException("Unknown tool name: " + name);
    }

    private List<Map<String, Object>> getToolsSpec() {
        return List.of(
                Map.of(
                        "type", "function",
                        "function", Map.of(
                                "name", "get_available_slots",
                                "description", "Ruft die Liste der freien Termine für ein bestimmtes Datum ab.",
                                "parameters", Map.of(
                                        "type", "object",
                                        "properties", Map.of(
                                                "date", Map.of(
                                                        "type", "string",
                                                        "description", "Das Datum im ISO-Format (YYYY-MM-DD)"
                                                )
                                        ),
                                        "required", List.of("date")
                                )
                        )
                ),
                Map.of(
                        "type", "function",
                        "function", Map.of(
                                "name", "create_appointment",
                                "description", "Erstellt einen neuen festen Termin im Google Kalender und der lokalen H2 Datenbank.",
                                "parameters", Map.of(
                                        "type", "object",
                                        "properties", Map.of(
                                                "customerName", Map.of(
                                                        "type", "string",
                                                        "description", "Der Vor- und Nachname des Kunden"
                                                ),
                                                "date", Map.of(
                                                        "type", "string",
                                                        "description", "Das Datum im ISO-Format (YYYY-MM-DD)"
                                                ),
                                                "time", Map.of(
                                                        "type", "string",
                                                        "description", "Die Uhrzeit im Format HH:MM"
                                                )
                                        ),
                                        "required", List.of("customerName", "date", "time")
                                )
                        )
                )
        );
    }
}
