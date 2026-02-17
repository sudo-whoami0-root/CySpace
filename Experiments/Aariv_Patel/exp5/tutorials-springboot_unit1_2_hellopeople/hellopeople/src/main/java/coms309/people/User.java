package coms309.people;


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Provides the Definition/Structure for the people row
 *
 * @author Vivek Bengre
 */
@Getter // Lombok Shortcut for generating getter methods (Matches variable names set ie firstName -> getFirstName)
@Setter // Similarly for setters as well
@NoArgsConstructor // Default constructor
public class User implements Comparable<User>{

    private String username;

    private String firstName;

    private String lastName;

    private String email;


//    public Person(){
//
//    }

    public User(String firstName, String lastName, String username, String email){
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.email = email;

    }


    /**
     * Getter and Setters below are technically redundant and can be removed.
     * They will be generated from the @Getter and @Setter tags above class
     */

    public String getFirstName() {
        return this.firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return this.lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getUsername() {
        return this.username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return this.email;
    }

    public void setTelephone(String email) {
        this.email = email;
    }


    /**
     * override the comparable method to compare values of usernames
     * @param other
     * @return
     */
    @Override
    public int compareTo(User other){
        return this.username.compareToIgnoreCase(other.username);
    }

    @Override
    public String toString() {
        return firstName + " " 
               + lastName + " "
               + username + " "
               + email;
    }
}
