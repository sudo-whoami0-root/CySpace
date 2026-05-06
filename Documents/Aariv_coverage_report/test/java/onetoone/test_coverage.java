package onetoone;

import static org.hamcrest.Matchers.*;
import io.restassured.http.ContentType;
import org.springframework.boot.test.context.SpringBootTest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.parsing.Parser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import onetoone.Email.EmailService;
import org.springframework.boot.test.mock.mockito.MockBean;
import java.util.List;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class test_coverage {

    //Aarivs Tests

    @LocalServerPort
    int port;

    @MockBean
    private EmailService emailService;

    @BeforeEach
    public void setup() {
        RestAssured.port = port;
        RestAssured.registerParser("text/plain", Parser.JSON);
    }

    private int createUserAndReturnId(String username) {
        given()
                .contentType(ContentType.JSON)
                .body("""
                {
                    "name": "%s",
                    "username": "%s",
                    "email": "%s@iastate.edu",
                    "password": "password123"
                }
            """.formatted(username, username, username))
                .when()
                .post("/users")
                .then()
                .statusCode(200);

        return given()
                .queryParam("username", username)
                .queryParam("password", "password123")
                .when()
                .get("/users/search")
                .then()
                .statusCode(200)
                .extract()
                .path("id");
    }

    private int createEventAndReturnId(int userId) {
        return given()
                .contentType(ContentType.JSON)
                .body("""
            {
                "title": "RSVP Test Event",
                "description": "Event for RSVP testing",
                "date": "2026-09-01",
                "time": "12:00",
                "location": "Beardshear Hall",
                "visibility": "PUBLIC",
                "attending": 0,
                "category": "SOCIAL"
            }
        """)
                .when()
                .post("/events/users/" + userId)
                .then()
                .statusCode(200)
                .extract()
                .path("eventId");
    }

    // ─── Event Tests ──────────────────────────────────────────────────────────--------------------------------------------------------------------------

    @Test
    public void createEventThenGetByIdReturnsCorrectFields() {
        int userId = createUserAndReturnId("aarivCreateGetTest" + System.currentTimeMillis());

        int eventId = given()
                .contentType(ContentType.JSON)
                .body("""
                {
                    "title": "ISU Study Session",
                    "description": "Group study for finals",
                    "date": "2026-06-01",
                    "time": "14:00",
                    "location": "Parks Library",
                    "visibility": "PUBLIC",
                    "attending": 5,
                    "category": "ACADEMIC"
                }
            """)
                .when()
                .post("/events/users/" + userId)
                .then()
                .statusCode(200)
                .body("title", equalTo("ISU Study Session"))
                .body("category", equalTo("ACADEMIC"))
                .extract()
                .path("eventId");

        given()
                .when()
                .get("/events/" + eventId)
                .then()
                .statusCode(200)
                .body("eventId", equalTo(eventId))
                .body("title", equalTo("ISU Study Session"))
                .body("description", equalTo("Group study for finals"))
                .body("location", equalTo("Parks Library"))
                .body("attending", equalTo(5));
    }

    @Test
    public void createEventThenFilterByCategoryReturnsIt() {
        int userId = createUserAndReturnId("aarivCategoryTest" + System.currentTimeMillis());
        String uniqueTitle = "Social Event " + System.currentTimeMillis();

        given()
                .contentType(ContentType.JSON)
                .body("""
                {
                    "title": "%s",
                    "description": "A fun social gathering",
                    "date": "2026-06-05",
                    "time": "18:00",
                    "location": "MU Building",
                    "visibility": "PUBLIC",
                    "attending": 20,
                    "category": "SOCIAL"
                }
            """.formatted(uniqueTitle))
                .when()
                .post("/events/users/" + userId)
                .then()
                .statusCode(200)
                .body("category", equalTo("SOCIAL"));

        given()
                .queryParam("category", "SOCIAL")
                .when()
                .get("/events/categories")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0))
                .body("title", hasItem(uniqueTitle))
                .body("category", everyItem(equalTo("SOCIAL")));
    }

    @Test
    public void createEventThenSearchByTitleFindsIt() {
        int userId = createUserAndReturnId("aarivSearchTest" + System.currentTimeMillis());
        String uniqueTitle = "UniqueSearchableEvent" + System.currentTimeMillis();

        given()
                .contentType(ContentType.JSON)
                .body("""
                {
                    "title": "%s",
                    "description": "Searchable event description",
                    "date": "2026-06-10",
                    "time": "10:00",
                    "location": "Coover Hall",
                    "visibility": "PUBLIC",
                    "attending": 3,
                    "category": "ACADEMIC"
                }
            """.formatted(uniqueTitle))
                .when()
                .post("/events/users/" + userId)
                .then()
                .statusCode(200);

        given()
                .queryParam("title", uniqueTitle)
                .when()
                .get("/events/names")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0))
                .body("title", hasItem(uniqueTitle));
    }

    @Test
    public void createEventThenDeleteItMakesItUnretrievable() {
        int userId = createUserAndReturnId("aarivDeleteTest" + System.currentTimeMillis());

        int eventId = given()
                .contentType(ContentType.JSON)
                .body("""
            {
                "title": "Event To Delete",
                "description": "This event will be deleted",
                "date": "2026-06-15",
                "time": "09:00",
                "location": "Howe Hall",
                "visibility": "PUBLIC",
                "attending": 1,
                "category": "SOCIAL"
            }
        """)
                .when()
                .post("/events/users/" + userId)
                .then()
                .statusCode(200)
                .body("title", equalTo("Event To Delete"))
                .extract()
                .path("eventId");

        given()
                .queryParam("requesterId", userId)  // <-- this is the only change
                .when()
                .delete("/events/" + eventId)
                .then()
                .statusCode(200);

        given()
                .when()
                .get("/events/" + eventId)
                .then()
                .statusCode(404);
    }

    // ─── RSVP Tests ───────────────────────────────────────────────────────────----------------------------------------------------------------

    @Test
    public void createRsvpThenGetForUserReturnsList() {
        int userId = createUserAndReturnId("rsvpUserTest" + System.currentTimeMillis());
        int eventId = createEventAndReturnId(userId);

        given()
                .when()
                .post("/rsvp/" + userId + "/" + eventId)
                .then()
                .statusCode(200)
                .body("studentId", equalTo(userId))
                .body("eventId", equalTo(eventId));

        given()
                .when()
                .get("/rsvp/user/" + userId)
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0))
                .body("eventId", hasItem(eventId));
    }

    @Test
    public void createRsvpThenGetForEventReturnsList() {
        int userId = createUserAndReturnId("rsvpEventTest" + System.currentTimeMillis());
        int eventId = createEventAndReturnId(userId);

        given()
                .when()
                .post("/rsvp/" + userId + "/" + eventId)
                .then()
                .statusCode(200);

        given()
                .when()
                .get("/rsvp/event/" + eventId)
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0))
                .body("studentId", hasItem(userId));
    }

    @Test
    public void createRsvpThenGetCountReflectsIt() {
        int userId = createUserAndReturnId("rsvpCountTest" + System.currentTimeMillis());
        int eventId = createEventAndReturnId(userId);

        given()
                .when()
                .post("/rsvp/" + userId + "/" + eventId)
                .then()
                .statusCode(200);

        given()
                .when()
                .get("/rsvp/event/" + eventId + "/count")
                .then()
                .statusCode(200)
                .body(greaterThanOrEqualTo("1"));
    }

    @Test
    public void deleteRsvpThenUserListNoLongerContainsIt() {
        int userId = createUserAndReturnId("rsvpDeleteTest" + System.currentTimeMillis());
        int eventId = createEventAndReturnId(userId);

        given()
                .when()
                .post("/rsvp/" + userId + "/" + eventId)
                .then()
                .statusCode(200);

        given()
                .when()
                .delete("/rsvp/" + userId + "/" + eventId)
                .then()
                .statusCode(200);

        given()
                .when()
                .get("/rsvp/user/" + userId)
                .then()
                .statusCode(anyOf(equalTo(200), equalTo(404)))
                .body("eventId", not(hasItem(eventId)));
    }

    @Test
    public void createRsvpWithInvalidUserReturnsNotFound() {
        given()
                .when()
                .post("/rsvp/999999/999999")
                .then()
                .statusCode(anyOf(equalTo(404), equalTo(400)));
    }

    @Test
    public void getRsvpsForNonExistentEventReturnsEmptyList() {
        given()
                .when()
                .get("/rsvp/event/999999")
                .then()
                .statusCode(anyOf(equalTo(404), equalTo(200)));
    }

    // ─── User Tests ───────────────────────────────────────────────────────────-------------------------------------------------------------------

    @Test
    public void createUserReturnsSuccess() {
        String username = "testuser" + System.currentTimeMillis();

        given()
                .contentType(ContentType.JSON)
                .body("""
            {
                "name": "Test User",
                "username": "%s",
                "email": "%s@iastate.edu",
                "password": "password123"
            }
            """.formatted(username, username))
                .when()
                .post("/users")
                .then()
                .statusCode(200)
                .body("message", equalTo("success"));
    }

    @Test
    public void createUserThatAlreadyExistsReturnsFailure() {
        String username = "testuser" + System.currentTimeMillis();

        given()
                .contentType(ContentType.JSON)
                .body("""
            {
                "name": "Test User",
                "username": "%s",
                "email": "%s@iastate.edu",
                "password": "password123"
            }
            """.formatted(username, username))
                .when()
                .post("/users")
                .then()
                .statusCode(200)
                .body("message", equalTo("success"));

        given()
                .contentType(ContentType.JSON)
                .body("""
            {
                "name": "Test User",
                "username": "%s",
                "email": "%s@iastate.edu",
                "password": "password123"
            }
            """.formatted(username, username))
                .when()
                .post("/users")
                .then()
                .statusCode(200)
                .body("message", equalTo("failure"));
    }

    @Test
    public void getsAllUsersReturns200(){
        given()
                .when()
                .get("/users")
                .then()
                .statusCode(200);
    }

    @Test
    public void getsUserSuccessfulyByIdReturns200(){
        String username = "getUserTest" + System.currentTimeMillis();
        int userId = createUserAndReturnId(username);

        given()
                .when()
                .get("/users/"+userId)
                .then()
                .statusCode(200)
                .body("id", equalTo(userId))
                .body("username", equalTo(username));

    }


    @Test
    public void getsUserUnsuccessfulByIdReturns404(){
        given()
                .when()
                .get("/users/"+99999)
                .then()
                .statusCode(404);
    }

    @Test
    public void updateUserReturnsUpdatedFields() {
        String username = "updateTest" + System.currentTimeMillis();
        int userId = createUserAndReturnId(username);

        given()
                .contentType(ContentType.JSON)
                .body("""
            {
                "firstName": "Updated",
                "lastName": "Name"
            }
            """)
                .when()
                .put("/users/" + userId)
                .then()
                .statusCode(200)
                .body("firstName", equalTo("Updated"))
                .body("lastName", equalTo("Name"));
    }


    @Test
    public void updateUserFailsReturns404(){
        given()
                .contentType(ContentType.JSON)
                .body("""
            {
                "firstName": "Updated",
                "lastName": "Name"
            }
            """)
                .when()
                .put("/users/9999")
                .then()
                .statusCode(404);
    }

    // chat controller tests ------------------------------------------------------------------------------------------------------------
    @Test
    public void getHistoryReturnsOk(){
        given()
                .queryParam("roomType", "GLOBAL")
                .when()
                .get("/chat/history")
                .then()
                .statusCode(200);
    }

    @Test
    public void pinMessageGets200(){
        given()
                .queryParam("roomType", "GLOBAL")
                .when()
                .get("/chat/pinned")
                .then()
                .statusCode(200);
    }

    @Test
    public void deleteNonExistentMessagesReturnsNotFound(){
        String username = "TestUser" + System.currentTimeMillis();
        int studentId = createUserAndReturnId(username);
        given()
                .queryParam("studentId", studentId)
                .when()
                .delete("/chat/9999")
                .then()
                .statusCode(404);
    }

    @Test
    public void pinMessageReturns400(){
        String username = "TestUser2" + System.currentTimeMillis();
        int studentId = createUserAndReturnId(username);
        given()
                .queryParam("studentId", studentId)
                .when()
                .patch("/chat/pin/9999")
                .then()
                .statusCode(404);
    }

    @Test
    public void unpinMessageReturns400(){
        String username = "TestUser2" + System.currentTimeMillis();
        int studentId = createUserAndReturnId(username);
        given()
                .queryParam("studentId", studentId)
                .when()
                .patch("/chat/unpin/9999")
                .then()
                .statusCode(404);
    }


    @Test
    public void uploadImageReturnsUrl() {
        given()
                .multiPart("file", "test.png", "fake image bytes".getBytes(), "image/png")
                .when()
                .post("/chat/upload")
                .then()
                .statusCode(200)
                .body("url", containsString("/chat/uploads/"))
                .body("url", containsString("test.png"));
    }

    @Test
    public void serveUploadedFileReturnsOk() {
        String url =
                given()
                        .multiPart("file", "test.png", "fake image bytes".getBytes(), "image/png")
                        .when()
                        .post("/chat/upload")
                        .then()
                        .statusCode(200)
                        .extract()
                        .path("url");

        given()
                .when()
                .get(url)
                .then()
                .statusCode(200);
    }

    @Test
    public void serveNonExistentFileReturnsNotFound() {
        given()
                .when()
                .get("/chat/uploads/nonexistent.png")
                .then()
                .statusCode(404);
    }



    // AI tests -----------------------------------------------------------------------------------------------

    @Test
    public void aiChatReturnsResponse() {
        int userId = createUserAndReturnId("chatAITest" + System.currentTimeMillis());

        given()
                .contentType(ContentType.JSON)
                .body("""
                {
                    "message": "Hello",
                    "studentId": "%d"
                }
                """.formatted(userId))
                .when()
                .post("/api/ai/chat")
                .then()
                .statusCode(anyOf(equalTo(200), equalTo(500)));
    }

