
package com.notifyx.notification_platform.dto.response;

import com.notifyx.notification_platform.enums.NotificationChannelType;
import com.notifyx.notification_platform.enums.NotificationStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class NotificationResponse {

    private Long id;
    private String recipient;
    private NotificationChannelType channel;
    private String subject;
    private String message;
    private NotificationStatus status;
    private LocalDateTime createdAt;
}
