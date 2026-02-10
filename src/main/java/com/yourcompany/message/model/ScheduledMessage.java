package com.yourcompany.message.model;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import com.yourcompany.message.model.enums.MessageStatus;

@Entity
public class ScheduledMessage extends PanacheEntityBase {

    @Id
    @GeneratedValue
    public UUID id;

    @Column(nullable = false, length = 60)
    public String emailRecipient;

    @Column(nullable = false, length = 24)
    public String subject;

    @Column(nullable = false, length = 20000)
    public String content;

    @Column(name = "send_at", nullable = false)
    //TODO find out why instant, why not date and time
    public Instant sendAt;

    @Enumerated(EnumType.STRING) // Stores "PENDING", "SENT", etc. in the DB
    public MessageStatus status;
}