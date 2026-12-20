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
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "review_history")
@Getter
@Setter
@NoArgsConstructor
public class ReviewHistoryEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "political_party_id")
  private PoliticalPartyEntity politicalParty;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "candidacy_id")
  private CandidacyEntity candidacy;

  @Enumerated(EnumType.STRING)
  @Column(name = "previous_state", nullable = false, length = 20)
  private PoliticalState previousState;

  @Enumerated(EnumType.STRING)
  @Column(name = "new_state", nullable = false, length = 20)
  private PoliticalState newState;

  @Column(columnDefinition = "text")
  private String reason;

  @Column(name = "reviewed_by_user_id", nullable = false)
  private Long reviewedByUserId;

  @Column(name = "reviewed_at", nullable = false)
  private OffsetDateTime reviewedAt;
}
