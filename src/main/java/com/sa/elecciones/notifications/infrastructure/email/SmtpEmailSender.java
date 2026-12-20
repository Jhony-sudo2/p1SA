package com.sa.elecciones.notifications.infrastructure.email;

import com.sa.elecciones.notifications.features.sendnotification.application.port.out.IEmailSender;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class SmtpEmailSender implements IEmailSender {
  private final JavaMailSender mailSender;
  private final String senderAddress;

  public SmtpEmailSender(JavaMailSender mailSender,
      @Value("${spring.mail.username:}") String senderAddress) {
    this.mailSender = mailSender;
    this.senderAddress = senderAddress;
  }

  @Override
  public void send(String recipient, String subject, String body) {
    if (senderAddress.isBlank()) {
      throw new IllegalStateException("SMTP sender address is not configured");
    }
    SimpleMailMessage message = new SimpleMailMessage();
    message.setFrom(senderAddress);
    message.setTo(recipient);
    message.setSubject(subject);
    message.setText(body);
    mailSender.send(message);
  }
}
