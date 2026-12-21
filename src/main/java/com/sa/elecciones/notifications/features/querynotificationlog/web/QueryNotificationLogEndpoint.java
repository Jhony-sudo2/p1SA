package com.sa.elecciones.notifications.features.querynotificationlog.web;

import com.sa.elecciones.notifications.application.model.NotificationStatus;
import com.sa.elecciones.notifications.features.querynotificationlog.application.QueryNotificationLogUseCase;
import com.sa.elecciones.shared.decorators.RequireRole;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class QueryNotificationLogEndpoint {
  private final QueryNotificationLogUseCase useCase;

  public QueryNotificationLogEndpoint(QueryNotificationLogUseCase useCase) {
    this.useCase = useCase;
  }

  @GetMapping("/v1/notifications")
  @RequireRole({"ROLE_ADMIN"})
  @Operation(
      summary = "Consultar registro de notificaciones",
      description = "Permite filtrar por estado y correo destinatario.",
      security = @SecurityRequirement(name = "bearerAuth"))
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Registro consultado"),
      @ApiResponse(responseCode = "401", description = "Token ausente o inválido"),
      @ApiResponse(responseCode = "403", description = "Se requiere rol administrador")
  })
  public QueryNotificationLogResponse handle(
      @RequestParam(required = false) NotificationStatus status,
      @RequestParam(required = false) String recipientEmail,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    QueryNotificationLogRequest request =
        new QueryNotificationLogRequest(status, recipientEmail, page, size);
    return Mapper.toResponse(useCase.execute(Mapper.toQuery(request)));
  }
}
