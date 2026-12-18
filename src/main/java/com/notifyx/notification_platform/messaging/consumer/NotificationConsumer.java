package com.notifyx.notification_platform.messaging.consumer;

import com.notifyx.notification_platform.config.RabbitMQConfig;
import com.notifyx.notification_platform.entity.Notification;
import com.notifyx.notification_platform.enums.NotificationChannelType;
import com.notifyx.notification_platform.enums.NotificationStatus;
import com.notifyx.notification_platform.repository.NotificationRepository;
import com.notifyx.notification_platform.service.channel.EmailNotificationChannel;

import com.notifyx.notification_platform.service.channel.SmsNotificationChannel;
import com.notifyx.notification_platform.service.channel.WebhookNotificationChannel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final NotificationRepository notificationRepository;
    private final EmailNotificationChannel emailNotificationChannel;
    private final SmsNotificationChannel smsNotificationChannel;
    private final WebhookNotificationChannel webhookNotificationChannel;
    @RabbitListener(queues = RabbitMQConfig.QUEUE_NAME)
    public void consumeNotification(Long notificationId) {

        log.info("Received notification ID: {}", notificationId);

        Notification notification = notificationRepository
                .findById(notificationId)
                .orElseThrow(() -> new RuntimeException(
                        "Notification not found: " + notificationId
                ));

        try {
            notification.setStatus(NotificationStatus.PROCESSING);
            notificationRepository.save(notification);

            if (notification.getChannel() == NotificationChannelType.EMAIL) {
                emailNotificationChannel.send(notification);
            }if (notification.getChannel() == NotificationChannelType.EMAIL) {
                emailNotificationChannel.send(notification);

            } else if (notification.getChannel() == NotificationChannelType.SMS) {
                smsNotificationChannel.send(notification);

            } else if (notification.getChannel() == NotificationChannelType.WEBHOOK) {
                webhookNotificationChannel.send(notification);

            } else {
                throw new UnsupportedOperationException(
                        "Unsupported channel: " + notification.getChannel());
            }

            notification.setStatus(NotificationStatus.SENT);
            notificationRepository.save(notification);

            log.info("Notification {} sent successfully", notificationId);

        } catch (Exception ex) {

            notification.setStatus(NotificationStatus.FAILED);
            notificationRepository.save(notification);

            log.error("Notification {} failed: {}",
                    notificationId, ex.getMessage(), ex);
        }
    }
}