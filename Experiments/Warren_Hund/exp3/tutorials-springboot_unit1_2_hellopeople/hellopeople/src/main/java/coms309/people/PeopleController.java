package coms309.people;

import coms309.PersonNotFoundException;
import org.springframework.web.bind.annotation.*;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.HashSet;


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
        p.setVists(existingVisits);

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



    // Expansion of Demo 2
    static class MatchResult {
        public List<Person> sameSection = new ArrayList<>();
        public List<Person> sameClassDifferentSection = new ArrayList<>();
    }
    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private String norm(String s) {
        if (s == null) return null;
        return s.trim().toUpperCase();
    }
    private Person.ClassEnrollment findEnrollment(Person p, String classNum, String section) {
        if (p.getClasses() == null) return null;
        for (Person.ClassEnrollment e : p.getClasses()) {
            if (e == null) continue;
            String cn = e.getClassNum();
            String sec = e.getSection();
            if (classNum.equals(cn) && section.equals(sec)) return e;
        }
        return null;
    }

    @PostMapping("/people/{id}/classes")
    public Person addClasses(@PathVariable int id, @RequestBody List<Person.ClassEnrollment> newClasses) {
        Person p = peopleList.get(id);
        if (p == null) throw new PersonNotFoundException(id);

        if (newClasses == null) {
            throw new IllegalArgumentException("classes list is required");
        }

        if (p.getClasses() == null) {
            p.setClasses(new ArrayList<>());
        }

        for (Person.ClassEnrollment e : newClasses) {
            if (e == null) continue;

            String cn = norm(e.getClassNum());
            String sec = norm(e.getSection());
            String mt = e.getMeetingTime();

            if (isBlank(cn) || isBlank(sec) || isBlank(mt)) {
                throw new IllegalArgumentException("Each class needs classNum, section, and meetingTime");
            }

            Person.ClassEnrollment existing = findEnrollment(p, cn, sec);
            if (existing == null) {
                p.getClasses().add(new Person.ClassEnrollment(cn, sec, mt.trim()));
            } else {
                existing.setMeetingTime(mt.trim());
            }
        }
        return p;
    }

    @GetMapping("/people/{id}/classes")
    public List<Person.ClassEnrollment> getClasses(@PathVariable int id) {
        Person p = peopleList.get(id);
        if (p == null) throw new PersonNotFoundException(id);

        if (p.getClasses() == null) return new ArrayList<>();
        return p.getClasses();
    }

    static class UpdateMeetingTimeRequest {
        public String meetingTime;
    }

    @PutMapping("/people/{id}/classes/{classNum}/{section}")
    public Person.ClassEnrollment updateClass(@PathVariable int id,
                                              @PathVariable String classNum,
                                              @PathVariable String section,
                                              @RequestBody UpdateMeetingTimeRequest req) {
        Person p = peopleList.get(id);
        if (p == null) throw new PersonNotFoundException(id);

        String cn = norm(classNum);
        String sec = norm(section);

        if (req == null || isBlank(req.meetingTime)) {
            throw new IllegalArgumentException("meetingTime is required");
        }

        Person.ClassEnrollment e = findEnrollment(p, cn, sec);
        if (e == null) {
            throw new IllegalArgumentException("Enrollment not found for " + cn + " section " + sec);
        }

        e.setMeetingTime(req.meetingTime.trim());
        return e;
    }
    @PatchMapping("/people/{id}/classes/{classNum}/{section}")
    public Person.ClassEnrollment patchClass(@PathVariable int id,
                                             @PathVariable String classNum,
                                             @PathVariable String section,
                                             @RequestParam String meetingTime) {
        Person p = peopleList.get(id);
        if (p == null) throw new PersonNotFoundException(id);

        String cn = norm(classNum);
        String sec = norm(section);

        if (isBlank(meetingTime)) throw new IllegalArgumentException("meetingTime is required");

        Person.ClassEnrollment e = findEnrollment(p, cn, sec);
        if (e == null) {
            throw new IllegalArgumentException("Enrollment not found for " + cn + " section " + sec);
        }

        e.setMeetingTime(meetingTime.trim());
        return e;
    }
    @DeleteMapping("/people/{id}/classes/{classNum}/{section}")
    public String deleteClass(@PathVariable int id,
                              @PathVariable String classNum,
                              @PathVariable String section) {
        Person p = peopleList.get(id);
        if (p == null) throw new PersonNotFoundException(id);

        String cn = norm(classNum);
        String sec = norm(section);

        if (p.getClasses() == null) return "Nothing to delete";

        for (int i = 0; i < p.getClasses().size(); i++) {
            Person.ClassEnrollment e = p.getClasses().get(i);
            if (e == null) continue;

            String eCn = norm(e.getClassNum());
            String eSec = norm(e.getSection());

            if (cn.equals(eCn) && sec.equals(eSec)) {
                p.getClasses().remove(i);
                return "Deleted " + cn + " section " + sec + " for person id=" + id;
            }
        }
        return "Enrollment not found";
    }
    @GetMapping("/people/{id}/classmates")
    public MatchResult classmates(@PathVariable int id) {
        Person me = peopleList.get(id);
        if (me == null) throw new PersonNotFoundException(id);

        MatchResult out = new MatchResult();

        List<Person.ClassEnrollment> mine = me.getClasses();
        if (mine == null || mine.isEmpty()) return out;


        HashMap<String, String> myClassToSection = new HashMap<>();
        HashSet<String> myClasses = new HashSet<>();

        for (Person.ClassEnrollment e : mine) {
            if (e == null) continue;

            String cn = norm(e.getClassNum());
            String sec = norm(e.getSection());

            if (isBlank(cn) || isBlank(sec)) continue;

            myClasses.add(cn);
            myClassToSection.put(cn, sec);
        }
        for (Person other : peopleList.values()) {
            if (other == null) continue;
            if (other.getId() == id) continue;

            List<Person.ClassEnrollment> theirs = other.getClasses();
            if (theirs == null || theirs.isEmpty()) continue;

            boolean anySameClass = false;
            boolean anySameSection = false;

            for (Person.ClassEnrollment e : theirs) {
                if (e == null) continue;

                String cn = norm(e.getClassNum());
                String sec = norm(e.getSection());

                if (isBlank(cn) || isBlank(sec)) continue;

                if (myClasses.contains(cn)) {
                    anySameClass = true;

                    String mySec = myClassToSection.get(cn);
                    if (mySec != null && mySec.equals(sec)) {
                        anySameSection = true;
                        break;
                    }
                }
            }

            if (anySameSection) out.sameSection.add(other);
            else if (anySameClass) out.sameClassDifferentSection.add(other);
        }

        return out;
    }

}
// end of people controller

