package fr.pd2s.backend.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import fr.pd2s.backend.service.IndexService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class IndexControllerTest {

  private IndexService indexService;
  private IndexController controller;

  @BeforeEach
  void setUp() {
    indexService = mock(IndexService.class);
    controller = new IndexController(indexService);
  }

  @Test
  void testGetHashIndexesReturnsList() {
    // Positive case: service returns a list
    List<String> mockIndexes = List.of("field1", "field2");
    when(indexService.getHashIndexes()).thenReturn(mockIndexes);

    List<String> result = controller.getHashIndexes();

    assertEquals(mockIndexes, result);
    verify(indexService, times(1)).getHashIndexes();
  }

  @Test
  void testGetHashIndexesThrowsNotFoundForEmptyList() {
    // Negative case: service returns an empty list
    when(indexService.getHashIndexes()).thenReturn(List.of());

    ResponseStatusException ex =
        assertThrows(ResponseStatusException.class, () -> controller.getHashIndexes());

    assertEquals("No indexes found in the system to search on.", ex.getReason());
    assertEquals(404, ex.getStatusCode().value());
  }

  @Test
  void testGetHashIndexesThrowsNotFoundForNull() {
    // Negative case: service returns null
    when(indexService.getHashIndexes()).thenReturn(null);

    ResponseStatusException ex =
        assertThrows(ResponseStatusException.class, () -> controller.getHashIndexes());

    assertEquals("No indexes found in the system to search on.", ex.getReason());
    assertEquals(404, ex.getStatusCode().value());
  }
}
