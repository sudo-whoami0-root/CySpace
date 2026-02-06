package coms309.people;


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.uti.ArrayList;
import java.util.List;


/**
 * Provides the Definition/Structure for the people row
 *
 * @author Vivek Bengre
 */
@Getter // Lombok Shortcut for generating getter methods (Matches variable names set ie firstName -> getFirstName)
@Setter // Similarly for setters as well
@NoArgsConstructor // Default constructor
public class Person {
    private List<ClassEnrollment> classes = new ArrayList<>();private String classNum;

    public List<ClassEnrollment> getClasses() { return classes; }
    public void setClasses(List<ClassEnrollment> classes) { this.classes = classes; }

    private int  id;
    private int vists;

    private String firstName;

    private String lastName;

    private String address;

    private String telephone;

//    public Person(){
//
//    }

    public Person(String firstName, String lastName, String address, String telephone){
        this.firstName = firstName;
        this.lastName = lastName;
        this.address = address;
        this.telephone = telephone;
    }

    public static ClassEnrollment{


        private String section;
        private String meetingTime;

        public ClassEnrollment(String classNum, String section, String meetingTime) {
            this.classNum = classNum;
            this.section = section;
            this.meetingTime = meetingTime;
        }
        public String getClassNum() { return classNum; }
        public void setClassCode(String classNum) { this.classNum = classNum; }

        public String getSection() { return section; }
        public void setSection(String section) { this.section = section; }

        public String getMeetingTime() { return meetingTime; }
        public void setMeetingTime(String meetingTime) { this.meetingTime = meetingTime; }

    }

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

    public String getAddress() {
        return this.address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getTelephone() {
        return this.telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public void setVisits(int vists) {
        this.vists = vists;
    }
    public int getVists() {
return this.vists;
    }
    @Override
    public String toString() {
        return firstName + " "
               + lastName + " "
               + address + " "
               + telephone + " "
                + id + " "
                + vists;
    }



}
