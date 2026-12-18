
package com.notifyx.notification_platform.service.channel;

import com.notifyx.notification_platform.entity.Notification;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class SmsNotificationChannel {

    @Value("${twilio.account-sid:}")
    private String accountSid;

    @Value("${twilio.auth-token:}")
    private String authToken;

    @Value("${twilio.phone-number:}")
    private String fromPhoneNumber;

    public void send(Notification notification) {

        // Ensure Twilio credentials are configured
        if (accountSid.isBlank() || authToken.isBlank()
                || fromPhoneNumber.isBlank()) {
            throw new IllegalStateException(
                    "Twilio credentials are not configured");
        }

        try {
            // Initialize Twilio client
            Twilio.init(accountSid, authToken);

            // Send SMS
            Message.creator(
                    new PhoneNumber(notification.getRecipient()),
                    new PhoneNumber(fromPhoneNumber),
                    "sms_account_alerts"
            ).create();

        } catch (Exception ex) {
            throw new RuntimeException(
                    "Failed to send SMS to: "
                            + notification.getRecipient(), ex);
        }
    }
}
