package com.sa.elecciones.shared.configs;

import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.bootstrap")
public class BootstrapUsersProperties {
  private boolean enabled;
  private List<SeedUser> users = new ArrayList<>();

  public boolean isEnabled() {
    return enabled;
  }

  public void setEnabled(boolean enabled) {
    this.enabled = enabled;
  }

  public List<SeedUser> getUsers() {
    return users;
  }

  public void setUsers(List<SeedUser> users) {
    this.users = users == null ? new ArrayList<>() : new ArrayList<>(users);
  }

  public static class SeedUser {
    private String role;
    private String cui;
    private String email;
    private String password;
    private String name;
    private String lastName;
    private String birthDate;

    public String getRole() {
      return role;
    }

    public void setRole(String role) {
      this.role = role;
    }

    public String getCui() {
      return cui;
    }

    public void setCui(String cui) {
      this.cui = cui;
    }

    public String getEmail() {
      return email;
    }

    public void setEmail(String email) {
      this.email = email;
    }

    public String getPassword() {
      return password;
    }

    public void setPassword(String password) {
      this.password = password;
    }

    public String getName() {
      return name;
    }

    public void setName(String name) {
      this.name = name;
    }

    public String getLastName() {
      return lastName;
    }

    public void setLastName(String lastName) {
      this.lastName = lastName;
    }

    public String getBirthDate() {
      return birthDate;
    }

    public void setBirthDate(String birthDate) {
      this.birthDate = birthDate;
    }
  }
}
