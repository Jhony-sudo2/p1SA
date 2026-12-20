package com.sa.elecciones.votaciones.infrastructure.persistence;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "election_result",
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uq_result_election_office_scope",
          columnNames = {"election_id", "public_office", "scope", "scope_code"})
    })
@Getter
@Setter
@NoArgsConstructor
public class ElectionResultJpaEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "election_id", nullable = false)
  private Long electionId;

  @Column(name = "public_office", nullable = false, length = 20)
  private String publicOffice;

  @Column(nullable = false, length = 20)
  private String scope;

  @Column(name = "scope_code", nullable = false, length = 10)
  private String scopeCode;

  @Column(name = "blank_votes", nullable = false)
  private Long blankVotes;

  @Column(name = "blank_percentage", nullable = false, precision = 5, scale = 2)
  private BigDecimal blankPercentage;

  @Column(name = "total_votes", nullable = false)
  private Long totalVotes;

  @Column(name = "publication_state", nullable = false, length = 20)
  private String publicationState;

  @Column(name = "calculated_at", nullable = false)
  private OffsetDateTime calculatedAt;

  @Column(name = "published_at")
  private OffsetDateTime publishedAt;

  @OneToMany(mappedBy = "electionResult", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
  private List<ElectionResultDetailJpaEntity> details = new ArrayList<>();

  public void addDetail(ElectionResultDetailJpaEntity detail) {
    details.add(detail);
    detail.setElectionResult(this);
  }
}
