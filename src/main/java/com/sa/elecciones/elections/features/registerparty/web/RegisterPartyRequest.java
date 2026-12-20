package com.sa.elecciones.elections.features.registerparty.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;
import org.springframework.web.multipart.MultipartFile;

public record RegisterPartyRequest(
    @Schema(description = "Nombre oficial del partido", example = "Partido Democrático")
    @NotBlank @Size(max = 100) String name,
    @Schema(description = "Siglas del partido", example = "PD")
    @NotBlank @Size(max = 10) String acronym,
    @Schema(description = "Teléfono del representante; exactamente 8 dígitos", example = "55551234")
    @NotBlank @Pattern(regexp = "\\d{8}") String phone,
    @Schema(description = "Logotipo del partido (imagen multipart)", type = "string", format = "binary")
    @NotNull MultipartFile logo,
    @Schema(description = "Documentación legal en PDF (multipart)", type = "string", format = "binary")
    @NotNull MultipartFile documentation,
    @Schema(description = "Fecha y hora simulada para evaluar el plazo de inscripción", example = "2027-01-10T12:00:00-06:00")
    @NotNull OffsetDateTime evaluationDate) {}
