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
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "election_result_detail",
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uq_result_detail_candidacy",
          columnNames = {"election_result_id", "candidacy_id"})
    })
@Getter
@Setter
@NoArgsConstructor
public class ElectionResultDetailJpaEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "election_result_id", nullable = false)
  private ElectionResultJpaEntity electionResult;

  @Column(name = "candidacy_id", nullable = false)
  private Long candidacyId;

  @Column(nullable = false)
  private Long votes;

  @Column(nullable = false, precision = 5, scale = 2)
  private BigDecimal percentage;
}
