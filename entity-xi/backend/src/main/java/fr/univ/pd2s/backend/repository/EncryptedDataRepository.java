package fr.univ.pd2s.backend.repository;

import fr.univ.pd2s.backend.model.EncryptedData;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EncryptedDataRepository extends MongoRepository<EncryptedData, String> {}
