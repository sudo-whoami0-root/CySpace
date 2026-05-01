package onetoone;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.parsing.Parser;

import onetoone.Email.EmailService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.server.LocalServerPort;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class warrenSystemTest {

    @LocalServerPort
    int port;

    @MockBean
    private EmailService emailService;

    @BeforeEach
    public void setup() {
        RestAssured.port = port;

        /*
         * Some of this backend's endpoints return JSON data while labeling it
         * as text/plain. This makes REST Assured parse text/plain as JSON.
         */
        RestAssured.registerParser("text/plain", Parser.JSON);
    }

    private String uniqueUsername(String base) {
        return base + System.currentTimeMillis();
    }

    /*
     * Helper method so each test can create its own user.
     * Uses the simpler user JSON format that your backend is more likely to accept.
     */
    private int createUserAndReturnId(String username) {
        String email = username + "@iastate.edu";

        given()
                .contentType(ContentType.JSON)
                .body("""
                    {
                        "name": "%s",
                        "username": "%s",
                        "email": "%s",
                        "password": "password123"
                    }
                """.formatted(username, username, email))
                .when()
                .post("/users")
                .then()
                .statusCode(200)
                .body("message", anyOf(equalTo("success"), equalTo("user already exists")));

        return given()
                .queryParam("username", username)
                .queryParam("password", "password123")
                .when()
                .get("/users/search")
                .then()
                .statusCode(200)
                .body("username", equalTo(username))
                .extract()
                .path("id");
    }

    @Test
    public void profileOwnerCanSeePrivateFields() {
        String ownerUsername = uniqueUsername("profileOwnerVisibilityTest");
        int ownerId = createUserAndReturnId(ownerUsername);

        given()
                .contentType(ContentType.JSON)
                .body("""
                    {
                        "firstName": "PrivateFirst",
                        "lastName": "PrivateLast",
                        "bio": "Private bio text",
                        "firstNameVisibility": "PRIVATE",
                        "lastNameVisibility": "PRIVATE",
                        "emailVisibility": "PRIVATE",
                        "bioVisibility": "PRIVATE"
                    }
                """)
                .when()
                .put("/profiles/" + ownerId)
                .then()
                .statusCode(200)
                .body("firstName", equalTo("PrivateFirst"))
                .body("lastName", equalTo("PrivateLast"))
                .body("bio", equalTo("Private bio text"));

        given()
                .queryParam("viewerUserId", ownerId)
                .when()
                .get("/profiles/" + ownerId)
                .then()
                .statusCode(200)
                .body("userId", equalTo(ownerId))
                .body("firstName", equalTo("PrivateFirst"))
                .body("lastName", equalTo("PrivateLast"))
                .body("email", equalTo(ownerUsername + "@iastate.edu"))
                .body("bio", equalTo("Private bio text"));
    }

    @Test
    public void profilePrivateFieldsAreHiddenFromOtherUsers() {
        String ownerUsername = uniqueUsername("privateProfileOwnerTest");
        String viewerUsername = uniqueUsername("otherProfileViewerTest");

        int ownerId = createUserAndReturnId(ownerUsername);
        int viewerId = createUserAndReturnId(viewerUsername);

        given()
                .contentType(ContentType.JSON)
                .body("""
                    {
                        "firstName": "HiddenFirst",
                        "lastName": "HiddenLast",
                        "bio": "Hidden bio text",
                        "firstNameVisibility": "PRIVATE",
                        "lastNameVisibility": "PRIVATE",
                        "emailVisibility": "PRIVATE",
                        "bioVisibility": "PRIVATE"
                    }
                """)
                .when()
                .put("/profiles/" + ownerId)
                .then()
                .statusCode(200)
                .body("firstName", equalTo("HiddenFirst"))
                .body("lastName", equalTo("HiddenLast"))
                .body("bio", equalTo("Hidden bio text"));

        given()
                .queryParam("viewerUserId", viewerId)
                .when()
                .get("/profiles/" + ownerId)
                .then()
                .statusCode(200)
                .body("userId", equalTo(ownerId))
                .body("firstName", nullValue())
                .body("lastName", nullValue())
                .body("email", nullValue())
                .body("bio", nullValue());
    }

    @Test
    public void trendingEventsRanksHigherAttendanceEventFirst() {
        String creatorUsername = uniqueUsername("trendingEventCreatorTest");
        int creatorId = createUserAndReturnId(creatorUsername);

        int lowTrendEventId =
                given()
                        .contentType(ContentType.JSON)
                        .body("""
                            {
                                "title": "Low Attendance Trending Event",
                                "description": "This event should have a lower trend score",
                                "date": "2026-05-01",
                                "time": "17:00",
                                "location": "Ames",
                                "visibility": "PUBLIC",
                                "attending": 1,
                                "category": "SOCIAL"
                            }
                        """)
                        .when()
                        .post("/events/users/" + creatorId)
                        .then()
                        .statusCode(200)
                        .body("title", equalTo("Low Attendance Trending Event"))
                        .body("attending", equalTo(1))
                        .extract()
                        .path("eventId");

        int highTrendEventId =
                given()
                        .contentType(ContentType.JSON)
                        .body("""
                            {
                                "title": "High Attendance Trending Event",
                                "description": "This event should appear higher in trending",
                                "date": "2026-05-02",
                                "time": "18:00",
                                "location": "Parks Library",
                                "visibility": "PUBLIC",
                                "attending": 10,
                                "category": "ACADEMIC"
                            }
                        """)
                        .when()
                        .post("/events/users/" + creatorId)
                        .then()
                        .statusCode(200)
                        .body("title", equalTo("High Attendance Trending Event"))
                        .body("attending", equalTo(10))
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
                .body("size()", greaterThanOrEqualTo(2))
                .body("title", hasItems(
                        "High Attendance Trending Event",
                        "Low Attendance Trending Event"
                ))
                .body("eventId[0]", equalTo(highTrendEventId))
                .body("title[0]", equalTo("High Attendance Trending Event"))
                .body("attending[0]", equalTo(10))
                .body("trendScore[0]", greaterThan(0.0f));
    }

    @Test
    public void emailDeleteRequestSendsConfirmationAndInvalidTokenFails() {
        String username = uniqueUsername("emailDeleteTest");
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

        given()
                .queryParam("token", "000000")
                .when()
                .post("/users/delete/confirm")
                .then()
                .statusCode(400)
                .body(equalTo("Invalid Token"));
    }
}