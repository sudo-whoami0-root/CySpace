package onetoone.Users;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.persistence.CascadeType;
import onetoone.Events.Events;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.CascadeType;
import jakarta.persistence.ManyToMany;
import java.util.HashSet;
import java.util.Set;
import com.fasterxml.jackson.annotation.JsonIgnore;
import onetoone.Profiles.UserProfile;


/**
 * 
 * @author Vivek Bengre
 * 
 */ 

@Entity
public class User {

     /* 
     * The annotation @ID marks the field below as the primary key for the table created by springboot
     * The @GeneratedValue generates a value if not already present, The strategy in this case is to start from 1 and increment for each table
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int studentId;
    private String firstName;
    private String lastName;
    private String username;
    private String email;
    private String role = "USER";
    @JsonProperty(access=JsonProperty.Access.WRITE_ONLY)
    private String password;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private onetoone.Email.DeleteToken deleteToken;

    @JsonIgnore
    @JsonIgnoreProperties("attendees")
    @ManyToMany(mappedBy = "attendees")
    private List<Events> events = new ArrayList<>();

    /*
     * @OneToOne creates a relation between the current entity/table(Laptop) with the entity/table defined below it(User)
     * cascade is responsible propagating all changes, even to children of the class Eg: changes made to laptop within a user object will be reflected
     * in the database (more info : https://www.baeldung.com/jpa-cascade-types)
     * @JoinColumn defines the ownership of the foreign key i.e. the user table will have a field called laptop_id
     */
    @JsonIgnore
    @ManyToMany(mappedBy = "members")
    private Set<onetoone.Organizations.Organization> organizations = new HashSet<>();


    public User(String firstName, String lastName, int studentID, String email, String password, String username) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.studentId = studentID;
        this.email = email;
        this.password = password;
        this.username = username;
    }

    @JsonIgnore
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private UserProfile profile;


    public User(){

    }



    // =============================== Getters and Setters for each field ================================== //

    public int getId(){
        return studentId;
    }

    public void setId(int id){
        this.studentId = id;
    }

    public String getFirstName(){
        return firstName;
    }

    public void setFirstName(String name){
        this.firstName = name;
    }

    public String getLastName(){
        return lastName;
    }

    public void setLastName(String name){
        this.lastName = name;
    }

    public String getEmail(){
        return email;
    }

    public void setEmail(String emailId){
        this.email = emailId;
    }

    public String getUsername(){return username;}

    public void setUsername(String newUserName){this.username = newUserName;}

    public String getPassword(){return password;}

    public void setPassword(String password){this.password = password;}

    public List<Events> getEvents(){
        return events;
    }

    public void setEvents(List<Events> events){
        this.events = events;
    }


    public Set<onetoone.Organizations.Organization> getOrganizations() {
        return organizations;
    }

    public void setOrganizations(Set<onetoone.Organizations.Organization> organizations) {
        this.organizations = organizations;
    }


    public UserProfile getProfile() {
        return profile;
    }

    public void setProfile(UserProfile profile) {
        this.profile = profile;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}

