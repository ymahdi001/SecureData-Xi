package fr.univ.pd2s.backend.common;

import org.springframework.stereotype.Component;

@Component
public class HashFunctionSha256Adapter implements HashFunction {
  @Override
  public String hash(String clearValue) {
    return ""; // TODO: implement SHA-256 hashing
  }
}
