import java.util.Map;

public interface IndexHashService {


    Map<String, String> generateCompositeIndexes(Map<String, String> attributes);
}