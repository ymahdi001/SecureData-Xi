package fr.univ.pd2s.backend.crypto;

import fr.univ.pd2s.backend.model.EncryptionResult;

public interface SymmetricCryptoService {
  EncryptionResult encrypt(String plainText) throws Exception;
}
