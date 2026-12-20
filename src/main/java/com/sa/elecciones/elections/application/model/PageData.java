package com.sa.elecciones.elections.application.model;

import java.util.List;

public record PageData<T>(List<T> content, int page, int size, long totalElements) {
  public PageData {
    content = List.copyOf(content);
  }
}
