package com.sa.elecciones.elections.infrastructure.persistence;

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
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "polling_station", uniqueConstraints = {
    @UniqueConstraint(name = "uq_station_election_code", columnNames = {"election_id", "code"})
})
@Getter
@Setter
@NoArgsConstructor
public class PollingStationEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "election_id", nullable = false)
  private ElectionEntity election;

  @Column(nullable = false, length = 30)
  private String code;

  @Column(nullable = false, length = 150)
  private String name;

  @Column(nullable = false, length = 255)
  private String address;

  @Column(name = "department_code", nullable = false, length = 10)
  private String departmentCode;

  @Column(name = "municipality_code", nullable = false, length = 10)
  private String municipalityCode;

  @Column(name = "created_at", nullable = false)
  private OffsetDateTime createdAt;

  @Column(name = "updated_at")
  private OffsetDateTime updatedAt;
}
