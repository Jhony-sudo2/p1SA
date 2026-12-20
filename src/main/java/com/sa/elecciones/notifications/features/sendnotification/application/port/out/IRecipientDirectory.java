package com.sa.elecciones.notifications.features.sendnotification.application.port.out;

public interface IRecipientDirectory {
  String findEmailByUserId(Long userId);
}
