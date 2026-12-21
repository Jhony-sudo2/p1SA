package com.sa.elecciones.notifications;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sa.elecciones.notifications.application.model.NotificationLogPage;
import com.sa.elecciones.notifications.application.model.NotificationStatus;
import com.sa.elecciones.notifications.application.port.out.INotificationRepository;
import com.sa.elecciones.notifications.features.querynotificationlog.application.QueryNotificationLogQuery;
import com.sa.elecciones.notifications.features.querynotificationlog.application.QueryNotificationLogResult;
import com.sa.elecciones.notifications.features.querynotificationlog.application.QueryNotificationLogUseCase;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class QueryNotificationLogUseCaseTest {
  @Mock private INotificationRepository notificationRepository;

  @InjectMocks private QueryNotificationLogUseCase useCase;

  @Test
  void trimsRecipientEmailAndReturnsRequestedPage() {
    NotificationLogPage page = new NotificationLogPage(List.of(), 2, 10, 0);
    when(notificationRepository.search(NotificationStatus.FALLIDA, "admin@example.test", 2, 10))
        .thenReturn(page);

    QueryNotificationLogResult result = useCase.execute(
        new QueryNotificationLogQuery(NotificationStatus.FALLIDA, " admin@example.test ", 2, 10));

    assertEquals(page, result.notifications());
    verify(notificationRepository).search(NotificationStatus.FALLIDA, "admin@example.test", 2, 10);
  }

  @Test
  void rejectsNegativePageBeforeRepositoryCall() {
    assertThrows(IllegalArgumentException.class, () -> useCase.execute(
        new QueryNotificationLogQuery(null, null, -1, 20)));

    verify(notificationRepository, never()).search(null, null, -1, 20);
  }

  @Test
  void rejectsPageSizeOutsideSupportedRange() {
    assertThrows(IllegalArgumentException.class, () -> useCase.execute(
        new QueryNotificationLogQuery(null, null, 0, 101)));

    verify(notificationRepository, never()).search(null, null, 0, 101);
  }
}
