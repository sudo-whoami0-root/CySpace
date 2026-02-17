package coms309;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.ArrayList;
import java.util.HashSet;
@RestController
class WelcomeController {

    HashSet<String> names = new HashSet<>();

// Hello
    @GetMapping("/")
    public String welcome() {
        return "Welcome to Warren's coms 3090 homepage";
    }
    
    @GetMapping("Hello/{name}")
    public String welcome(@PathVariable String name) {
        names.add(name);
        return "Hello " + name + ", welcome to Warren's coms 3090 webpage ";
    }
    @GetMapping("/time")
    public String time() {
        long offset = (60 * 60 * 6 * 1000); // This offset is for central time only
        long time = System.currentTimeMillis() - offset;
        long seconds = (time / 1000) % 60;
        long minutes = (time / (1000 * 60)) % 60;
        long hours   = (time / (1000 * 60 * 60)) % 24;
        return "You sent a time request at " + hours +":" +minutes +":"+seconds + " Central Time";
    }
    @GetMapping("/stats")
    public String stats(){
        return "There are " + names.size() + " unqiue names, Here are the names " + names.toString();
    }

}
