package fr.univ.pd2s.backend.controller;

import fr.univ.pd2s.backend.config.ApiEndoints;
import fr.univ.pd2s.backend.model.AuthenticationRequest;
import fr.univ.pd2s.backend.model.AuthenticationResponse;
import fr.univ.pd2s.backend.model.UserRequest;
import fr.univ.pd2s.backend.security.AuthenticationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Endpoints related to user authentication")
@RequestMapping(ApiEndoints.API_BASE)
public class AuthenticationController {
  private final AuthenticationService authenticationService;

  @PostMapping(ApiEndoints.LOGIN)
  public ResponseEntity<AuthenticationResponse> login(
      @RequestBody @Valid AuthenticationRequest request) {

    return ResponseEntity.ok(authenticationService.authenticate(request));
  }

  @PostMapping(ApiEndoints.REGISTER)
  public ResponseEntity<Void> createUser(@RequestBody @Valid UserRequest request) {
    authenticationService.createUser(request);
    return ResponseEntity.status(HttpStatus.CREATED).build();
  }
}
