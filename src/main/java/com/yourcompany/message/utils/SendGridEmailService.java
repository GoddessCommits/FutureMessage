package com.yourcompany.message.utils;

import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import java.io.IOException;

@ApplicationScoped
public class SendGridEmailService {

    private final SendGrid sg;
    private final String senderName;
    private final String senderEmail;

    // Use Quarkus ConfigProperty for better flexibility
    public SendGridEmailService(
            @ConfigProperty(name = "sendgrid.api.key") final String apiKey,
            @ConfigProperty(name = "sendgrid.sender.name") final String senderName,
            @ConfigProperty(name = "sendgrid.sender.email") final String senderEmail) {
        this.sg = new SendGrid(apiKey);
        this.senderName = senderName;
        this.senderEmail = senderEmail;
    }

    public void sendEmail(final String recipientEmail, final String subject, final String body) throws IOException {
        final Email from = new Email(senderEmail, senderName);
        final Email to = new Email(recipientEmail);
        final Content content = new Content("text/plain", body);

        final Mail mail = new Mail(from, subject, to, content);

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
