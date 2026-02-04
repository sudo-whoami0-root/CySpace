package coms309;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import java.time.LocalDateTime;

@RestController
class WelcomeController {




    //@GetMapping("/time")
    public static int time() {
        LocalDateTime now = LocalDateTime.now();
        int hour = now.getHour();
        return hour;
    }

    public static String timeOfDay(int hour){
        String tod = "";
        if(hour < 12){
            tod = "Good Morning";
        } else if(hour >= 12 && hour < 18){
            tod = "Good Afternoon";
        } else if(hour >= 18 && hour < 24){
            tod= "Good Night";
        } else {
            return tod;
        }
        return tod;
    }



    @GetMapping("/")
    public String welcome() {
        return "Hello and welcome to COMS 309";
    }
    
    @GetMapping("/{name}")
    public String welcome(@PathVariable String name) {
        return "Hello and welcome to COMS 309: " + name;
    }

    @GetMapping("/{year}/{name}")
    public String welcome(@PathVariable String year, @PathVariable String name){
        return timeOfDay(time()) +" and welcome to COMS 3090 your in your " + year + " year " + name + "!";
    }



}
