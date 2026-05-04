package onetoone.Ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import onetoone.Users.User;
import onetoone.Users.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpHeaders;

import java.util.stream.Collectors;


@Service
public class AiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    private static final String GEMINI_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=";

    private final RestTemplate restTemplate = new RestTemplate();

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public String chat(String userMessage, int studentId) {
        String prompt = buildPrompt(userMessage, studentId);

        String requestBody = """
        {
          "contents": [{
            "parts": [{"text": "%s"}]
          }]
        }
        """.formatted(prompt.replace("\"", "\\\""));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(
                GEMINI_URL + apiKey, entity, String.class
        );

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response.getBody());
            return root.path("candidates").get(0)
                    .path("content").path("parts").get(0)
                    .path("text").asText();
        } catch (Exception e) {
            return "Error parsing response: " + e.getMessage();
        }
    }

    private String buildPrompt(String userMessage, int studentId) {
        String appContext = """
            You are CyBot, the assistant for CySpace — Iowa State University's campus social platform.
            You help ISU students with questions about events, organizations, and campus life.
            Only share information relevant to the asking user. Do not reveal other users' data.
            Today's date: %s.
            """.formatted(java.time.LocalDate.now());

        User user = userRepository.findById(studentId);
        String userContext;
        if (user != null) {
            String orgs = user.getOrganizations().stream()
                    .map(o -> o.getName())
                    .collect(Collectors.joining(", "));
            String events = user.getEvents().stream()
                    .map(e -> e.getTitle())
                    .collect(Collectors.joining(", "));
            userContext = """
                --- Current User ---
                Name: %s %s
                Username: %s
                Email: %s
                Organizations: %s
                Enrolled Events: %s
                --------------------
                """.formatted(
                    user.getFirstName(), user.getLastName(),
                    user.getUsername(),
                    user.getEmail(),
                    orgs.isEmpty() ? "none" : orgs,
                    events.isEmpty() ? "none" : events
            );
        } else {
            userContext = "--- Current User: unknown (studentId=" + studentId + ") ---\n";
        }

        return appContext + "\n" + userContext + "\nUser: " + userMessage + "keep the responses concise but informative";
    }

}
