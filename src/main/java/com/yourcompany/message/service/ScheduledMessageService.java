package com.yourcompany.message.service;

import com.yourcompany.message.model.ScheduledMessage;
import com.yourcompany.message.model.enums.MessageStatus;
import com.yourcompany.message.repository.ScheduledMessageRepository;
import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
public class ScheduledMessageService {

    @Inject
    ScheduledMessageRepository repository;
    @Inject
    Mailer mailer;

    //todo return ID when new message is created in database?
    @Transactional
    public void scheduleNewMessage(final ScheduledMessage messagedto) {
        ScheduledMessage message = SetMessageInfo(messagedto);
        repository.CreateMessage(message);
    }

    private ScheduledMessage SetMessageInfo(final ScheduledMessage messagedto) {
        ScheduledMessage message = new ScheduledMessage();
        message.emailRecipient = messagedto.emailRecipient;
        message.content = messagedto.content;
        message.sendAt = messagedto.sendAt;
        message.status = MessageStatus.PENDING;
        return message;
    }

    @Scheduled(every = "1m")
    public void autoProcess() {
        //with this it will auto try every 1minute
        ProcessPendingMessages();
    }

    //todo make private after testing
    public void ProcessPendingMessages() {
        //todo get all messages status pending and send_at now and call the sender to send email
        final List<ScheduledMessage> messagesToSend = repository.findMessagesBySendAt();
        int countFailedMessages = 0;
        for (ScheduledMessage message : messagesToSend) {
            try {
                mailer.send(
                        Mail.withText(message.emailRecipient, message.subject, message.content)
                );
                //todo add validation for send actually happened
                message.status = MessageStatus.SENT;
            } catch (Exception e) {
                message.status = MessageStatus.FAILED;
                repository.persist(message);
                countFailedMessages++;
            }
            //todo log the counter of failed messages
            if (countFailedMessages > 0) {
                System.out.println("Batch completed. Failed messages: " + countFailedMessages);
            }
            repository.persist(message);
        }
    }
}