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
@Table(name = "electoral_table", uniqueConstraints = {
    @UniqueConstraint(name = "uq_table_station_code", columnNames = {"polling_station_id", "code"})
})
@Getter
@Setter
@NoArgsConstructor
public class ElectoralTableEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "polling_station_id", nullable = false)
  private PollingStationEntity pollingStation;

  @Column(nullable = false, length = 30)
  private String code;

  @Column(nullable = false)
  private Integer capacity;

  @Column(name = "created_at", nullable = false)
  private OffsetDateTime createdAt;

  @Column(name = "updated_at")
  private OffsetDateTime updatedAt;
}
