package com.sa.elecciones.users.features.register.application;

import com.sa.elecciones.integrations.renap.api.Citizen;
import com.sa.elecciones.integrations.renap.api.IRenap;
import com.sa.elecciones.users.application.exception.CuiAlreadyExistsException;
import com.sa.elecciones.users.application.exception.CuiDisabledException;
import com.sa.elecciones.users.application.exception.EmailAlreadyExistsException;
import com.sa.elecciones.users.application.port.out.IPasswordHasher;
import com.sa.elecciones.users.application.port.out.IUserRepository;
import com.sa.elecciones.users.domain.User;
import org.springframework.stereotype.Service;

@Service
public class UserRegisterUseCase {
  private final IUserRepository userRepository;
  private final IPasswordHasher passwordHasher;
  private final IRenap renapService;

  public UserRegisterUseCase(IUserRepository userRepository, IPasswordHasher passwordHasher, IRenap renapService) {
    this.userRepository = userRepository;
    this.passwordHasher = passwordHasher;
    this.renapService = renapService;
  }

  public UserRegisterResult handle(UserRegisterCommand command) {
    if (userRepository.existsByCui(command.cui())) {
      throw new CuiAlreadyExistsException(command.cui());
    }
    if (userRepository.existsByEmail(command.email())) {
      throw new EmailAlreadyExistsException(command.email());
    }
    Citizen citizen = renapService.findCitizenByCui(command.cui())
        .orElseThrow(() -> new IllegalArgumentException("Citizen not found in RENAP"));
    if (!citizen.enabled()) {
      throw new CuiDisabledException(command.cui());
    }
    String encodedPassword = passwordHasher.hash(command.password());
    User user =
        new User(
            null,
            command.cui(),
            command.email(),
            citizen.firstNames(),
            citizen.lastNames(),
            encodedPassword,
            citizen.birthDate());
    User savedUser = userRepository.save(user);
    return new UserRegisterResult(
        savedUser.id(),
        savedUser.cui(),
        savedUser.email(),
        savedUser.name(),
        savedUser.lastName());
  }
}