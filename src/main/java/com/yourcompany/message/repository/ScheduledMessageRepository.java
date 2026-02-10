package com.yourcompany.message.repository;

import com.yourcompany.message.model.ScheduledMessage;
import com.yourcompany.message.model.enums.MessageStatus;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.Instant;
import java.util.List;

@ApplicationScoped
public class ScheduledMessageRepository implements PanacheRepository<ScheduledMessage> {

    // public List<ScheduledMessage> getAllMessages() {
    //  return listAll();
    // }

    public void CreateMessage(final ScheduledMessage message) {
        persist(message);
    }

    public List<ScheduledMessage> findMessagesBySendAt()
    {
        return list("sendAt <= ?1 and status = ?2", Instant.now(), MessageStatus.PENDING);
    }

    /*public void UpdateMessageStatus(final ScheduledMessage message)
    {
        this.getEntityManager().merge(message);
    }*/

    public List<ScheduledMessage> getAllMessages()
    {
        return listAll();
    }

    public List<ScheduledMessage> getMessagesByStatus(final MessageStatus status) {
        return list("status", status);
    }
    //TODO Extend?
}
