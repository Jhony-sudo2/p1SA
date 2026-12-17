package com.sa.elecciones.users.infrastructure.persistence;

import com.sa.elecciones.users.application.port.out.IUserRepository;
import com.sa.elecciones.users.domain.User;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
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
  public Optional<User> findById(String id) {
    return userRepository.findById(Long.valueOf(id)).map(UserMapper::toDomain);
  }

  @Override
  public Optional<User> findByCui(String cui) {
    return userRepository.findByCui(cui).map(UserMapper::toDomain);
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