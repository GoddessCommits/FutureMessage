package com.yourcompany.message.service;

import com.yourcompany.message.model.ScheduledMessage;
import com.yourcompany.message.model.enums.MessageStatus;
import com.yourcompany.message.repository.ScheduledMessageRepository;
import io.quarkus.mailer.Mail;
import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.Duration;
import java.util.List;

@ApplicationScoped
public class ScheduledMessageService {

    @Inject
    ScheduledMessageRepository repository;
    @Inject
    io.quarkus.mailer.reactive.ReactiveMailer mailer;

    //todo return ID when new message is created in database?
    @Transactional
    public void scheduleNewMessage(final ScheduledMessage messageDto) {
        ScheduledMessage message = SetMessageInfo(messageDto);
        repository.CreateMessage(message);
    }

    private ScheduledMessage SetMessageInfo(final ScheduledMessage messageDto) {
        ScheduledMessage message = new ScheduledMessage();
        message.emailRecipient = messageDto.emailRecipient;
        message.subject = messageDto.subject;
        message.content = messageDto.content;
        message.sendAt = messageDto.sendAt;
        message.status = MessageStatus.PENDING;
        return message;
    }

    @Transactional
    public List<ScheduledMessage> getAllMessages() {
        return repository.getAllMessages();
    }

    @Scheduled(every = "120s")
    public void autoProcess() {
        //with this it will auto try every 2 minutes
        ProcessPendingMessages();
    }

    //todo make private after testing
    @Transactional // This is crucial for saving the status!
    public void ProcessPendingMessages() {
        // Make sure your repo query only finds PENDING
        final List<ScheduledMessage> messagesToSend = repository.findMessagesBySendAt();

        int countFailedMessages = 0;

        for (ScheduledMessage message : messagesToSend) {
            try {
                // Use .subscribeAsCompletionStage() or just mailer.send().await()
                // to force the code to wait for the SMTP result.
                mailer.send(
                        Mail.withText(message.emailRecipient, message.subject, message.content)
                ).await().atMost(Duration.ofSeconds(10));

                message.status = MessageStatus.SENT;
                System.out.println("Successfully sent to: " + message.emailRecipient);

            } catch (Exception e) {
                // Now this catch block will actually run when 'Invalid credentials' happens!
                message.status = MessageStatus.FAILED;
                countFailedMessages++;
                System.err.println("Failed to send email: " + e.getMessage());
            }

            // With @Transactional, you don't even need repository.persist(message)
            // if the entity was loaded from the DB, but it doesn't hurt.
        }

        if (countFailedMessages > 0) {
            System.out.println("Batch completed. Failed messages: " + countFailedMessages);
        }
    }

    public List<ScheduledMessage> getMessagesByStatus(final MessageStatus status) {
        return repository.getMessagesByStatus(status);
    }
}