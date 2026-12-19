package com.sa.elecciones.territories.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "department")
@Data
@NoArgsConstructor
public class DepartmentEntity {
  @Id
  private String code;

  @Column(nullable = false)
  private String name;
}