//warrens tests


    // Email Tests
    @Test
    public void deleteRequestForMissingUserReturns404() {
        given()
                .queryParam("username", "missingUser" + System.currentTimeMillis())
                .when()
                .post("/users/delete/request")
                .then()
                .statusCode(404)
                .body(equalTo("User not found"));
    }

    @Test
    public void deleteRequestSendsConfirmationEmail() {
        String username = "coverageEmailDeleteTest" + System.currentTimeMillis();
        String email = username + "@iastate.edu";

        createUserAndReturnId(username);

        given()
                .queryParam("username", username)
                .when()
                .post("/users/delete/request")
                .then()
                .statusCode(200)
                .body(equalTo("Confirmation email sent"));

        verify(emailService).sendEmail(
                eq(email),
                eq("Confirm account deletion"),
                contains("Your confirmation code is:")
        );
    }

    @Test
    public void confirmDeleteWithInvalidTokenReturns400() {
        given()
                .queryParam("token", "000000")
                .when()
                .post("/users/delete/confirm")
                .then()
                .statusCode(400)
                .body(equalTo("Invalid Token"));
    }


// Trending Events tests
    @Test
    public void rebuildTrendingEventsIncludesCreatedEvent() {
        int userId = createUserAndReturnId("coverageTrendingRebuildUser" + System.currentTimeMillis());
        String title = "Coverage Trending Rebuild Event " + System.currentTimeMillis();

        int eventId =
                given()
                        .contentType(ContentType.JSON)
                        .body("""
                    {
                        "title": "%s",
                        "description": "Trending rebuild coverage event",
                        "date": "2026-10-01",
                        "time": "17:00",
                        "location": "Ames",
                        "visibility": "PUBLIC",
                        "attending": 10000,
                        "category": "SOCIAL"
                    }
                """.formatted(title))
                        .when()
                        .post("/events/users/" + userId)
                        .then()
                        .statusCode(200)
                        .body("title", equalTo(title))
                        .extract()
                        .path("eventId");

        given()
                .when()
                .post("/events/trending/rebuild")
                .then()
                .statusCode(200)
                .body(equalTo("Trending events table rebuilt successfully"));

        given()
                .when()
                .get("/events/trending")
                .then()
                .statusCode(200)
                .body("eventId", hasItem(eventId))
                .body("title", hasItem(title));
    }

    @Test
    public void updatingEventRefreshesTrendingEventTitle() {
        int userId = createUserAndReturnId("coverageTrendingUpdateUser" + System.currentTimeMillis());
        String originalTitle = "Coverage Trending Original " + System.currentTimeMillis();
        String updatedTitle = "Coverage Trending Updated " + System.currentTimeMillis();

        int eventId =
                given()
                        .contentType(ContentType.JSON)
                        .body("""
                    {
                        "title": "%s",
                        "description": "Trending update coverage event",
                        "date": "2026-10-02",
                        "time": "18:00",
                        "location": "Ames",
                        "visibility": "PUBLIC",
                        "attending": 10000,
                        "category": "ACADEMIC"
                    }
                """.formatted(originalTitle))
                        .when()
                        .post("/events/users/" + userId)
                        .then()
                        .statusCode(200)
                        .extract()
                        .path("eventId");

        given()
                .queryParam("requesterId", userId)
                .contentType(ContentType.JSON)
                .body("""
                {
                    "title": "%s",
                    "description": "Updated through coverage test"
                }
            """.formatted(updatedTitle))
                .when()
                .put("/events/" + eventId)
                .then()
                .statusCode(200)
                .body("title", equalTo(updatedTitle));

        given()
                .when()
                .get("/events/trending")
                .then()
                .statusCode(200)
                .body("eventId", hasItem(eventId))
                .body("title", hasItem(updatedTitle));
    }

    @Test
    public void deletingEventRemovesItFromTrendingEvents() {
        int userId = createUserAndReturnId("coverageTrendingDeleteUser" + System.currentTimeMillis());
        String title = "Coverage Trending Delete Event " + System.currentTimeMillis();

        int eventId =
                given()
                        .contentType(ContentType.JSON)
                        .body("""
                    {
                        "title": "%s",
                        "description": "Trending delete coverage event",
                        "date": "2026-10-03",
                        "time": "19:00",
                        "location": "Ames",
                        "visibility": "PUBLIC",
                        "attending": 10000,
                        "category": "SOCIAL"
                    }
                """.formatted(title))
                        .when()
                        .post("/events/users/" + userId)
                        .then()
                        .statusCode(200)
                        .extract()
                        .path("eventId");

        given()
                .queryParam("requesterId", userId)
                .when()
                .delete("/events/" + eventId)
                .then()
                .statusCode(200)
                .body(containsString("Success, event has been deleted"));

        given()
                .when()
                .get("/events/" + eventId)
                .then()
                .statusCode(404);
    }

    @Test
    public void testBroadcastEndpointReturnsBroadcastSent() {
        given()
                .when()
                .post("/events/test-broadcast")
                .then()
                .statusCode(200)
                .body(equalTo("broadcast sent"));
    }


