package com.sa.elecciones.users.infrastructure.persistence;

import com.sa.elecciones.users.application.model.UserModel;
import com.sa.elecciones.users.domain.User;
import java.time.LocalDateTime;

final class UserMapper {
  private UserMapper() {}

  static UserEntity toEntity(User user) {
    UserEntity userEntity = new UserEntity();
    userEntity.setId(user.id());
    userEntity.setCui(user.cui());
    userEntity.setEmail(user.email());
    userEntity.setPassword(user.password());
    userEntity.setName(user.name());
    userEntity.setLastName(user.lastName());
    userEntity.setBirthDate(user.birthDate());
    userEntity.setCreatedAt(LocalDateTime.now());
    userEntity.setActive(true);
    userEntity.setRole(Role.valueOf(user.role().name()));
    return userEntity;
  }

  static User toDomain(UserEntity userEntity) {
    return new User(
        userEntity.getId(),
        userEntity.getCui(),
        userEntity.getEmail(),
        userEntity.getName(),
        userEntity.getLastName(),
        userEntity.getPassword(),
        userEntity.getBirthDate(),
        com.sa.elecciones.users.domain.UserRole.valueOf(userEntity.getRole().name()));
  }

  static UserModel toModel(UserEntity userEntity) {
    return new UserModel(
        userEntity.getId(),
        userEntity.getCui(),
        userEntity.isActive(),
        userEntity.getEmail(),
        userEntity.getBirthDate());
  }
}
