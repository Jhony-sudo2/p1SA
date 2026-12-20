package com.sa.elecciones.elections.infrastructure.persistence;

import com.sa.elecciones.elections.domain.ElectionState;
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
@Table(name = "election_change")
@Getter
@Setter
@NoArgsConstructor
public class ElectionChangeEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "election_id", nullable = false)
  private ElectionEntity election;

  @Enumerated(EnumType.STRING)
  @Column(name = "previous_state", nullable = false, length = 20)
  private ElectionState previousState;

  @Enumerated(EnumType.STRING)
  @Column(name = "new_state", nullable = false, length = 20)
  private ElectionState newState;

  @Column(name = "changed_at", nullable = false)
  private OffsetDateTime changedAt;

  @Column(name = "changed_by_user_id", nullable = false)
  private Long changedByUserId;
}
