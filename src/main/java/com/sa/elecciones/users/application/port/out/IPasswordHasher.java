package com.sa.elecciones.users.application.port.out;

public interface IPasswordHasher {
  String hash(String rawPassword);

  boolean matches(String rawPassword, String hashedPassword);
}