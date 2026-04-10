package onetoone.Profiles;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import onetoone.Users.User;

@Entity
@Table(name = "user_profiles")
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    @JsonIgnore
    private User user;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(length = 1000)
    private String bio;

    private String profilePictureUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProfileVisibility firstNameVisibility = ProfileVisibility.PUBLIC;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProfileVisibility lastNameVisibility = ProfileVisibility.PUBLIC;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProfileVisibility usernameVisibility = ProfileVisibility.PUBLIC;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProfileVisibility emailVisibility = ProfileVisibility.PRIVATE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProfileVisibility bioVisibility = ProfileVisibility.PUBLIC;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProfileVisibility organizationsVisibility = ProfileVisibility.PUBLIC;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProfileVisibility createdEventsVisibility = ProfileVisibility.PUBLIC;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProfileVisibility profilePictureVisibility = ProfileVisibility.PUBLIC;

    public UserProfile() {
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public String getUsername() {
        return username;
    }

    public String getBio() {
        return bio;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public ProfileVisibility getFirstNameVisibility() {
        return firstNameVisibility;
    }

    public ProfileVisibility getLastNameVisibility() {
        return lastNameVisibility;
    }

    public ProfileVisibility getUsernameVisibility() {
        return usernameVisibility;
    }

    public ProfileVisibility getEmailVisibility() {
        return emailVisibility;
    }

    public ProfileVisibility getBioVisibility() {
        return bioVisibility;
    }

    public ProfileVisibility getOrganizationsVisibility() {
        return organizationsVisibility;
    }

    public ProfileVisibility getCreatedEventsVisibility() {
        return createdEventsVisibility;
    }

    public ProfileVisibility getProfilePictureVisibility() {
        return profilePictureVisibility;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public void setProfilePictureUrl(String profilePictureUrl) {
        this.profilePictureUrl = profilePictureUrl;
    }

    public void setFirstNameVisibility(ProfileVisibility firstNameVisibility) {
        this.firstNameVisibility = firstNameVisibility;
    }

    public void setLastNameVisibility(ProfileVisibility lastNameVisibility) {
        this.lastNameVisibility = lastNameVisibility;
    }

    public void setUsernameVisibility(ProfileVisibility usernameVisibility) {
        this.usernameVisibility = usernameVisibility;
    }

    public void setEmailVisibility(ProfileVisibility emailVisibility) {
        this.emailVisibility = emailVisibility;
    }

    public void setBioVisibility(ProfileVisibility bioVisibility) {
        this.bioVisibility = bioVisibility;
    }

    public void setOrganizationsVisibility(ProfileVisibility organizationsVisibility) {
        this.organizationsVisibility = organizationsVisibility;
    }

    public void setCreatedEventsVisibility(ProfileVisibility createdEventsVisibility) {
        this.createdEventsVisibility = createdEventsVisibility;
    }

    public void setProfilePictureVisibility(ProfileVisibility profilePictureVisibility) {
        this.profilePictureVisibility = profilePictureVisibility;
    }
}