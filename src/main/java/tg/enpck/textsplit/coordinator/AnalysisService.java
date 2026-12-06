package tg.enpck.textsplit.coordinator;

import java.util.Arrays;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AnalysisService {

    private final RestClient worker1;
    private final RestClient worker2;
    private final JdbcTemplate jdbc;

    public AnalysisService(JdbcTemplate jdbc) {
        this.worker1 = RestClient.builder().baseUrl("http://localhost:8081").build();
        this.worker2 = RestClient.builder().baseUrl("http://localhost:8082").build();
        this.jdbc = jdbc;
    }

    public AnalyzeResponse analyze(String originalText) {
        if (originalText == null || originalText.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Le texte ne doit pas être vide."
            );
        }

        String[] words = originalText.trim().split("\\s+");
        int middle = (words.length + 1) / 2;
        String part1 = String.join(" ", Arrays.copyOfRange(words, 0, middle));
        String part2 = String.join(" ", Arrays.copyOfRange(words, middle, words.length));

        WorkerResponse r1 = worker1.post()
                .uri("/api/worker/count")
                .body(new WorkerRequest(part1))
                .retrieve()
                .body(WorkerResponse.class);

        WorkerResponse r2 = worker2.post()
                .uri("/api/worker/count")
                .body(new WorkerRequest(part2))
                .retrieve()
                .body(WorkerResponse.class);

        if (r1 == null || r2 == null) {
            throw new IllegalStateException("Réponse vide d'un worker.");
        }

        int total = r1.wordCount() + r2.wordCount();

        Long id = jdbc.queryForObject(
                "INSERT INTO analyses (original_text, fragment1, fragment1_words, " +
                        "fragment2, fragment2_words, total_words) VALUES (?, ?, ?, ?, ?, ?) RETURNING id",
                Long.class,
                originalText, part1, r1.wordCount(),
                part2, r2.wordCount(), total
        );

        return new AnalyzeResponse(
                id, part1, r1.wordCount(),
                part2, r2.wordCount(), total
        );
    }
}
