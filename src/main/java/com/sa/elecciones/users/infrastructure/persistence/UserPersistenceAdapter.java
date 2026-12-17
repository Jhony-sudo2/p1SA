package com.sa.elecciones.users.infrastructure.persistence;

import com.sa.elecciones.users.application.port.out.IUserRepository;
import com.sa.elecciones.users.domain.User;

public class UserPersistenceAdapter implements IUserRepository {
    private final UserRepository userRepository;
    public UserPersistenceAdapter(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    @Override
    public User save(User user) {
        return UserMapper.toDomain(userRepository.save(UserMapper.toEntity(user)));
    }

    @Override
    public boolean existsByCui(String cui) {
        return userRepository.existsByCui(cui);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
    
}
