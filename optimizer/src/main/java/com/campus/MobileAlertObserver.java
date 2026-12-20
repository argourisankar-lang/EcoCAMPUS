package com.campus;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MobileAlertObserver {

    private static final String BRIDGE_URL = "http://localhost:4000/alert";
    private static final double HIGH_ENERGY_THRESHOLD_KWH = 50.0;

    private static final HttpClient httpClient = HttpClient.newHttpClient();
    private static final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM dd, HH:mm");

    public static void sendBookingAlert(String venueName, String bookedBy, LocalDateTime start,
                                        LocalDateTime end, double durationHours, double projectedKwh,
                                        String purpose) {
        boolean isHighEnergy = projectedKwh >= HIGH_ENERGY_THRESHOLD_KWH;
        String alertType = isHighEnergy ? "HIGH_ENERGY" : "BOOKING";

        String title = isHighEnergy
                ? "⚡ HIGH ENERGY BOOKING: " + venueName
                : "✅ Venue Booked: " + venueName;

        String body = String.format(
                "Organizer: %s\nEvent: %s\nSlot: %s → %s (%.1f hrs)\nEst. Power: %.2f kWh%s",
                bookedBy,
                purpose,
                start.format(fmt),
                end.format(fmt),
                durationHours,
                projectedKwh,
                isHighEnergy ? "\n⚠️ Exceeds 50 kWh threshold! High HVAC/AC load." : ""
        );

        dispatchToBridge(alertType, title, body, isHighEnergy);
    }

    public static void sendCancellationAlert(int bookingId, String venueName, LocalDateTime start, LocalDateTime end) {
        String title = "🗑️ Booking Cancelled: " + venueName;
        String body = String.format(
                "Booking ID: #%d\nFreed Slot: %s → %s\nStatus: Cancelled & energy log reversed.",
                bookingId,
                start.format(fmt),
                end.format(fmt)
        );

        dispatchToBridge("CANCELLED", title, body, false);
    }

    public static void sendErrorOrWarningAlert(String title, String body) {
        dispatchToBridge("ERROR", "🚨 " + title, body, false);
    }

    private static void dispatchToBridge(String alertType, String title, String body, boolean highEnergy) {
        String jsonPayload = String.format(
                "{\"type\":\"%s\",\"title\":\"%s\",\"body\":\"%s\",\"highEnergy\":%b}",
                escapeJson(alertType),
                escapeJson(title),
                escapeJson(body),
                highEnergy
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BRIDGE_URL))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                .build();

        httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(res -> System.out.println("📱 Mobile Alert Sent [" + alertType + "] (HTTP " + res.statusCode() + ")"))
                .exceptionally(err -> {
                    System.err.println("⚠️ Alert bridge offline: " + err.getMessage());
                    return null;
                });
    }

    private static String escapeJson(String text) {
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n");
    }
}