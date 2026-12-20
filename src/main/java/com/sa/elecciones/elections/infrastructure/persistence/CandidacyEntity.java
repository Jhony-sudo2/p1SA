package com.sa.elecciones.elections.infrastructure.persistence;

import com.sa.elecciones.elections.domain.PoliticalState;
import com.sa.elecciones.elections.domain.PublicOffice;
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
@Table(name = "candidacy")
@Getter
@Setter
@NoArgsConstructor
public class CandidacyEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "election_id", nullable = false)
  private ElectionEntity election;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "political_party_id", nullable = false)
  private PoliticalPartyEntity politicalParty;

  @Column(name = "created_by_user_id", nullable = false)
  private Long createdByUserId;

  @Column(name = "candidate_cui", nullable = false, length = 20)
  private String candidateCui;

  @Enumerated(EnumType.STRING)
  @Column(name = "public_office", nullable = false, length = 20)
  private PublicOffice publicOffice;

  @Column(name = "municipality_code", length = 10)
  private String municipalityCode;

  @Column(name = "photo_file_id", nullable = false, length = 255)
  private String photoFileId;

  @Column(name = "legal_document_file_id", nullable = false, length = 255)
  private String legalDocumentFileId;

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
