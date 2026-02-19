package com.yourcompany.message.service;

import com.yourcompany.message.model.ScheduledMessage;
import com.yourcompany.message.model.enums.MessageStatus;
import com.yourcompany.message.repository.ScheduledMessageRepository;
import com.yourcompany.message.utils.EncryptionUtil;
import com.yourcompany.message.utils.SendGridEmailService;
import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.jboss.logging.Logger;
import org.eclipse.microprofile.jwt.JsonWebToken;

import java.util.List;

@ApplicationScoped
public class ScheduledMessageService {
    private static final Logger LOG = Logger.getLogger(ScheduledMessageService.class);

    @Inject
    ScheduledMessageRepository repository;
    @Inject
    SendGridEmailService emailService;

    @Inject
    EncryptionUtil encryptionUtil;

    @Inject
    JsonWebToken jwt;

    //todo return ID when new message is created in database?
    @Transactional
    public void createNewMessage(final ScheduledMessage messageDto) {
        ScheduledMessage message = setMessageInfo(messageDto);
        repository.CreateMessage(message);
    }

    private ScheduledMessage setMessageInfo(final ScheduledMessage messageDto) {
        ScheduledMessage message = new ScheduledMessage();
        message.userId = jwt.getSubject();
        // encrypt recipient and content for data protection
        message.emailRecipient = encryptionUtil.encrypt(messageDto.emailRecipient);
        message.subject = messageDto.subject;
        message.content = encryptionUtil.encrypt(messageDto.content);
        message.sendAt = messageDto.sendAt;
        message.status = MessageStatus.PENDING;
        return message;
    }

    @Transactional
    public List<ScheduledMessage> getAllMessages() {
        return repository.getAllMessages();
    }

    @Scheduled(every = "{message.processing.interval:120s}")
    public void autoProcess() {
        processPendingMessages();
    }

    @Transactional
    public void processPendingMessages() {
        final List<ScheduledMessage> messagesToSend = repository.findMessagesBySendAt();

        if (messagesToSend.isEmpty()) {
            LOG.debug("No pending messages ready to send.");
            return;
        }

        int failedMessages = 0;

        for (ScheduledMessage message : messagesToSend) {
            try {
                final String recipient = encryptionUtil.decrypt(message.emailRecipient);
                final String content = encryptionUtil.decrypt(message.content);

                emailService.sendEmail(recipient, message.subject, content);

                message.status = MessageStatus.SENT;
                LOG.infof("Message %s sent successfully.", message.id);
            } catch (Exception e) {
                message.status = MessageStatus.FAILED;
                failedMessages++;
                LOG.errorf(e, "Failed to send message %s.", message.id);
            }
        }

        if (failedMessages > 0) {
            LOG.warnf("Email batch completed with failures. failed=%d total=%d",
                    failedMessages, messagesToSend.size());
        } else {
            LOG.infof("Email batch completed successfully. total=%d", messagesToSend.size());
        }
    }

    public List<ScheduledMessage> getMessagesByStatus(final MessageStatus status) {
        return repository.getMessagesByStatus(status);
    }
}
