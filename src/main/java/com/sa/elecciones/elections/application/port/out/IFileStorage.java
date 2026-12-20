package com.sa.elecciones.elections.application.port.out;

import com.sa.elecciones.elections.application.model.UploadedFile;

public interface IFileStorage {
  String store(String folder, UploadedFile file, boolean publiclyReadable);

  void delete(String fileId);

  void makePublic(String fileId);
}
