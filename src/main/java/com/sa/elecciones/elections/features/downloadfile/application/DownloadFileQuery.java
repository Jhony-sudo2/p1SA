package com.sa.elecciones.elections.features.downloadfile.application;

import java.util.List;

public record DownloadFileQuery(String fileId, Long userId, List<String> roles, boolean publicFile) {
  public DownloadFileQuery {
    roles = roles == null ? List.of() : List.copyOf(roles);
  }
}
