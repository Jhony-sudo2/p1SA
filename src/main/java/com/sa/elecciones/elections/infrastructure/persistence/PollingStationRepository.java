package com.sa.elecciones.elections.infrastructure.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PollingStationRepository extends JpaRepository<PollingStationEntity, Long> {
  List<PollingStationEntity> findByElection_CodeOrderByCodeAsc(String electionCode);

  List<PollingStationEntity> findByElection_IdOrderByCodeAsc(Long electionId);

  List<PollingStationEntity> findByElection_IdAndMunicipalityCode(Long electionId, String municipalityCode);

  @Query("select count(s) > 0 from PollingStationEntity s where s.election.id = :electionId "
      + "and s.code = :code and (:excludingId is null or s.id <> :excludingId)")
  boolean existsByElectionAndCode(@Param("electionId") Long electionId, @Param("code") String code,
      @Param("excludingId") Long excludingId);

  boolean existsByElection_IdAndMunicipalityCode(Long electionId, String municipalityCode);

  @Query("select count(s) > 0 from PollingStationEntity s where s.election.id = :electionId "
      + "and s.municipalityCode = :municipalityCode and s.id <> :excludingId")
  boolean existsOtherByMunicipality(@Param("electionId") Long electionId,
      @Param("municipalityCode") String municipalityCode, @Param("excludingId") Long excludingId);
}
