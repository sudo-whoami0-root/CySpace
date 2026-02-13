package onetoone.Laptops;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import onetoone.Persons.Person;
import onetoone.Persons.PersonRepository;

/**
 * 
 * @author Vivek Bengre
 * 
 */ 

@RestController
public class LaptopController {

    @Autowired
    LaptopRepository laptopRepository;

    @Autowired
    PersonRepository personRepository;
    
    private String success = "{\"message\":\"success\"}";
    private String failure = "{\"message\":\"failure\"}";

    @GetMapping(path = "/laptops")
    List<Laptop> getAllLaptops(){
        return laptopRepository.findAll();
    }

    @GetMapping(path = "/laptops/{id}")
    Laptop getLaptopById(@PathVariable int id){
        return laptopRepository.findById(id);
    }

    @PostMapping(path = "/laptops")
    String createLaptop(@RequestBody Laptop Laptop){
        if (Laptop == null)
            return failure;
        laptopRepository.save(Laptop);
        return success;
    }

    @PutMapping(path = "/laptops/{id}")
    Laptop updateLaptop(@PathVariable int id, @RequestBody Laptop request){
        Laptop laptop = laptopRepository.findById(id);
        if(laptop == null)
            return null;
        laptopRepository.save(request);
        return laptopRepository.findById(id);
    }

    @DeleteMapping(path = "/laptops/{id}")
    String deleteLaptop(@PathVariable int id){

        // Check if there is an object depending on Person and then remove the dependency
        Person person = personRepository.findByLaptop_Id(id);
        person.setLaptop(null);
        personRepository.save(person);

        // delete the laptop if the changes have not been reflected by the above statement
        laptopRepository.deleteById(id);
        return success;
    }

    /**
     * gets laptop by the number of cpu cores
     */

    @GetMapping(path="/laptop/{gigs}")
    Laptop findByRam(@PathVariable int gigs){
        return laptopRepository.findByRam(gigs);
    }


    private List<Laptop> listHelper(){
        return laptopRepository.findAll();
    }

    @GetMapping(path="/laptop/ram")
    List<Laptop> filteredByRam(@RequestParam("gigs") int gigs){
        List<Laptop> laptops = listHelper();
        List<Laptop> out = new ArrayList<>();
        for(Laptop l : laptops){
            if(l.getRam() == gigs){
                out.add(l);
            }
        }

        return out;

    }











}
