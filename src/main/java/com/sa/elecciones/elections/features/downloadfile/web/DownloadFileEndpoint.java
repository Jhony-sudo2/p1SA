package com.sa.elecciones.elections.features.downloadfile.web;

import com.sa.elecciones.elections.application.model.StoredFileData;
import com.sa.elecciones.elections.features.downloadfile.application.DownloadFileResult;
import com.sa.elecciones.elections.features.downloadfile.application.DownloadFileUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DownloadFileEndpoint {
  private final DownloadFileUseCase useCase;

  public DownloadFileEndpoint(DownloadFileUseCase useCase) {
    this.useCase = useCase;
  }

  @GetMapping("/files")
  @Operation(summary = "Descargar archivo público aprobado")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Archivo público descargado"),
      @ApiResponse(responseCode = "404", description = "Archivo público no encontrado")
  })
  public ResponseEntity<byte[]> downloadPublic(@RequestParam String fileId) {
    DownloadFileRequest request = new DownloadFileRequest(fileId);
    DownloadFileResult result = useCase.execute(Mapper.toQuery(request, null, List.of(), true));
    return response(result.file(), false);
  }

  @GetMapping("/v1/files")
  @Operation(
      summary = "Descargar documento privado de un trámite",
      description = "El representante accede a sus propios documentos; revisores y administradores pueden acceder a todos.",
      security = @SecurityRequirement(name = "bearerAuth"))
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Documento autorizado descargado"),
      @ApiResponse(responseCode = "401", description = "Token ausente o inválido"),
      @ApiResponse(responseCode = "403", description = "El usuario no tiene acceso al documento"),
      @ApiResponse(responseCode = "404", description = "Documento no encontrado")
  })
  public ResponseEntity<byte[]> downloadPrivate(
      @RequestParam String fileId,
      @Parameter(hidden = true) @RequestAttribute("userId") Long userId,
      @Parameter(hidden = true) @RequestAttribute("roles") List<String> roles) {
    DownloadFileRequest request = new DownloadFileRequest(fileId);
    DownloadFileResult result = useCase.execute(Mapper.toQuery(request, userId, roles, false));
    return response(result.file(), true);
  }

  private ResponseEntity<byte[]> response(StoredFileData file, boolean attachment) {
    ContentDisposition disposition = attachment
        ? ContentDisposition.attachment().filename(file.fileName(), StandardCharsets.UTF_8).build()
        : ContentDisposition.inline().filename(file.fileName(), StandardCharsets.UTF_8).build();
    return ResponseEntity.ok()
        .contentType(MediaType.parseMediaType(file.contentType()))
        .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
        .body(file.content());
  }
}
