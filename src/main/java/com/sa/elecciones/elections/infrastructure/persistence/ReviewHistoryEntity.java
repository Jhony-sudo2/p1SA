package com.sa.elecciones.elections.infrastructure.persistence;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "review_history")
@Data
@NoArgsConstructor
public class ReviewHistoryEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "political_party_id", nullable = false)
    private PoliticalPartyEntity politicalParty;
    @ManyToOne
    @JoinColumn(name = "candidacy_id", nullable = false)
    private CandidacyEntity candidacy;
    @Enumerated(EnumType.STRING)
    @Column(name = "previous_state", nullable = false)
    private ElectionState previousState;
    @Enumerated(EnumType.STRING)
    @Column(name = "new_state", nullable = false)
    private ElectionState newState;
    @Column(name = "reason", nullable = false)
    private String reason;
    @Column(name = "reviewed_by", nullable = false)
    private Long reviewedBy;
    @Column(name = "reviewed_at", nullable = false)
    private LocalDateTime reviewedAt;
    
}
