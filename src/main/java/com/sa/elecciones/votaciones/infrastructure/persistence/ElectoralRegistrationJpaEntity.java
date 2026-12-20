package com.sa.elecciones.votaciones.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "electoral_registration",
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uq_registration_election_user", columnNames = {"election_id", "user_id"})
    })
@Getter
@Setter
@NoArgsConstructor
public class ElectoralRegistrationJpaEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "election_id", nullable = false)
  private Long electionId;

  @Column(name = "user_id", nullable = false)
  private Long userId;

  @Column(name = "electoral_table_id", nullable = false)
  private Long electoralTableId;

  @Column(name = "department_code", nullable = false, length = 10)
  private String departmentCode;

  @Column(name = "municipality_code", nullable = false, length = 10)
  private String municipalityCode;

  @Column(name = "enabled_at_registration", nullable = false)
  private boolean enabledAtRegistration;

  @Column(name = "registered_at", nullable = false)
  private OffsetDateTime registeredAt;
}
