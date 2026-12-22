package com.sa.elecciones.elections.infrastructure.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ElectoralTableRepository extends JpaRepository<ElectoralTableEntity, Long> {
  List<ElectoralTableEntity> findByPollingStation_IdOrderByCodeAsc(Long stationId);

  List<ElectoralTableEntity> findByPollingStation_Election_IdOrderByIdAsc(Long electionId);

  @Query("select count(t) > 0 from ElectoralTableEntity t where t.pollingStation.id = :stationId "
      + "and t.code = :code and (:excludingId is null or t.id <> :excludingId)")
  boolean existsByStationAndCode(@Param("stationId") Long stationId, @Param("code") String code,
      @Param("excludingId") Long excludingId);

  boolean existsByPollingStation_Id(Long stationId);
  List<ElectoralTableEntity> findByPollingStation_Election_IdAndPollingStation_MunicipalityCodeAndCapacityGreaterThanOrderByIdAsc(
      Long electionId, String municipalityCode, Integer capacity);

  @Modifying(clearAutomatically = true, flushAutomatically = true)
  @Query(
      value = "UPDATE elections.electoral_table AS et SET capacity = et.capacity - 1 "
          + "FROM elections.polling_station AS station "
          + "WHERE et.polling_station_id = station.id "
          + "AND et.id = :electoralTableId "
          + "AND station.election_id = :electionId "
          + "AND et.capacity > 0",
      nativeQuery = true)
  int reserveAvailableSeat(
      @Param("electionId") Long electionId,
      @Param("electoralTableId") Long electoralTableId);
}
