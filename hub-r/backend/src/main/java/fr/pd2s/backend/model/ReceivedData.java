package fr.pd2s.backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReceivedData {

  private String encryptedKs;
  private String encryptedPayload;
  private String iv;

  @Override
  public String toString() {
    return "encryptedKs : "
        + encryptedKs
        + "\n"
        + "encryptedPayload : "
        + encryptedPayload
        + "\n"
        + "iv : "
        + iv;
  }
}
