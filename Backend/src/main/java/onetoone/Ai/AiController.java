package onetoone.Ai;

import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    @Autowired
    private AiService aiService;

    @PostMapping("/chat")
    private ResponseEntity<String> chat(@RequestBody Map<String, String> body){
        String message = body.get("message");
        int studentId = Integer.parseInt(body.get("studentId"));
        String response = aiService.chat(message, studentId);
        return ResponseEntity.ok(response);
    }
}
