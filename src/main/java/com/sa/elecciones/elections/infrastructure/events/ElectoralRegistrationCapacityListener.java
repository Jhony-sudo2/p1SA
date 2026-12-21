package com.sa.elecciones.elections.infrastructure.events;

import com.sa.elecciones.elections.application.api.IElection;
import com.sa.elecciones.votaciones.application.api.ElectoralRegistrationCreatedEvent;
import com.sa.elecciones.votaciones.application.api.ElectoralTableCapacityUnavailableException;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class ElectoralRegistrationCapacityListener {
  private final IElection election;

  public ElectoralRegistrationCapacityListener(IElection election) {
    this.election = election;
  }

  @EventListener
  public void reserveSeat(ElectoralRegistrationCreatedEvent event) {
    // This must stay synchronous so the capacity update joins the registration transaction.
    boolean seatReserved =
        election.reserveAvailableSeat(event.electionId(), event.electoralTableId());
    if (!seatReserved) {
      throw new ElectoralTableCapacityUnavailableException(event.electoralTableId());
    }
  }
}
