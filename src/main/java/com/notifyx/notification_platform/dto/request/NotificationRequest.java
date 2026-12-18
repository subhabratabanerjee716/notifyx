
package com.notifyx.notification_platform.dto.request;

import com.notifyx.notification_platform.enums.NotificationChannelType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NotificationRequest {

    @NotBlank(message = "Recipient is required")
    @Size(max = 2048)
    private String recipient;

    @NotNull(message = "Notification channel is required")
    private NotificationChannelType channel;

    @Size(max = 255)
    private String subject;

    @NotBlank(message = "Message cannot be empty")
    private String message;
}
