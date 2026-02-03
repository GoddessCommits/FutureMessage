package com.yourcompany.message.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import com.yourcompany.message.domain.enums.MessageStatus;

@Entity
@Table(
        name = "scheduled_messages",
        indexes = {
                @Index(name = "idx_scheduled_status", columnList = "status"),
                @Index(name = "idx_scheduled_send_at", columnList = "send_at")
        }
)
public class ScheduledMessage {

    @Id
    @GeneratedValue
    public UUID id;

    @Column(nullable = false, length = 60)
    public String toUserId;

    @Column(nullable = false, length = 2000)
    public String content;

    @Column(name = "send_at", nullable = false)
    public Instant sendAt;

    @Enumerated(EnumType.STRING) // Stores "PENDING" instead of 0 in DB
    @Column(name = "status", nullable = false, length = 20)
    public enum MessageStatus;
}