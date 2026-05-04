package onetoone;


import org.springframework.boot.test.context.SpringBootTest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.parsing.Parser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class test_coverage {

    //Aarivs Tests

    @LocalServerPort
    int port;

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
                .statusCode(200)
                .body("size()", equalTo(0));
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

        // 200 = Gemini responded; 500 = API key not configured or external service unavailable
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


}
