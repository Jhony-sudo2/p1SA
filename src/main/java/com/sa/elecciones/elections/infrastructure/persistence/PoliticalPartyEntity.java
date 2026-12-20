package com.sa.elecciones.elections.infrastructure.persistence;

import com.sa.elecciones.elections.domain.PoliticalState;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "political_party")
@Getter
@Setter
@NoArgsConstructor
public class PoliticalPartyEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, length = 50)
  private String code;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "election_id", nullable = false)
  private ElectionEntity election;

  @Column(name = "created_by_user_id", nullable = false)
  private Long createdByUserId;

  @Column(nullable = false, length = 100)
  private String name;

  @Column(nullable = false, length = 10)
  private String acronym;

  @Column(name = "logo_file_id", nullable = false, length = 255)
  private String logoFileId;

  @Column(name = "documentation_file_id", nullable = false, length = 255)
  private String documentationFileId;

  @Column(nullable = false, length = 8)
  private String phone;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private PoliticalState state;

  @Column(name = "created_at", nullable = false)
  private OffsetDateTime createdAt;

  @Column(name = "updated_at")
  private OffsetDateTime updatedAt;

  @Version
  private Long version;
}
