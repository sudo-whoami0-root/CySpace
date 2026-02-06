package coms309.people;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter

@Setter
@NoArgsConstructor
public class Person {

    private int id;
    private int vists;

    private String firstName;
    private String lastName;
    private String address;
    private String telephone;

    // Each person has a list of class enrollments
    private List<ClassEnrollment> classes = new ArrayList<>();

    public Person(String firstName, String lastName, String address, String telephone) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.address = address;
        this.telephone = telephone;
        this.classes = new ArrayList<>();
        this.vists = 0;
    }


    @Getter
    @Setter
    @NoArgsConstructor
    public static class ClassEnrollment {
        private String classNum;     // "COMS309"
        private String section;      // "A1"
        private String meetingTime;  // "MWF 10:10-11:00"

        public ClassEnrollment(String classNum, String section, String meetingTime) {
            this.classNum = classNum;
            this.section = section;
            this.meetingTime = meetingTime;
        }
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
