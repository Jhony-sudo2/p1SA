package com.sa.elecciones.elections.features.downloadfile.application.port.out;

import com.sa.elecciones.elections.application.model.StoredFileData;

public interface IDownloadFileStorage {
  StoredFileData read(String fileId);

  StoredFileData readPublic(String fileId);
}
