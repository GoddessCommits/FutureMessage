package com.yourcompany.message.utils;

import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import com.yourcompany.message.model.ScheduledMessage;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import java.io.IOException;

@ApplicationScoped
public class SendGridEmailService {

    private final SendGrid sg;

    // Use Quarkus ConfigProperty for better flexibility
    public SendGridEmailService(@ConfigProperty(name = "sendgrid.api.key") final String apiKey) {
        this.sg = new SendGrid(apiKey);
    }

    public void sendEmail(final ScheduledMessage message) throws IOException {
        final Email from = new Email("fromthepast@goddesscommits.dev");
        final Email to = new Email(message.emailRecipient);
        final Content content = new Content("text/plain", message.content);

        final Mail mail = new Mail(from, message.subject, to, content);

        Request request = new Request();
        request.setMethod(Method.POST);
        request.setEndpoint("mail/send");
        request.setBody(mail.build());

        final Response response = sg.api(request);

        if (response.getStatusCode() >= 400) {
            throw new RuntimeException("SendGrid error: " + response.getBody());
        }
    }
}