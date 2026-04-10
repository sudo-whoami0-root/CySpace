package onetoone.Profiles;

import onetoone.Events.Events;
import onetoone.Events.EventsRepository;
import onetoone.Organizations.Organization;
import onetoone.Users.User;
import onetoone.Users.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserProfileService {

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EventsRepository eventsRepository;

    public UserProfile createProfileIfMissing(int userId) {
        User user = userRepository.findById(userId);
        if (user == null) {
            return null;
        }

        Optional<UserProfile> existing = userProfileRepository.findByUser_Id(userId);
        if (existing.isPresent()) {
            return existing.get();
        }

        UserProfile profile = new UserProfile();
        profile.setUser(user);
        profile.setUsername(user.getUsername());
        profile.setBio("");
        profile.setProfilePictureUrl(null);

        return userProfileRepository.save(profile);
    }

    public List<Map<String, Object>> getAllProfiles(Integer viewerUserId) {
        List<UserProfile> profiles = userProfileRepository.findAll();
        return profiles.stream()
                .map(profile -> buildProfileResponse(profile, viewerUserId))
                .collect(Collectors.toList());
    }

    public Map<String, Object> getProfileByUserId(int userId, Integer viewerUserId) {
        UserProfile profile = userProfileRepository.findByUser_Id(userId).orElse(null);
        if (profile == null) {
            profile = createProfileIfMissing(userId);
        }
        if (profile == null) {
            return null;
        }

        return buildProfileResponse(profile, viewerUserId);
    }

    public Map<String, Object> updateProfile(int userId, Map<String, Object> updates) {
        UserProfile profile = userProfileRepository.findByUser_Id(userId).orElse(null);
        if (profile == null) {
            profile = createProfileIfMissing(userId);
        }
        if (profile == null) {
            return null;
        }

        User user = profile.getUser();

        if (updates.containsKey("username") && updates.get("username") != null) {
            String newUsername = updates.get("username").toString();

            Optional<UserProfile> profileWithUsername = userProfileRepository.findByUsername(newUsername);
            if (profileWithUsername.isPresent() && profileWithUsername.get().getUser().getId() != userId) {
                throw new RuntimeException("Username already in use");
            }

            user.setUsername(newUsername);
            profile.setUsername(newUsername);
        }

        if (updates.containsKey("firstName") && updates.get("firstName") != null) {
            user.setFirstName(updates.get("firstName").toString());
        }

        if (updates.containsKey("lastName") && updates.get("lastName") != null) {
            user.setLastName(updates.get("lastName").toString());
        }

        if (updates.containsKey("email") && updates.get("email") != null) {
            user.setEmail(updates.get("email").toString());
        }

        if (updates.containsKey("bio")) {
            Object bio = updates.get("bio");
            profile.setBio(bio == null ? null : bio.toString());
        }

        if (updates.containsKey("profilePictureUrl")) {
            Object profilePictureUrl = updates.get("profilePictureUrl");
            profile.setProfilePictureUrl(profilePictureUrl == null ? null : profilePictureUrl.toString());
        }

        if (updates.containsKey("firstNameVisibility") && updates.get("firstNameVisibility") != null) {
            profile.setFirstNameVisibility(ProfileVisibility.valueOf(updates.get("firstNameVisibility").toString().toUpperCase()));
        }

        if (updates.containsKey("lastNameVisibility") && updates.get("lastNameVisibility") != null) {
            profile.setLastNameVisibility(ProfileVisibility.valueOf(updates.get("lastNameVisibility").toString().toUpperCase()));
        }

        if (updates.containsKey("usernameVisibility") && updates.get("usernameVisibility") != null) {
            profile.setUsernameVisibility(ProfileVisibility.valueOf(updates.get("usernameVisibility").toString().toUpperCase()));
        }

        if (updates.containsKey("emailVisibility") && updates.get("emailVisibility") != null) {
            profile.setEmailVisibility(ProfileVisibility.valueOf(updates.get("emailVisibility").toString().toUpperCase()));
        }

        if (updates.containsKey("bioVisibility") && updates.get("bioVisibility") != null) {
            profile.setBioVisibility(ProfileVisibility.valueOf(updates.get("bioVisibility").toString().toUpperCase()));
        }

        if (updates.containsKey("organizationsVisibility") && updates.get("organizationsVisibility") != null) {
            profile.setOrganizationsVisibility(ProfileVisibility.valueOf(updates.get("organizationsVisibility").toString().toUpperCase()));
        }

        if (updates.containsKey("createdEventsVisibility") && updates.get("createdEventsVisibility") != null) {
            profile.setCreatedEventsVisibility(ProfileVisibility.valueOf(updates.get("createdEventsVisibility").toString().toUpperCase()));
        }

        if (updates.containsKey("profilePictureVisibility") && updates.get("profilePictureVisibility") != null) {
            profile.setProfilePictureVisibility(ProfileVisibility.valueOf(updates.get("profilePictureVisibility").toString().toUpperCase()));
        }

        userRepository.save(user);
        userProfileRepository.save(profile);

        return buildProfileResponse(profile, userId);
    }

    private boolean canView(ProfileVisibility visibility, boolean isOwner) {
        return isOwner || visibility == ProfileVisibility.PUBLIC;
    }

    private Map<String, Object> buildProfileResponse(UserProfile profile, Integer viewerUserId) {
        User user = profile.getUser();
        boolean isOwner = viewerUserId != null && viewerUserId == user.getId();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("userId", user.getId());
        response.put("profileId", profile.getId());

        response.put("firstName", canView(profile.getFirstNameVisibility(), isOwner) ? user.getFirstName() : null);
        response.put("lastName", canView(profile.getLastNameVisibility(), isOwner) ? user.getLastName() : null);
        response.put("username", canView(profile.getUsernameVisibility(), isOwner) ? profile.getUsername() : null);
        response.put("email", canView(profile.getEmailVisibility(), isOwner) ? user.getEmail() : null);
        response.put("bio", canView(profile.getBioVisibility(), isOwner) ? profile.getBio() : null);
        response.put("profilePictureUrl", canView(profile.getProfilePictureVisibility(), isOwner) ? profile.getProfilePictureUrl() : null);

        if (canView(profile.getOrganizationsVisibility(), isOwner)) {
            Set<Organization> organizations = user.getOrganizations();
            List<Map<String, Object>> organizationList = organizations.stream().map(org -> {
                Map<String, Object> orgData = new LinkedHashMap<>();
                orgData.put("id", org.getId());
                orgData.put("name", org.getName());
                orgData.put("description", org.getDescription());
                return orgData;
            }).collect(Collectors.toList());

            response.put("organizations", organizationList);
        } else {
            response.put("organizations", null);
        }

        if (canView(profile.getCreatedEventsVisibility(), isOwner)) {
            List<Events> createdEvents = eventsRepository.findByCreator(user);
            List<Map<String, Object>> eventList = createdEvents.stream().map(event -> {
                Map<String, Object> eventData = new LinkedHashMap<>();
                eventData.put("eventId", event.getEventId());
                eventData.put("title", event.getTitle());
                eventData.put("description", event.getDescription());
                eventData.put("date", event.getDate());
                eventData.put("time", event.getTime());
                eventData.put("location", event.getLocation());
                eventData.put("creator", event.getCreator() != null ? event.getCreator().getUsername() : null);
                eventData.put("attending", event.getAttending());
                eventData.put("category", event.getCategory());
                eventData.put("organizationId", event.getOrganizationId());
                eventData.put("createdAt", event.getCreatedAt());
                return eventData;
            }).collect(Collectors.toList());

            response.put("createdEvents", eventList);
        } else {
            response.put("createdEvents", null);
        }

        Map<String, Object> visibility = new LinkedHashMap<>();
        visibility.put("firstNameVisibility", profile.getFirstNameVisibility());
        visibility.put("lastNameVisibility", profile.getLastNameVisibility());
        visibility.put("usernameVisibility", profile.getUsernameVisibility());
        visibility.put("emailVisibility", profile.getEmailVisibility());
        visibility.put("bioVisibility", profile.getBioVisibility());
        visibility.put("organizationsVisibility", profile.getOrganizationsVisibility());
        visibility.put("createdEventsVisibility", profile.getCreatedEventsVisibility());
        visibility.put("profilePictureVisibility", profile.getProfilePictureVisibility());

        response.put("visibility", visibility);

        return response;
    }
}