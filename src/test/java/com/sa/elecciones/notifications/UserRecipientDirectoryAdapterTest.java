package com.sa.elecciones.notifications;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.sa.elecciones.notifications.infrastructure.users.UserRecipientDirectoryAdapter;
import com.sa.elecciones.users.application.api.IUserLookUp;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserRecipientDirectoryAdapterTest {
  @Mock
  private IUserLookUp userLookUp;

  @Test
  void returnsEmailFromUsersModuleApi() {
    when(userLookUp.findEmailById(42L)).thenReturn(Optional.of("citizen@example.com"));
    UserRecipientDirectoryAdapter adapter = new UserRecipientDirectoryAdapter(userLookUp);

    String email = adapter.findEmailByUserId(42L);

    assertEquals("citizen@example.com", email);
  }

  @Test
  void rejectsUserWithoutEmail() {
    when(userLookUp.findEmailById(42L)).thenReturn(Optional.empty());
    UserRecipientDirectoryAdapter adapter = new UserRecipientDirectoryAdapter(userLookUp);

    assertThrows(IllegalStateException.class, () -> adapter.findEmailByUserId(42L));
  }
}
