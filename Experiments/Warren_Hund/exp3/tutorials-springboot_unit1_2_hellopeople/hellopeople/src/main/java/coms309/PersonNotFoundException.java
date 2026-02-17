package coms309;

public class PersonNotFoundException extends RuntimeException {
    public PersonNotFoundException(int id) {
        super("Person not found with id=" + id);
    }
}
