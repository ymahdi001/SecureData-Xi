package fr.univ.pd2s.backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class DeletionResponse {
  private boolean deleted;
  private String message;
}
