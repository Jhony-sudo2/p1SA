package com.sa.elecciones.users;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sa.elecciones.integrations.renap.api.Citizen;
import com.sa.elecciones.integrations.renap.api.IRenap;
import com.sa.elecciones.users.application.exception.CuiAlreadyExistsException;
import com.sa.elecciones.users.application.exception.CuiDisabledException;
import com.sa.elecciones.users.application.exception.EmailAlreadyExistsException;
import com.sa.elecciones.users.application.port.out.IPasswordHasher;
import com.sa.elecciones.users.application.port.out.IUserRepository;
import com.sa.elecciones.users.domain.User;
import com.sa.elecciones.users.features.register.application.UserRegisterCommand;
import com.sa.elecciones.users.features.register.application.UserRegisterResult;
import com.sa.elecciones.users.features.register.application.UserRegisterUseCase;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserRegisterUseCaseTest {
  private static final String CUI = "1234567890123";
  private static final String EMAIL = "person@example.com";
  private static final LocalDate BIRTH_DATE = LocalDate.of(1990, 1, 1);

  @Mock private IUserRepository userRepository;
  @Mock private IPasswordHasher passwordHasher;
  @Mock private IRenap renapService;
  @InjectMocks private UserRegisterUseCase useCase;

  @Test
  void registersCitizenUsingRenapNamesAndEncodedPassword() {
    UserRegisterCommand command = new UserRegisterCommand(CUI, EMAIL, "secret");
    Citizen citizen = new Citizen(CUI, "Ana Maria", "Perez Lopez", LocalDate.of(1990, 1, 1),
        "01", "0101", true, OffsetDateTime.parse("2026-12-01T10:00:00-06:00"));
    when(userRepository.existsByCui(CUI)).thenReturn(false);
    when(userRepository.existsByEmail(EMAIL)).thenReturn(false);
    when(renapService.findCitizenByCui(CUI)).thenReturn(Optional.of(citizen));
    when(passwordHasher.hash("secret")).thenReturn("hashed-secret");
    when(userRepository.save(new User(null, CUI, EMAIL, "Ana Maria", "Perez Lopez", "hashed-secret", BIRTH_DATE)))
        .thenReturn(new User(12L, CUI, EMAIL, "Ana Maria", "Perez Lopez", "hashed-secret", BIRTH_DATE));

    UserRegisterResult result = useCase.handle(command);

    assertEquals(12L, result.id());
    assertEquals(CUI, result.cui());
    assertEquals(EMAIL, result.email());
    assertEquals("Ana Maria", result.firstName());
    assertEquals("Perez Lopez", result.lastName());
    verify(passwordHasher).hash("secret");
  }

  @Test
  void rejectsDuplicateCuiBeforeCheckingEmailOrRenap() {
    when(userRepository.existsByCui(CUI)).thenReturn(true);
    assertThrows(CuiAlreadyExistsException.class,
        () -> useCase.handle(new UserRegisterCommand(CUI, EMAIL, "secret")));
    verify(userRepository, never()).existsByEmail(EMAIL);
    verify(renapService, never()).findCitizenByCui(CUI);
  }

  @Test
  void rejectsDuplicateEmailBeforeCallingRenap() {
    when(userRepository.existsByCui(CUI)).thenReturn(false);
    when(userRepository.existsByEmail(EMAIL)).thenReturn(true);
    assertThrows(EmailAlreadyExistsException.class,
        () -> useCase.handle(new UserRegisterCommand(CUI, EMAIL, "secret")));
    verify(renapService, never()).findCitizenByCui(CUI);
  }

  @Test
  void rejectsCitizenMissingFromRenapOrDisabled() {
    when(userRepository.existsByCui(CUI)).thenReturn(false);
    when(userRepository.existsByEmail(EMAIL)).thenReturn(false);
    when(renapService.findCitizenByCui(CUI)).thenReturn(Optional.empty());
    assertThrows(IllegalArgumentException.class,
        () -> useCase.handle(new UserRegisterCommand(CUI, EMAIL, "secret")));

    Citizen disabledCitizen = new Citizen(CUI, "Ana", "Perez", LocalDate.of(1990, 1, 1),
        "01", "0101", false, OffsetDateTime.parse("2026-12-01T10:00:00-06:00"));
    when(renapService.findCitizenByCui(CUI)).thenReturn(Optional.of(disabledCitizen));
    assertThrows(CuiDisabledException.class,
        () -> useCase.handle(new UserRegisterCommand(CUI, EMAIL, "secret")));
    verify(passwordHasher, never()).hash("secret");
    verify(userRepository, never()).save(org.mockito.ArgumentMatchers.any(User.class));
  }
}
