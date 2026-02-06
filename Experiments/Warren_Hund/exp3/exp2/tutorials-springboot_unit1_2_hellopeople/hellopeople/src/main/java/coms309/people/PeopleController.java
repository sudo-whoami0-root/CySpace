package coms309.people;

import coms309.PersonNotFoundException;
import org.springframework.web.bind.annotation.*;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;


/**
 * Controller used to showcase Create and Read from a LIST
 *
 * @author Vivek Bengre
 */

@RestController
public class PeopleController {

    // Note that there is only ONE instance of PeopleController in 
    // Springboot system.
    HashMap<Integer, Person> peopleList = new  HashMap<>();
    private final AtomicInteger nextId = new AtomicInteger(1);
    //CRUDL (create/read/update/delete/list)
    // use POST, GET, PUT, DELETE, GET methods for CRUDL

    // THIS IS THE LIST OPERATION
    // gets all the people in the list and returns it in JSON format
    // This controller takes no input. 
    // Springboot automatically converts the list to JSON format 
    // in this case because of @ResponseBody
    // Note: To LIST, we use the GET method
    @GetMapping("/people")
    public  HashMap<Integer,Person> getAllPersons() {
        return peopleList;
    }

    // THIS IS THE CREATE OPERATION
    // springboot automatically converts JSON input into a person object and 
    // the method below enters it into the list.
    // It returns a string message in THIS example.
    // Note: To CREATE we use POST method
    @PostMapping("/people")

     public Person createPerson(@RequestBody Person person) throws IllegalArgumentException {
    if (person == null || person.getFirstName() == null || person.getFirstName().trim().isEmpty()){
        throw new IllegalArgumentException("first name is required");
    }
    int id = nextId.getAndIncrement();
    person.setId(id);
    person.setVists(0);

    peopleList.put(id,person);
    return person;

        //public  ResponseEntity<Map<String, String>>  //unused
        // createPerson(@RequestBody Person person) { // unused
        //Map <String, String> body = new HashMap<>();// unused
        //body.put("message", s); // unused
        //ResponseEntity<>(body, HttpStatus.OK); // unused
    }

    // THIS IS THE READ OPERATION
    // Springboot gets the PATHVARIABLE from the URL
    // We extract the person from the HashMap.
    // springboot automatically converts Person to JSON format when we return it
    // Note: To READ we use GET method
    /*@GetMapping("/people/{firstName}")
    public Person getPerson(@PathVariable String firstName) {
        Person p = peopleList.get(firstName);
        return p;
    }*/

    @GetMapping("/people/{id}")
    public Person getPerson(@PathVariable int id) {
        Person p = peopleList.get(id);
        if(p == null) throw new PersonNotFoundException(id);
        return p;
    }

    @PostMapping    ("/people/{id}/vists")
    public Person addVist(@PathVariable int id) {
        Person p = peopleList.get(id);
        if(p == null) throw new PersonNotFoundException(id);
        p.setVists(p.getVists() + 1);
        return p;
    }

    @GetMapping("/people/vists/total")
    public int totalVists() {
      int total = 0;
      for (Person p : peopleList.values()) total += p.getVists();
      return total;
    }

    // THIS IS A GET METHOD
    // RequestParam is expected from the request under the key "name"
    // returns all names that contains value passed to the key "name"
    @GetMapping("/people/contains")
    public List<Person> getPersonByParam(@RequestParam("name") String name) {
        List<Person> res = new ArrayList<>();

        String q = name;
        if (q == null) {
            q = "";
        }
        for (Person p : peopleList.values()) {
            String fn = p.getFirstName();
            if (fn == null) {
                fn = "";
            }
            String ln = p.getLastName();
            if (ln == null) {
                ln = "";
            }
            if (fn.contains(q) || ln.contains(q)) {
                res.add(p);
            }
        }
        return res;
    }

    // THIS IS THE UPDATE OPERATION
    // We extract the person from the HashMap and modify it.
    // Springboot automatically converts the Person to JSON format
    // Springboot gets the PATHVARIABLE from the URL
    // Here we are returning what we sent to the method
    // Note: To UPDATE we use PUT method
    @PutMapping("/people/{id}")
    public Person updatePerson(@PathVariable int id, @RequestBody Person p) {
        if (!peopleList.containsKey(id)) throw new PersonNotFoundException(id);
        if (p == null || p.getFirstName() == null || p.getFirstName().trim().isEmpty()) {
            throw new IllegalArgumentException("firstName is required in body");
        }

        // keep id + visits consistent
        int existingVisits = peopleList.get(id).getVists();
        p.setId(id);
        p.setVisits(existingVisits);

        peopleList.put(id, p);
        return p;
    }


    // THIS IS THE DELETE OPERATION
    // Springboot gets the PATHVARIABLE from the URL
    // We return the entire list -- converted to JSON
    // Note: To DELETE we use delete method
    
   /* @DeleteMapping("/people/{firstName}")
    public HashMap<String, Person> deletePerson(@PathVariable String firstName) {
        peopleList.remove(firstName);
        return peopleList;
    }
*/

    @DeleteMapping("/people/{id}")
    public String deletePerson(@PathVariable int id) {
        Person removed = peopleList.remove(id);
        if (removed == null) throw new PersonNotFoundException(id);
        return "Deleted person with id=" + id;
    }
} // end of people controller

