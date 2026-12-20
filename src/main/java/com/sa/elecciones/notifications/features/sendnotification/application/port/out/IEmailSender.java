package com.sa.elecciones.notifications.features.sendnotification.application.port.out;

public interface IEmailSender {
  void send(String recipient, String subject, String body);
}
