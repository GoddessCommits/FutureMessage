package com.yourcompany.message.repository;

import com.yourcompany.message.model.ScheduledMessage;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDateTime;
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
        //todo test that this does work
        //add only status pending, don't get them all
        //it is an instant not a date and time
        return find("sendAt", LocalDateTime.now()).list();
    }

    /*public void UpdateMessageStatus(final ScheduledMessage message)
    {
        this.getEntityManager().merge(message);
    }*/
    //TODO Extend?
}
