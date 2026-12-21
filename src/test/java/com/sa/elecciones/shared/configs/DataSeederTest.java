package com.sa.elecciones.shared.configs;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sa.elecciones.users.application.port.out.IPasswordHasher;
import com.sa.elecciones.users.application.port.out.IUserRepository;
import com.sa.elecciones.users.domain.User;
import com.sa.elecciones.users.domain.UserRole;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class DataSeederTest {
  @Mock private IUserRepository userRepository;
  @Mock private IPasswordHasher passwordHasher;

  @Test
  void doesNothingWhenInitialUserSeedingIsDisabled() throws Exception {
    BootstrapUsersProperties properties = new BootstrapUsersProperties();
    DataSeeder seeder = new DataSeeder(properties, userRepository, passwordHasher);

    seeder.run();

    verify(userRepository, never()).save(any(User.class));
  }

  @Test
  void savesConfiguredAdministratorWithHashedPasswordAndRole() throws Exception {
    BootstrapUsersProperties properties = propertiesWithAdministrator();
    when(userRepository.findByCui("1111111111111")).thenReturn(Optional.empty());
    when(userRepository.existsByEmail("admin@example.test")).thenReturn(false);
    when(passwordHasher.hash("Admin-Password-123")).thenReturn("bcrypt-hash");

    DataSeeder seeder = new DataSeeder(properties, userRepository, passwordHasher);
    seeder.run();

    ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
    verify(userRepository).save(userCaptor.capture());
    assertEquals(UserRole.ADMIN, userCaptor.getValue().role());
    assertEquals("bcrypt-hash", userCaptor.getValue().password());
    assertEquals("admin@example.test", userCaptor.getValue().email());
  }

  @Test
  void rejectsIncompleteEnabledSeedInsteadOfCreatingPartialAccount() {
    BootstrapUsersProperties properties = new BootstrapUsersProperties();
    properties.setEnabled(true);
    properties.setUsers(List.of(new BootstrapUsersProperties.SeedUser()));
    DataSeeder seeder = new DataSeeder(properties, userRepository, passwordHasher);

    assertThrows(IllegalStateException.class, seeder::run);

    verify(userRepository, never()).save(any(User.class));
  }

  private BootstrapUsersProperties propertiesWithAdministrator() {
    BootstrapUsersProperties.SeedUser seedUser = new BootstrapUsersProperties.SeedUser();
    seedUser.setRole("ADMIN");
    seedUser.setCui("1111111111111");
    seedUser.setEmail("admin@example.test");
    seedUser.setPassword("Admin-Password-123");
    seedUser.setName("Admin");
    seedUser.setLastName("Demo");
    seedUser.setBirthDate("1980-01-01");

    BootstrapUsersProperties properties = new BootstrapUsersProperties();
    properties.setEnabled(true);
    properties.setUsers(List.of(seedUser));
    return properties;
  }
}
