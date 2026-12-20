package com.sa.elecciones.notifications.infrastructure.users;

import com.sa.elecciones.notifications.features.sendnotification.application.port.out.IRecipientDirectory;
import com.sa.elecciones.users.application.api.IUserLookUp;
import org.springframework.stereotype.Component;

@Component
public class UserRecipientDirectoryAdapter implements IRecipientDirectory {
  private final IUserLookUp userLookUp;

  public UserRecipientDirectoryAdapter(IUserLookUp userLookUp) {
    this.userLookUp = userLookUp;
  }

  @Override
  public String findEmailByUserId(Long userId) {
    return userLookUp.findEmailById(userId)
        .filter(email -> !email.isBlank())
        .orElseThrow(() -> new IllegalStateException("Notification recipient has no email: " + userId));
  }
}
