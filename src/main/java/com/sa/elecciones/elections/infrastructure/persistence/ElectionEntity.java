package com.sa.elecciones.elections.infrastructure.persistence;

import com.sa.elecciones.elections.domain.ElectionState;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "elections")
@Getter
@Setter
@NoArgsConstructor
public class ElectionEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, length = 50)
  private String code;

  @Column(nullable = false, length = 150)
  private String name;

  @Column(name = "party_registration_deadline", nullable = false)
  private OffsetDateTime partyRegistrationDeadline;

  @Column(name = "candidacy_registration_deadline", nullable = false)
  private OffsetDateTime candidacyRegistrationDeadline;

  @Column(name = "voter_registration_deadline", nullable = false)
  private OffsetDateTime voterRegistrationDeadline;

  @Column(name = "start_date", nullable = false)
  private OffsetDateTime startDate;

  @Column(name = "end_date", nullable = false)
  private OffsetDateTime endDate;

  @Column(name = "created_at", nullable = false)
  private OffsetDateTime createdAt;

  @Column(name = "updated_at")
  private OffsetDateTime updatedAt;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private ElectionState state;

  @Version
  private Long version;
}