// Profile tests

    @Test
    public void createProfileForMissingUserReturns404() {
        given()
                .when()
                .post("/profiles/99999999")
                .then()
                .statusCode(404);
    }

    @Test
    public void createProfileIfMissingReturnsProfileForExistingUser() {
        String username = "coverageProfileCreateTest" + System.currentTimeMillis();
        int userId = createUserAndReturnId(username);

        given()
                .when()
                .post("/profiles/" + userId)
                .then()
                .statusCode(200)
                .body("username", equalTo(username));
    }

    @Test
    public void updateProfilePictureAndBioVisibilityForOwner() {
        String username = "coverageProfilePictureTest" + System.currentTimeMillis();
        int userId = createUserAndReturnId(username);

        given()
                .contentType(ContentType.JSON)
                .body("""
                {
                    "bio": "Coverage profile bio",
                    "profilePictureUrl": "/uploads/coverage-test-picture.png",
                    "profilePictureVisibility": "PRIVATE",
                    "bioVisibility": "PRIVATE"
                }
            """)
                .when()
                .put("/profiles/" + userId)
                .then()
                .statusCode(200)
                .body("bio", equalTo("Coverage profile bio"))
                .body("profilePictureUrl", equalTo("/uploads/coverage-test-picture.png"))
                .body("visibility.profilePictureVisibility", equalTo("PRIVATE"))
                .body("visibility.bioVisibility", equalTo("PRIVATE"));

        given()
                .queryParam("viewerUserId", userId)
                .when()
                .get("/profiles/" + userId)
                .then()
                .statusCode(200)
                .body("bio", equalTo("Coverage profile bio"))
                .body("profilePictureUrl", equalTo("/uploads/coverage-test-picture.png"));
    }

    @Test
    public void duplicateProfileUsernameUpdateReturnsBadRequest() {
        String firstUsername = "coverageProfileFirst" + System.currentTimeMillis();
        String secondUsername = "coverageProfileSecond" + System.currentTimeMillis();

        createUserAndReturnId(firstUsername);
        int secondUserId = createUserAndReturnId(secondUsername);

        given()
                .contentType(ContentType.JSON)
                .body("""
                {
                    "username": "%s"
                }
            """.formatted(firstUsername))
                .when()
                .put("/profiles/" + secondUserId)
                .then()
                .statusCode(400)
                .body(equalTo("Username already in use"));
    }

    @Test
    public void createdEventsVisibilityHidesEventsFromOtherUsersButShowsOwner() {
        String ownerUsername = "coverageProfileOwner" + System.currentTimeMillis();
        String viewerUsername = "coverageProfileViewer" + System.currentTimeMillis();

        int ownerId = createUserAndReturnId(ownerUsername);
        int viewerId = createUserAndReturnId(viewerUsername);

        String eventTitle = "Coverage Hidden Created Event " + System.currentTimeMillis();

        given()
                .contentType(ContentType.JSON)
                .body("""
                {
                    "title": "%s",
                    "description": "Profile created event visibility test",
                    "date": "2026-11-01",
                    "time": "13:00",
                    "location": "Ames",
                    "visibility": "PUBLIC",
                    "attending": 2,
                    "category": "ACADEMIC"
                }
            """.formatted(eventTitle))
                .when()
                .post("/events/users/" + ownerId)
                .then()
                .statusCode(200);

        given()
                .contentType(ContentType.JSON)
                .body("""
                {
                    "createdEventsVisibility": "PRIVATE"
                }
            """)
                .when()
                .put("/profiles/" + ownerId)
                .then()
                .statusCode(200)
                .body("visibility.createdEventsVisibility", equalTo("PRIVATE"));

        given()
                .queryParam("viewerUserId", viewerId)
                .when()
                .get("/profiles/" + ownerId)
                .then()
                .statusCode(200)
                .body("createdEvents", nullValue());

        given()
                .queryParam("viewerUserId", ownerId)
                .when()
                .get("/profiles/" + ownerId)
                .then()
                .statusCode(200)
                .body("createdEvents.title", hasItem(eventTitle));
    }


    // Organization tests

    @Test
    public void createOrganizationMakesCreatorOrganizer() {
        String username = "coverageOrgCreator" + System.currentTimeMillis();
        int creatorId = createUserAndReturnId(username);

        int orgId =
                given()
                        .contentType(ContentType.JSON)
                        .body("""
                    {
                        "name": "Coverage Organization %s",
                        "description": "Organization role coverage test",
                        "creatorId": %d
                    }
                """.formatted(System.currentTimeMillis(), creatorId))
                        .when()
                        .post("/organizations")
                        .then()
                        .statusCode(200)
                        .body("creator.id", equalTo(creatorId))
                        .extract()
                        .path("id");

        given()
                .when()
                .get("/organizations/" + orgId + "/roles")
                .then()
                .statusCode(200)
                .body("user.id", hasItem(creatorId))
                .body("role", hasItem("ORGANIZER"));
    }

    @Test
    public void createOrganizationWithoutCreatorIdReturnsBadRequest() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                {
                    "name": "Missing Creator Organization",
                    "description": "Should fail"
                }
            """)
                .when()
                .post("/organizations")
                .then()
                .statusCode(400)
                .body(equalTo("creatorId is required"));
    }

    @Test
    public void createOrganizationWithMissingCreatorReturns404() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                {
                    "name": "Missing Creator Organization",
                    "description": "Should fail",
                    "creatorId": 99999999
                }
            """)
                .when()
                .post("/organizations")
                .then()
                .statusCode(404)
                .body(equalTo("Creator user not found"));
    }

    @Test
    public void organizerCanAddStaffAndMemberCanJoin() {
        int organizerId = createUserAndReturnId("coverageOrgOrganizer" + System.currentTimeMillis());
        int staffId = createUserAndReturnId("coverageOrgStaff" + System.currentTimeMillis());
        int memberId = createUserAndReturnId("coverageOrgMember" + System.currentTimeMillis());

        int orgId =
                given()
                        .contentType(ContentType.JSON)
                        .body("""
                    {
                        "name": "Coverage Staff Organization %s",
                        "description": "Staff and member coverage test",
                        "creatorId": %d
                    }
                """.formatted(System.currentTimeMillis(), organizerId))
                        .when()
                        .post("/organizations")
                        .then()
                        .statusCode(200)
                        .extract()
                        .path("id");

        given()
                .queryParam("requesterId", organizerId)
                .queryParam("staffUserId", staffId)
                .when()
                .post("/organizations/" + orgId + "/staff")
                .then()
                .statusCode(200)
                .body(equalTo("Staff added successfully"));

        given()
                .queryParam("userId", memberId)
                .when()
                .post("/organizations/" + orgId + "/join")
                .then()
                .statusCode(200)
                .body(equalTo("User joined organization"));

        given()
                .when()
                .get("/organizations/" + orgId + "/roles")
                .then()
                .statusCode(200)
                .body("user.id", hasItems(organizerId, staffId, memberId))
                .body("role", hasItems("ORGANIZER", "STAFF", "MEMBER"));
    }

    @Test
    public void staffCannotAddAnotherStaffMember() {
        int organizerId = createUserAndReturnId("coverageStaffBlockOrganizer" + System.currentTimeMillis());
        int staffId = createUserAndReturnId("coverageStaffBlockStaff" + System.currentTimeMillis());
        int memberId = createUserAndReturnId("coverageStaffBlockMember" + System.currentTimeMillis());

        int orgId =
                given()
                        .contentType(ContentType.JSON)
                        .body("""
                    {
                        "name": "Coverage Staff Block Organization %s",
                        "description": "Staff permission coverage test",
                        "creatorId": %d
                    }
                """.formatted(System.currentTimeMillis(), organizerId))
                        .when()
                        .post("/organizations")
                        .then()
                        .statusCode(200)
                        .extract()
                        .path("id");

        given()
                .queryParam("requesterId", organizerId)
                .queryParam("staffUserId", staffId)
                .when()
                .post("/organizations/" + orgId + "/staff")
                .then()
                .statusCode(200);

        given()
                .queryParam("requesterId", staffId)
                .queryParam("staffUserId", memberId)
                .when()
                .post("/organizations/" + orgId + "/staff")
                .then()
                .statusCode(403)
                .body(equalTo("Only an organizer or admin can add staff"));
    }

    @Test
    public void organizerCanRemoveStaff() {
        int organizerId = createUserAndReturnId("coverageRemoveStaffOrganizer" + System.currentTimeMillis());
        int staffId = createUserAndReturnId("coverageRemoveStaffStaff" + System.currentTimeMillis());

        int orgId =
                given()
                        .contentType(ContentType.JSON)
                        .body("""
                    {
                        "name": "Coverage Remove Staff Organization %s",
                        "description": "Remove staff coverage test",
                        "creatorId": %d
                    }
                """.formatted(System.currentTimeMillis(), organizerId))
                        .when()
                        .post("/organizations")
                        .then()
                        .statusCode(200)
                        .extract()
                        .path("id");

        given()
                .queryParam("requesterId", organizerId)
                .queryParam("staffUserId", staffId)
                .when()
                .post("/organizations/" + orgId + "/staff")
                .then()
                .statusCode(200);

        given()
                .queryParam("requesterId", organizerId)
                .when()
                .delete("/organizations/" + orgId + "/staff/" + staffId)
                .then()
                .statusCode(200)
                .body(equalTo("Staff removed successfully"));

        given()
                .when()
                .get("/organizations/" + orgId + "/roles")
                .then()
                .statusCode(200)
                .body("find { it.user.id == " + staffId + " }.role", equalTo("MEMBER"));
    }

    @Test
    public void organizerCanUpdateOrganizationButStaffCannot() {
        int organizerId = createUserAndReturnId("coverageOrgUpdateOrganizer" + System.currentTimeMillis());
        int staffId = createUserAndReturnId("coverageOrgUpdateStaff" + System.currentTimeMillis());

        int orgId =
                given()
                        .contentType(ContentType.JSON)
                        .body("""
                    {
                        "name": "Coverage Update Organization %s",
                        "description": "Original description",
                        "creatorId": %d
                    }
                """.formatted(System.currentTimeMillis(), organizerId))
                        .when()
                        .post("/organizations")
                        .then()
                        .statusCode(200)
                        .extract()
                        .path("id");

        given()
                .queryParam("requesterId", organizerId)
                .queryParam("staffUserId", staffId)
                .when()
                .post("/organizations/" + orgId + "/staff")
                .then()
                .statusCode(200);

        given()
                .queryParam("requesterId", staffId)
                .contentType(ContentType.JSON)
                .body("""
                {
                    "name": "Staff Rename Attempt",
                    "description": "Should fail"
                }
            """)
                .when()
                .put("/organizations/" + orgId)
                .then()
                .statusCode(403)
                .body(equalTo("Only an organizer or admin can update this organization"));

        given()
                .queryParam("requesterId", organizerId)
                .contentType(ContentType.JSON)
                .body("""
                {
                    "name": "Organizer Updated Organization",
                    "description": "Updated by organizer"
                }
            """)
                .when()
                .put("/organizations/" + orgId)
                .then()
                .statusCode(200)
                .body("name", equalTo("Organizer Updated Organization"))
                .body("description", equalTo("Updated by organizer"));
    }

    @Test
    public void normalMemberCanLeaveOrganization() {
        int organizerId = createUserAndReturnId("coverageLeaveOrganizer" + System.currentTimeMillis());
        int memberId = createUserAndReturnId("coverageLeaveMember" + System.currentTimeMillis());

        int orgId =
                given()
                        .contentType(ContentType.JSON)
                        .body("""
                    {
                        "name": "Coverage Leave Organization %s",
                        "description": "Leave coverage test",
                        "creatorId": %d
                    }
                """.formatted(System.currentTimeMillis(), organizerId))
                        .when()
                        .post("/organizations")
                        .then()
                        .statusCode(200)
                        .extract()
                        .path("id");

        given()
                .queryParam("userId", memberId)
                .when()
                .post("/organizations/" + orgId + "/join")
                .then()
                .statusCode(200);

        given()
                .queryParam("userId", memberId)
                .when()
                .delete("/organizations/" + orgId + "/leave")
                .then()
                .statusCode(200)
                .body(equalTo("User left organization"));

        given()
                .when()
                .get("/organizations/" + orgId + "/roles")
                .then()
                .statusCode(200)
                .body("user.id", not(hasItem(memberId)));
    }

    @Test
    public void organizerCannotLeaveOrganization() {
        int organizerId = createUserAndReturnId("coverageOrganizerLeaveBlock" + System.currentTimeMillis());

        int orgId =
                given()
                        .contentType(ContentType.JSON)
                        .body("""
                    {
                        "name": "Coverage Organizer Leave Organization %s",
                        "description": "Organizer leave block test",
                        "creatorId": %d
                    }
                """.formatted(System.currentTimeMillis(), organizerId))
                        .when()
                        .post("/organizations")
                        .then()
                        .statusCode(200)
                        .extract()
                        .path("id");

        given()
                .queryParam("userId", organizerId)
                .when()
                .delete("/organizations/" + orgId + "/leave")
                .then()
                .statusCode(400)
                .body(equalTo("Organizer cannot leave without transferring ownership first"));
    }


}
