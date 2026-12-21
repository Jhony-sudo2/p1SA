package com.sa.elecciones.users.infrastructure.persistence;

import com.sa.elecciones.users.application.api.IUserLookUp;
import com.sa.elecciones.users.application.model.UserModel;
import com.sa.elecciones.users.application.port.out.IUserRepository;
import com.sa.elecciones.users.domain.User;
import com.sa.elecciones.users.features.getprofile.application.port.out.IGerProfileRepository;

import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class UserPersistenceAdapter implements IUserRepository,IGerProfileRepository,IUserLookUp {
  private final UserRepository userRepository;

  public UserPersistenceAdapter(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Override
  public User save(User user) {
    return UserMapper.toDomain(userRepository.save(UserMapper.toEntity(user)));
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

  @Override
  public User getProfile(Long userId) {
    return userRepository.findById(userId).map(UserMapper::toDomain).orElseThrow(() -> new RuntimeException("User not found"));
  }

  @Override
  public boolean existsById(Long id) {
    return userRepository.existsById(id);
  }

  @Override
  public Optional<String> findEmailById(Long id) {
    return userRepository.findById(id).map(UserEntity::getEmail);
  }

  @Override
  public Optional<UserModel> findById(Long id) {
    return userRepository.findById(id).map(userEntity -> new UserModel(
        userEntity.getId(),
        userEntity.getCui(),
        userEntity.isActive(),
        userEntity.getEmail(),
        userEntity.getBirthDate()
    ));
  }
}
