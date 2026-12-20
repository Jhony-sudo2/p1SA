package com.sa.elecciones.votaciones.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "ballot_selection",
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uq_ballot_selection_office", columnNames = {"ballot_id", "public_office"})
    })
@Getter
@Setter
@NoArgsConstructor
public class BallotSelectionJpaEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "ballot_id", nullable = false)
  private BallotJpaEntity ballot;

  @Column(name = "public_office", nullable = false, length = 20)
  private String publicOffice;

  @Column(name = "candidacy_id")
  private Long candidacyId;

  @Column(name = "is_blank", nullable = false)
  private boolean blank;
}
