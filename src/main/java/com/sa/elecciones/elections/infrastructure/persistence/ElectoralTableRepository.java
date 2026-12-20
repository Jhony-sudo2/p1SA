package com.sa.elecciones.elections.infrastructure.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ElectoralTableRepository extends JpaRepository<ElectoralTableEntity, Long> {
  List<ElectoralTableEntity> findByPollingStation_IdOrderByCodeAsc(Long stationId);

  @Query("select count(t) > 0 from ElectoralTableEntity t where t.pollingStation.id = :stationId "
      + "and t.code = :code and (:excludingId is null or t.id <> :excludingId)")
  boolean existsByStationAndCode(@Param("stationId") Long stationId, @Param("code") String code,
      @Param("excludingId") Long excludingId);

  boolean existsByPollingStation_Id(Long stationId);
}
