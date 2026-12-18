
package com.notifyx.notification_platform.service.channel;

import com.notifyx.notification_platform.entity.Notification;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Service
public class WebhookNotificationChannel {

    private final HttpClient httpClient;

    public WebhookNotificationChannel() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public void send(Notification notification) {

        try {
            URI webhookUri = URI.create(notification.getRecipient());

            // Only allow HTTP and HTTPS webhook URLs
            String scheme = webhookUri.getScheme();
            if (scheme == null ||
                    !(scheme.equalsIgnoreCase("http")
                            || scheme.equalsIgnoreCase("https"))) {
                throw new IllegalArgumentException(
                        "Webhook URL must use HTTP or HTTPS");
            }

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(webhookUri)
                    .timeout(Duration.ofSeconds(15))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(
                            notification.getMessage()))
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() < 200 ||
                    response.statusCode() >= 300) {
                throw new RuntimeException(
                        "Webhook failed with HTTP status: "
                                + response.statusCode());
            }

        } catch (Exception ex) {
            throw new RuntimeException(
                    "Failed to deliver webhook to: "
                            + notification.getRecipient(), ex);
        }
    }
}
