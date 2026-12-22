package com.sa.elecciones.votaciones.infrastructure.persistence;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "ballot")
@Getter
@Setter
@NoArgsConstructor
public class BallotJpaEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "ballot_token", nullable = false, unique = true, updatable = false, length = 36)
  private String ballotToken;

  @Column(name = "election_id", nullable = false)
  private Long electionId;

  @Column(name = "municipality_code", nullable = false, length = 10)
  private String municipalityCode;

  @Column(name = "created_at", nullable = false, updatable = false)
  private OffsetDateTime createdAt;

  @OneToMany(mappedBy = "ballot", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
  private List<BallotSelectionJpaEntity> selections = new ArrayList<>();

  public void addSelection(BallotSelectionJpaEntity selection) {
    selections.add(selection);
    selection.setBallot(this);
  }

  @PrePersist
  void initializePersistenceFields() {
    if (ballotToken == null) {
      ballotToken = UUID.randomUUID().toString();
    }
    if (createdAt == null) {
      // Only the date is kept: an exact timestamp would order ballots like voter_participation.
      createdAt = OffsetDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.DAYS);
    }
  }
}
