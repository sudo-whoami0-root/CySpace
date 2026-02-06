package coms309.people;

import org.springframework.boot.autoconfigure.data.web.SpringDataWebProperties;
import org.springframework.web.bind.annotation.*;


import java.sql.Array;
import java.util.*;


/**
 * Controller used to showcase Create and Read from a LIST
 *
 * @author Vivek Bengre
 */

@RestController
public class PeopleController {

    // Note that there is only ONE instance of PeopleController in 
    // Springboot system.
    HashMap<String, User> users= new  HashMap<>();

    //CRUDL (create/read/update/delete/list)
    // use POST, GET, PUT, DELETE, GET methods for CRUDL

    @GetMapping("/users")
    public List<User> listGlobal(){
        List<User> out = new ArrayList<>();
        for(User u : users.values()){
            out.add(u);
        }
        return out;
    }

    @PutMapping("/users/{oldUsername}")
    public User changeUsername(@PathVariable String oldUsername,
                               @RequestBody User user) {

        if (!users.containsKey(oldUsername)) {
            return null;
        }

        String newUsername = user.getUsername();

        users.remove(oldUsername);
        users.put(newUsername, user);

        return user;
    }

    @DeleteMapping("/users/{username}")
    public String deleteUser(@PathVariable String username){
        users.remove(username);
        return username + "has been removed";

    }




    /**
     * @Author Aariv Patel
     * creates dummy objects to test
     * @return text to ensure method runs
     */
    @PostMapping("/users/add")
    public String dummyData(){
        User u1 = new User("Aariv", "Patel", "aarpatel", "aarpatel@iastate.edu");
        User u2 = new User("John", "Doe", "jondoe12", "johndoe@iastate.edu");
        User u3 = new User("Jacob", "Wolf", "jacwolf", "jackthewolf@iastate.edu");
        User u4 = new User("Sara", "Weir", "saraweir", "saraw@iastate.edu");
        User u5 = new User("Ethan", "Test", "ethantest", "ethant@iastate.edu");

        users.put(u1.getUsername(),u1);
        users.put(u2.getUsername(),u2);
        users.put(u3.getUsername(),u3);
        users.put(u4.getUsername(),u4);
        users.put(u5.getUsername(),u5);


        return "Created dummy data 5 users";
    }




    /**
     * removes all entries stored --> utilizes delete modification
     * @Author Aariv Patel
     * @return empty entry list
     */
    @DeleteMapping("/users")
    public HashMap<String,User> removeAllPeople(){
        users.clear();
        return users;
    }


    //helper method to populate a List of all people objects
    private List<User> populateList(){
        List<User> outputArr = new ArrayList<>();
        for(User u : users.values()){
            outputArr.add(u);
        }
        return outputArr;
    }

    /**
     * exp2 sorts people alphabetically using comparable interface and collections sort
     * @return sorted list of person objects
     */
    @GetMapping("/usersort")
    public List<User> sortedPeople(){
        List<User> array = populateList();
        Collections.sort(array);
        return array;
    }


    /**
     * filters and shows only people by username
     * @param username
     * @return people in NY
     */
    @GetMapping("/userfilt")
    public List<User> filteredByState(@RequestParam("username") String username){
        List<User> output = new ArrayList<>();
        for(User u : users.values()){
            if(u.getUsername().equals(username)){
                output.add(u);
            }
        }
        return output;
    }








} // end of people controller

