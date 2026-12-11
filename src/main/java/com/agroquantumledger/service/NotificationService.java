package com.agroquantumledger.service;

import com.agroquantumledger.entity.Notification;
import com.agroquantumledger.entity.User;

import java.util.List;

public interface NotificationService {
    void notify(User recipient, String title, String message, String type);
    List<Notification> forUser(Long userId);
    void markRead(Long notificationId);
}
