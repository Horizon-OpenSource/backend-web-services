package com.horizon.ecotrack.platform.iam.infrastructure.email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class EmailGateway {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(EmailGateway.class);

    private final ObjectProvider<JavaMailSender> senders;
    private final String from;
    private final String frontendUrl;

    public EmailGateway(
            ObjectProvider<JavaMailSender> senders,

            @Value("${ecotrack.mail.from:}")
            String from,

            @Value("${ecotrack.frontend.url:http://localhost:4200}")
            String frontendUrl
    ) {
        this.senders = senders;
        this.from = from;
        this.frontendUrl =
                frontendUrl.replaceAll("/+$", "");
    }

    public void sendPasswordReset(
            String email,
            String token
    ) {
        String link = frontendUrl
                + "/reset-password#token="
                + token;

        send(
                email,
                "EcoTrack - Password recovery",
                "Use the following link to reset your password:\n\n"
                        + link
                        + "\n\nThis link expires in 30 minutes."
                        + "\nIf you did not request this change, ignore this email."
        );
    }

    public void sendInvitation(
            String email,
            String token
    ) {
        String link = frontendUrl
                + "/accept-invitation#token="
                + token;

        send(
                email,
                "EcoTrack - Organization invitation",
                "You have been invited to join an organization in EcoTrack."
                        + "\n\nAccept your invitation:\n"
                        + link
                        + "\n\nThis invitation expires in 24 hours."
        );
    }

    private void send(
            String recipient,
            String subject,
            String body
    ) {
        var sender = senders.getIfAvailable();

        if (sender == null || from.isBlank()) {
            LOGGER.warn("SMTP provider is not configured");
            throw new EmailDeliveryException();
        }

        var message = new SimpleMailMessage();

        message.setFrom(from);
        message.setTo(recipient);
        message.setSubject(subject);
        message.setText(body);

        try {
            sender.send(message);

        } catch (MailException exception) {

            LOGGER.warn("SMTP provider rejected an email delivery");

            throw new EmailDeliveryException();
        }
    }
}