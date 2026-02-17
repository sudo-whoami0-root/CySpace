package coms309.people;

import org.springframework.boot.autoconfigure.data.web.SpringDataWebProperties;
import org.springframework.web.bind.annotation.*;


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
    HashMap<String, Person> peopleList = new  HashMap<>();

    //CRUDL (create/read/update/delete/list)
    // use POST, GET, PUT, DELETE, GET methods for CRUDL

    // THIS IS THE LIST OPERATION
    // gets all the people in the list and returns it in JSON format
    // This controller takes no input. 
    // Springboot automatically converts the list to JSON format 
    // in this case because of @ResponseBody
    // Note: To LIST, we use the GET method
    @GetMapping("/people")
    public  HashMap<String,Person> getAllPersons() {
        return peopleList;
    }

    // THIS IS THE CREATE OPERATION
    // springboot automatically converts JSON input into a person object and 
    // the method below enters it into the list.
    // It returns a string message in THIS example.
    // Note: To CREATE we use POST method
    @PostMapping("/people")
    public  String createPerson(@RequestBody Person person) {
        System.out.println(person);
        peopleList.put(person.getFirstName(), person);
        String s = "New person "+ person.getFirstName() + " Saved";
        return s;
        //public  ResponseEntity<Map<String, String>>  //unused
        // createPerson(@RequestBody Person person) { // unused
        //Map <String, String> body = new HashMap<>();// unused
        //body.put("message", s); // unused
        //ResponseEntity<>(body, HttpStatus.OK); // unused
    }



    /**
     * @Author Aariv Patel
     * creates dummy objects to test
     * @return text to ensure method runs
     */
    @PostMapping("/addPeople")
    public String dummyData(){
        Person p1 = new Person("Aariv", "Patel", "131 beyer", "123-456-7890", "IA");
        Person p2 = new Person("John", "Doe", "123 beyer", "123-456-7890", "ID");
        Person p3 = new Person("Jacob", "Wolf", "999 beyer", "123-456-7890", "IA");
        Person p4 = new Person("Sara", "Weir", "000 beyer", "123-456-7890", "NY");
        Person p5 = new Person("Ethan", "Test", "763 beyer", "123-456-7890", "CA");

        peopleList.put(p1.getFirstName(),p1);
        peopleList.put(p2.getFirstName(),p2);
        peopleList.put(p3.getFirstName(),p3);
        peopleList.put(p4.getFirstName(),p4);
        peopleList.put(p5.getFirstName(),p5);


        return "Created dummy data 5 people";
    }

    // THIS IS THE READ OPERATION
    // Springboot gets the PATHVARIABLE from the URL
    // We extract the person from the HashMap.
    // springboot automatically converts Person to JSON format when we return it
    // Note: To READ we use GET method
    @GetMapping("/people/{firstName}")
    public Person getPerson(@PathVariable String firstName) {
        Person p = peopleList.get(firstName);
        return p;
    }

    // THIS IS A GET METHOD
    // RequestParam is expected from the request under the key "name"
    // returns all names that contains value passed to the key "name"
    @GetMapping("/people/contains")
    public List<Person> getPersonByParam(@RequestParam("name") String name) {
        List<Person> res = new ArrayList<>(); 
        for (Person p : peopleList.values()) {
            if (p.getFirstName().contains(name) || p.getLastName().contains(name))
                res.add(p);
        }
        return res;
    }

    // THIS IS THE UPDATE OPERATION
    // We extract the person from the HashMap and modify it.
    // Springboot automatically converts the Person to JSON format
    // Springboot gets the PATHVARIABLE from the URL
    // Here we are returning what we sent to the method
    // Note: To UPDATE we use PUT method
    @PutMapping("/people/{firstName}")
    public Person updatePerson(@PathVariable String firstName, @RequestBody Person p) {
        peopleList.replace(firstName, p);
        return peopleList.get(firstName);
    }


    // THIS IS THE DELETE OPERATION
    // Springboot gets the PATHVARIABLE from the URL
    // We return the entire list -- converted to JSON
    // Note: To DELETE we use delete method
    
    @DeleteMapping("/people/{firstName}")
    public HashMap<String, Person> deletePerson(@PathVariable String firstName) {
        peopleList.remove(firstName);
        return peopleList;
    }


    /**
     * removes all entries stored --> utilizes delete modification
     * @Author Aariv Patel
     * @return empty entry list
     */
    @DeleteMapping("/people")
    public HashMap<String,Person> removeAllPeople(){
        peopleList.clear();
        return peopleList;
    }


    //helper method to populate a List of all people objects
    private List<Person> populateList(){
        List<Person> outputArr = new ArrayList<>();
        for(Person p : peopleList.values()){
            outputArr.add(p);
        }
        return outputArr;
    }

    /**
     * exp2 sorts people alphabetically using comparable interface and collections sort
     * @return sorted list of person objects
     */
    @GetMapping("/peopleSorted")
    public List<Person> sortedPeople(){
        List<Person> array = populateList();
        Collections.sort(array);
        return array;
    }


    /**
     * filters and shows only people by which state code they live in i.e. NY only shows NY
     * @param state
     * @return people in NY
     */
    @GetMapping("/get")
    public List<Person> filteredByState(@RequestParam("state") String state){
        List<Person> output = new ArrayList<>();
        for(Person p : peopleList.values()){
            if(p.getState().equals(state)){
                output.add(p);
            }
        }
        return output;
    }








} // end of people controller

