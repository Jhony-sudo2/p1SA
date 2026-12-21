package com.sa.elecciones.shared.configs;

import com.sa.elecciones.users.application.port.out.IPasswordHasher;
import com.sa.elecciones.users.application.port.out.IUserRepository;
import com.sa.elecciones.users.domain.User;
import com.sa.elecciones.users.domain.UserRole;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@EnableConfigurationProperties(BootstrapUsersProperties.class)
public class DataSeeder implements CommandLineRunner {
  private static final Logger LOGGER = LoggerFactory.getLogger(DataSeeder.class);

  private final BootstrapUsersProperties properties;
  private final IUserRepository userRepository;
  private final IPasswordHasher passwordHasher;

  public DataSeeder(
      BootstrapUsersProperties properties,
      IUserRepository userRepository,
      IPasswordHasher passwordHasher) {
    this.properties = properties;
    this.userRepository = userRepository;
    this.passwordHasher = passwordHasher;
  }

  @Override
  public void run(String... arguments) {
    if (!properties.isEnabled()) {
      return;
    }
    List<BootstrapUsersProperties.SeedUser> users = properties.getUsers();
    if (users.isEmpty()) {
      throw new IllegalStateException("Bootstrap users are enabled but no users are configured");
    }
    for (BootstrapUsersProperties.SeedUser seedUser : users) {
      seed(seedUser);
    }
    LOGGER.info("Initial administrator and reviewer accounts were checked");
  }

  private void seed(BootstrapUsersProperties.SeedUser seedUser) {
    validate(seedUser);
    UserRole role = parseRole(seedUser.getRole());
    Optional<User> existingByCui = userRepository.findByCui(seedUser.getCui());
    if (existingByCui.isPresent()) {
      User existingUser = existingByCui.get();
      if (!existingUser.email().equalsIgnoreCase(seedUser.getEmail())
          || existingUser.role() != role) {
        throw new IllegalStateException(
            "A bootstrap CUI already exists with a different email or role");
      }
      return;
    }
    if (userRepository.existsByEmail(seedUser.getEmail())) {
      throw new IllegalStateException("A bootstrap email is already assigned to another CUI");
    }

    User user = new User(
        null,
        seedUser.getCui(),
        seedUser.getEmail(),
        seedUser.getName(),
        seedUser.getLastName(),
        passwordHasher.hash(seedUser.getPassword()),
        LocalDate.parse(seedUser.getBirthDate()),
        role);
    userRepository.save(user);
  }

  private void validate(BootstrapUsersProperties.SeedUser seedUser) {
    if (seedUser == null
        || isBlank(seedUser.getRole())
        || isBlank(seedUser.getCui())
        || isBlank(seedUser.getEmail())
        || isBlank(seedUser.getPassword())
        || isBlank(seedUser.getName())
        || isBlank(seedUser.getLastName())
        || isBlank(seedUser.getBirthDate())) {
      throw new IllegalStateException(
          "Every enabled bootstrap user requires role, CUI, email, password, name, last name and birth date");
    }
    parseRole(seedUser.getRole());
    LocalDate.parse(seedUser.getBirthDate());
  }

  private UserRole parseRole(String role) {
    UserRole parsedRole;
    try {
      parsedRole = UserRole.valueOf(role.trim().toUpperCase());
    } catch (IllegalArgumentException exception) {
      throw new IllegalStateException("Bootstrap user role must be ADMIN or REVIEWER", exception);
    }
    if (parsedRole == UserRole.USER) {
      throw new IllegalStateException("Bootstrap accounts must use ADMIN or REVIEWER");
    }
    return parsedRole;
  }

  private boolean isBlank(String value) {
    return value == null || value.isBlank();
  }
}
