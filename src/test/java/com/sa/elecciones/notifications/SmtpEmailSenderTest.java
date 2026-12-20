package com.sa.elecciones.notifications;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.sa.elecciones.notifications.infrastructure.email.SmtpEmailSender;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

@ExtendWith(MockitoExtension.class)
class SmtpEmailSenderTest {
  @Mock
  private JavaMailSender mailSender;

  @Test
  void sendsEmailFromConfiguredGmailAddress() {
    SmtpEmailSender sender = new SmtpEmailSender(mailSender, "sender@gmail.com");

    sender.send("recipient@example.com", "Review result", "The review is complete.");

    ArgumentCaptor<SimpleMailMessage> messageCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
    verify(mailSender).send(messageCaptor.capture());
    assertEquals("sender@gmail.com", messageCaptor.getValue().getFrom());
    assertEquals("recipient@example.com", messageCaptor.getValue().getTo()[0]);
    assertEquals("Review result", messageCaptor.getValue().getSubject());
    assertEquals("The review is complete.", messageCaptor.getValue().getText());
  }

  @Test
  void refusesToSendWhenSenderAddressIsNotConfigured() {
    SmtpEmailSender sender = new SmtpEmailSender(mailSender, "");

    assertThrows(IllegalStateException.class,
        () -> sender.send("recipient@example.com", "Review result", "The review is complete."));

    verify(mailSender, never()).send(org.mockito.ArgumentMatchers.any(SimpleMailMessage.class));
  }
}
