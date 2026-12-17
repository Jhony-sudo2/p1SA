package com.sa.elecciones.users.features.register.application;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.sa.elecciones.users.application.exception.CuiAlreadyExistsException;
import com.sa.elecciones.users.application.exception.EmailAlreadyExistsException;
import com.sa.elecciones.users.application.port.out.IUserRepository;
import com.sa.elecciones.users.domain.User;

@Service
public class UserRegisterUseCase {
    private final IUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    public UserRegisterUseCase(IUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserRegisterResult handle(UserRegisterCommand command) {
        boolean cuiExists = userRepository.existsByCui(command.cui());
        if (cuiExists) {
            throw new CuiAlreadyExistsException(command.cui());
        }
        boolean emailExists = userRepository.existsByEmail(command.email());
        if (emailExists) {
            throw new EmailAlreadyExistsException(command.email());
        }
        String encodedPassword = passwordEncoder.encode(command.password());
        User user = new User(
                null,
                command.cui(),
                command.email(),
                command.firstName(),
                command.lastName(),
                encodedPassword
        );
        User savedUser = userRepository.save(user);
        return new UserRegisterResult(
                savedUser.id(),
                savedUser.cui(),
                savedUser.email(),
                savedUser.name(),
                savedUser.lastName()
        );
    }
}
 