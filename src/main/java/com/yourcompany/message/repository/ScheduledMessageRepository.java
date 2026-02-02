package com.yourcompany.message.repository;

import com.yourcompany.message.domain.ScheduledMessage;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ScheduledMessageRepository implements PanacheRepository<ScheduledMessage> {
}