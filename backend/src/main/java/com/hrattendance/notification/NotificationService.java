package com.hrattendance.notification;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Notification hook for state-changing events (leave/overtime decisions).
 * A real deployment would plug push/SMS/email in here; for this project the
 * channel is a structured log line so the hook point in each service is
 * real and exercised, without pulling in an external push/mail dependency
 * the portfolio can't actually test against.
 */
@Slf4j
@Service
public class NotificationService {

    public void notify(NotificationEvent event) {
        if (event.userId() == null) {
            return;
        }
        log.info("[notification] to_user={} subject=\"{}\" message=\"{}\"",
                event.userId(), event.subject(), event.message());
    }
}
