package com.sa.elecciones.users.infrastructure.persistence;

import com.sa.elecciones.users.domain.User;

final class UserMapper {
    private UserMapper() {
    }

    static UserEntity toEntity(User user) {
        UserEntity userEntity = new UserEntity();
        userEntity.setId(user.id());
        userEntity.setCui(user.cui());
        userEntity.setEmail(user.email());
        userEntity.setPassword(user.password());
        userEntity.setName(user.name());
        userEntity.setLastName(user.lastName());
        return userEntity;
    }

    static User toDomain(UserEntity userEntity) {
        return new User(
                userEntity.getId(),
                userEntity.getCui(),
                userEntity.getEmail(),
                userEntity.getPassword(),
                userEntity.getName(),
                userEntity.getLastName()
        );
    }
    
}
