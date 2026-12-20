package com.sa.elecciones.elections.features.registercandidacy.web;

import com.sa.elecciones.elections.domain.PublicOffice;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;
import org.springframework.web.multipart.MultipartFile;

public record RegisterCandidacyRequest(
    @Schema(description = "CUI de 13 dígitos del candidato", example = "1234567890101")
    @NotBlank @Pattern(regexp = "\\d{13}") String candidateCui,
    @Schema(description = "Cargo por el que participa", example = "ALCALDIA")
    @NotNull PublicOffice publicOffice,
    @Schema(description = "Código de municipio requerido para ALCALDIA", example = "0101")
    String municipalityCode,
    @Schema(description = "Fotografía del candidato (imagen multipart)", type = "string", format = "binary")
    @NotNull MultipartFile photo,
    @Schema(description = "Documento legal en PDF (multipart)", type = "string", format = "binary")
    @NotNull MultipartFile legalDocument,
    @Schema(description = "Fecha y hora simulada para evaluar el plazo de inscripción", example = "2027-02-10T12:00:00-06:00")
    @NotNull OffsetDateTime evaluationDate) {}
