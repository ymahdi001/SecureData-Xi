package fr.univ.pd2s.backend.config;

/** Centralized definition of API endpoints to ensure consistency across the codebase. */
public final class ApiEndoints {
  private ApiEndoints() {}

  public static final String API_BASE = "/api";
  public static final String DEPOSIT = "/deposit";
  public static final String FETCH = "/fetch";
  public static final String DATA = "/data";
  public static final String LOGIN = "/auth/login";
  public static final String REGISTER = "/register";
  public static final String GET_TAGS = "/tags";
  public static final String DELETE_BY_TAG = DATA + "/{tag}";
}
