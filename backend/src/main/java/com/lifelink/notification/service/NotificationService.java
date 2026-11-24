package com.lifelink.notification.service;

import com.lifelink.common.exception.ForbiddenException;
import com.lifelink.common.exception.ResourceNotFoundException;
import com.lifelink.notification.dto.NotificationResponse;
import com.lifelink.notification.dto.UnreadCountResponse;
import com.lifelink.notification.model.Notification;
import com.lifelink.notification.model.NotificationType;
import com.lifelink.notification.repository.NotificationRepository;
import com.lifelink.user.model.Role;
import com.lifelink.user.model.User;
import com.lifelink.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(NotificationRepository notificationRepository, UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public NotificationResponse createNotification(
            User user,
            String title,
            String message,
            NotificationType type,
            String referenceType,
            UUID referenceId) {

        Notification notification = new Notification(user, title, message, type, referenceType, referenceId);
        notification = notificationRepository.save(notification);
        return mapToResponse(notification);
    }

    @Transactional
    public void notifyAllAdmins(String title, String message, NotificationType type, String referenceType, UUID referenceId) {
        List<User> admins = userRepository.findByRole(Role.ADMIN);
        for (User admin : admins) {
            Notification notification = new Notification(admin, title, message, type, referenceType, referenceId);
            notificationRepository.save(notification);
        }
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getUserNotifications(User user, boolean unreadOnly, Pageable pageable) {
        if (unreadOnly) {
            return notificationRepository.findByUserAndIsReadFalseOrderByCreatedAtDesc(user, pageable)
                    .map(this::mapToResponse);
        }
        return notificationRepository.findByUserOrderByCreatedAtDesc(user, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public UnreadCountResponse getUnreadCount(User user) {
        return new UnreadCountResponse(notificationRepository.countByUserAndIsReadFalse(user));
    }

    @Transactional
    public NotificationResponse markAsRead(UUID notificationId, User user) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", notificationId));

        if (!notification.getUser().getId().equals(user.getId())) {
            throw new ForbiddenException("Cannot access notifications belonging to another user.");
        }

        if (!notification.isRead()) {
            notification.setRead(true);
            notification.setReadAt(Instant.now());
            notification = notificationRepository.save(notification);
        }

        return mapToResponse(notification);
    }

    @Transactional
    public void markAllAsRead(User user) {
        notificationRepository.markAllAsRead(user, Instant.now());
    }

    private NotificationResponse mapToResponse(Notification n) {
        NotificationResponse res = new NotificationResponse();
        res.setId(n.getId());
        res.setUserId(n.getUser().getId());
        res.setTitle(n.getTitle());
        res.setMessage(n.getMessage());
        res.setType(n.getType());
        res.setReferenceType(n.getReferenceType());
        res.setReferenceId(n.getReferenceId());
        res.setRead(n.isRead());
        res.setCreatedAt(n.getCreatedAt());
        res.setReadAt(n.getReadAt());
        return res;
    }
}
