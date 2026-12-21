package com.sa.elecciones.elections.features.downloadfile.web;

import com.sa.elecciones.elections.features.downloadfile.application.DownloadFileQuery;
import java.util.List;

public final class Mapper {
  private Mapper() {}

  public static DownloadFileQuery toQuery(
      DownloadFileRequest request, Long userId, List<String> roles, boolean publicFile) {
    return new DownloadFileQuery(request.fileId(), userId, roles, publicFile);
  }
}
