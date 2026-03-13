package fr.pd2s.backend.controller;

import fr.pd2s.backend.config.ApiEndpoints;
import fr.pd2s.backend.model.AuthenticationRequest;
import fr.pd2s.backend.model.AuthenticationResponse;
import fr.pd2s.backend.model.UserRequest;
import fr.pd2s.backend.security.AuthenticationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Endpoints related to user authentication")
public class AuthenticationController {
  private final AuthenticationService authenticationService;

  @PostMapping(ApiEndpoints.LOGIN)
  public ResponseEntity<AuthenticationResponse> login(
      @RequestBody @Valid AuthenticationRequest request) {

    return ResponseEntity.ok(authenticationService.authenticate(request));
  }

  @PostMapping(ApiEndpoints.REGISTER)
  public ResponseEntity<Void> createUser(@RequestBody @Valid UserRequest request) {
    authenticationService.createUser(request);
    return ResponseEntity.status(HttpStatus.CREATED).build();
  }
}
