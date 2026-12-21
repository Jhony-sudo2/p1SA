package com.sa.elecciones.users;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import com.sa.elecciones.users.domain.User;
import com.sa.elecciones.users.features.getprofile.application.GetProfielUseCase;
import com.sa.elecciones.users.features.getprofile.application.ProfileResult;
import com.sa.elecciones.users.features.getprofile.application.port.out.IGerProfileRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GetProfileUseCaseTest {
  @Mock private IGerProfileRepository repository;
  @InjectMocks private GetProfielUseCase useCase;

  @Test
  void returnsProfileFieldsForRequestedUser() {
    when(repository.getProfile(42L)).thenReturn(
        new User(42L, "1234567890123", "person@example.com", "Ana", "Perez", "hashed", null));

    ProfileResult result = useCase.execute(42L);

    assertEquals(42L, result.userId());
    assertEquals("1234567890123", result.cui());
    assertEquals("Ana", result.name());
    assertEquals("Perez", result.lastName());
    assertEquals("person@example.com", result.email());
  }
}
