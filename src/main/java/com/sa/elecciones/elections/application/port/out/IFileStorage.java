package com.sa.elecciones.elections.application.port.out;

import com.sa.elecciones.elections.application.model.UploadedFile;
import com.sa.elecciones.elections.application.model.StoredFileData;

public interface IFileStorage {
  String store(String folder, UploadedFile file, boolean publiclyReadable);

  void delete(String fileId);

  void makePublic(String fileId);

  StoredFileData read(String fileId);

  StoredFileData readPublic(String fileId);
}
