package fr.univ.pd2s.backend.crypto;

import fr.univ.pd2s.backend.model.EncryptionResult;

public class AesGcmCryptoAdapter implements SymmetricCryptoService {
  private static final String TRANSFORMATION = "AES/GCM/NoPadding";
  private static final int KEY_SIZE = 256;
  private static final int IV_SIZE = 12;
  private static final int TAG_LENGTH = 128;

  @Override
  public EncryptionResult encrypt(String plainText) throws Exception {
    return null; // TODO
  }
}
