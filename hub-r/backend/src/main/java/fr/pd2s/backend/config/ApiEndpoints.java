package fr.pd2s.backend.config;

public final class ApiEndpoints {
  private ApiEndpoints() {}

  public static final String API_BASE = "/api";
  public static final String AUTH_BASE = "/auth";
  public static final String LOGIN = API_BASE + AUTH_BASE + "/login";
  public static final String REGISTER = API_BASE + "/register";
  public static final String SEARCH = API_BASE + "/search";
  public static final String HASH_INDEXES = API_BASE + "/hash-indexes";
  public static final String HASH_INDEX_LABELS = API_BASE + "/hash-index-labels";
  public static final String HASH_INDEX_GROUPS = API_BASE + "/hash-index-groups";
}
