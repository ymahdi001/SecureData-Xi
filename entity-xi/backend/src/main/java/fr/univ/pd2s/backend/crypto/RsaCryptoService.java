package fr.univ.pd2s.backend.crypto;

public interface RsaCryptoService {

  /**
   * Encrypts a symmetric AES key using the RSA public key of entity R.
   *
   * <p>This method is part of the hybrid encryption workflow and is used to protect the symmetric
   * key so that only entity R, which owns the corresponding RSA private key, can recover it.
   *
   * <p>The implementation is expected to use a secure padding scheme (e.g., RSA-OAEP) and return a
   * Base64-encoded representation of the encrypted key.
   *
   * @param key the symmetric AES key to encrypt
   * @return a Base64-encoded encrypted symmetric key
   * @throws Exception if RSA encryption fails
   */
  String encryptKey(SymmetricKey key) throws Exception;
}
