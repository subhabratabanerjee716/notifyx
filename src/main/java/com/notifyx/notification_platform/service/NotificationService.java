
package com.notifyx.notification_platform.service;

import com.notifyx.notification_platform.dto.request.NotificationRequest;
import com.notifyx.notification_platform.dto.response.NotificationResponse;
import com.notifyx.notification_platform.entity.Notification;
import com.notifyx.notification_platform.enums.NotificationStatus;
import com.notifyx.notification_platform.exception.ResourceNotFoundException;
import com.notifyx.notification_platform.messaging.producer.NotificationProducer;
import com.notifyx.notification_platform.repository.NotificationRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationProducer notificationProducer;
    @Transactional
    public NotificationResponse createNotification(NotificationRequest request) {

        Notification notification = new Notification();

        notification.setRecipient(request.getRecipient());
        notification.setChannel(request.getChannel());
        notification.setSubject(request.getSubject());
        notification.setMessage(request.getMessage());
        notification.setStatus(NotificationStatus.PENDING);

        // Save notification in PostgreSQL
        Notification saved = notificationRepository.save(notification);

        // Publish notification ID to RabbitMQ
        notificationProducer.publishNotification(saved.getId());

        // Return API response
        return mapToResponse(saved);
    }


    @Transactional(readOnly = true)
    public NotificationResponse getNotificationById(Long id) {

        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                "Notification not found with id: " + id
        ));

        return mapToResponse(notification);
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getAllNotifications(
            int page, int size) {

        Pageable pageable = PageRequest.of(page, size);

        return notificationRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

    private NotificationResponse mapToResponse(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .recipient(notification.getRecipient())
                .channel(notification.getChannel())
                .subject(notification.getSubject())
                .message(notification.getMessage())
                .status(notification.getStatus())
                .createdAt(notification.getCreatedAt())
                .build();
    }

}
