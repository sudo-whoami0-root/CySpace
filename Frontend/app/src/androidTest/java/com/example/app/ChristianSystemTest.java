package com.example.app;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.hasSibling;
import static androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom;
import static androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;
import static org.junit.Assert.assertTrue;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;
import androidx.test.espresso.Espresso;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.espresso.matcher.ViewMatchers.Visibility;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.TypeSafeMatcher;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class ChristianSystemTest {

    private static final String USERNAME = "JarMuser";
    private static final String PASSWORD = "jarPass";

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    private void login() {
        onView(withId(R.id.button)).perform(click());
        onView(withId(R.id.username_edit)).perform(typeText(USERNAME), closeSoftKeyboard());
        onView(withId(R.id.password_edit)).perform(typeText(PASSWORD), closeSoftKeyboard());
        onView(withId(R.id.loginBtn)).perform(click());
        sleep(2000);
    }

    private void createEvent(String title, String description, String location,
                             boolean isSocial) {
        onView(withId(R.id.btnCreateEvent)).perform(scrollTo(), click());
        sleep(500);
        onView(withId(R.id.inputTitle)).perform(typeText(title), closeSoftKeyboard());
        onView(withId(R.id.inputDescription)).perform(typeText(description), closeSoftKeyboard());
        onView(withId(R.id.inputLocation)).perform(typeText(location), closeSoftKeyboard());
        if (isSocial) {
            onView(withId(R.id.createTabSocial)).perform(click());
        }
        onView(withId(R.id.btnPostEvent)).perform(click());
        sleep(500);
        onView(withText("SKIP")).inRoot(isDialog()).perform(click());
        sleep(2000);
    }

    private void deleteEvent(String title) {
        onView(eventCardWithTitle(title)).perform(scrollTo(), click());
        sleep(500);
        onView(withId(R.id.btnDeleteEvent)).perform(click());
        sleep(2000);
    }

    @Test
    public void testLoginNavigatesToHome() {
        login();
        onView(withId(R.id.tabHome)).check(matches(isDisplayed()));
        onView(withId(R.id.tabHangout)).check(matches(isDisplayed()));
        onView(withId(R.id.tabEvents)).check(matches(isDisplayed()));
    }

    @Test
    public void testNavigateToHangoutShowsChatInput() {
        login();
        onView(withId(R.id.tabHangout)).perform(click());
        sleep(1500);
        onView(withId(R.id.messageInput)).check(matches(isDisplayed()));
        onView(withId(R.id.sendButton)).check(matches(isDisplayed()));
    }

    @Test
    public void testNavigateToEventsShowsEventsList() {
        login();
        onView(withId(R.id.tabEvents)).perform(click());
        sleep(1500);
        onView(withId(R.id.eventsContainer)).check(matches(isDisplayed()));
    }

//    @Test
//    public void testFullDemoFlow() {
//        login();
//        onView(withId(R.id.tabEvents)).perform(click());
//        sleep(1500);
//
//        int suffix = (int) (Math.random() * 100000);
//        String title       = "Test Event - #" + suffix;
//        String description = "Test description";
//        String location    = "Test location";
//
//        // CREATE
//        onView(withId(R.id.btnCreateEvent)).perform(click());
//        sleep(500);
//        onView(withId(R.id.inputTitle)).perform(typeText(title), closeSoftKeyboard());
//        onView(withId(R.id.inputDescription)).perform(typeText(description), closeSoftKeyboard());
//        onView(withId(R.id.inputLocation)).perform(typeText(location), closeSoftKeyboard());
//        onView(withId(R.id.btnPostEvent)).perform(click());
//        sleep(500);
//        onView(withText("SKIP")).inRoot(isDialog()).perform(click());
//        sleep(2000);
//
//        // READ
//        onView(eventCardWithTitle(title)).perform(scrollTo());
//        onView(eventCardWithTitle(title)).check(matches(isDisplayed()));
//        onView(eventCardWithTitle(title)).perform(click());
//        sleep(500);
//        onView(withId(R.id.dialogTitle)).check(matches(withText(title)));
//
//        // EDIT
//        String editedTitle       = "EDITED: " + title;
//        String editedDescription = "EDITED: " + description;
//        String editedLocation    = "EDITED: " + location;
//
//        onView(withId(R.id.btnEditEvent)).perform(click());
//        sleep(500);
//        onView(withId(R.id.inputTitle)).perform(replaceText(editedTitle), closeSoftKeyboard());
//        onView(withId(R.id.inputDescription)).perform(replaceText(editedDescription), closeSoftKeyboard());
//        onView(withId(R.id.inputLocation)).perform(replaceText(editedLocation), closeSoftKeyboard());
//        onView(withId(R.id.btnPostEvent)).perform(click());
//
//        sleep(4000);
//
//        onView(eventCardWithTitle(editedTitle)).perform(scrollTo());
//        onView(eventCardWithTitle(editedTitle)).check(matches(isDisplayed()));
//
//        onView(withId(R.id.searchInput))
//                .perform(scrollTo(), typeText(editedTitle), closeSoftKeyboard());
//        sleep(500);
//
//        // RSVP
//        onView(eventCardWithTitle(editedTitle)).perform(click());
//        sleep(500);
//        onView(withId(R.id.btnLockIn)).perform(click());
//        sleep(1000);
//        onView(withText("SKIP")).inRoot(isDialog()).perform(click());
//        sleep(2000);
//
//        // VERIFY
//        onView(withId(R.id.btnViewAttending)).perform(click());
//        sleep(1500);
//        onView(cardWithTitleIn(R.id.attendingContainer, editedTitle))
//                .check(matches(withEffectiveVisibility(Visibility.VISIBLE)));
//
//        Espresso.closeSoftKeyboard();
//        sleep(500);
//        onView(withId(R.id.btnCloseAttendingBottom))
//                .inRoot(isDialog())
//                .perform(click());
//        sleep(500);
//
//        // HANGOUTS — Global
//        onView(withId(R.id.tabHangout)).perform(click());
//        sleep(4000);
//        onView(withId(R.id.messageInput)).perform(typeText("Testing 123"), closeSoftKeyboard());
//        onView(withId(R.id.sendButton)).perform(click());
//        sleep(1500);
//
//        // HANGOUTS — Clubs
//        onView(withId(R.id.scopeClubs)).perform(click());
//        sleep(2500);
//        onView(firstCardIn(R.id.attendingContainer)).perform(click());
//        sleep(2000);
//        onView(withId(R.id.messageInput)).perform(typeText("Testing 123"), closeSoftKeyboard());
//        onView(withId(R.id.sendButton)).perform(click());
//        sleep(1500);
//
//        // HANGOUTS — Events
//        onView(withId(R.id.scopeEvents)).perform(click());
//        sleep(2500);
//        onView(cardWithTitleIn(R.id.attendingContainer, editedTitle))
//                .perform(scrollTo(), click());
//        sleep(2000);
//        onView(withId(R.id.messageInput)).perform(typeText("Testing 123"), closeSoftKeyboard());
//        onView(withId(R.id.sendButton)).perform(click());
//        sleep(1500);
//
//        // CLEANUP
//        onView(withId(R.id.tabEvents)).perform(click());
//        sleep(1500);
//        onView(withId(R.id.btnViewAttending)).perform(click());
//        sleep(1500);
//        onView(removeBtnFor(editedTitle)).perform(scrollTo(), click());
//        sleep(1500);
//        onView(cardWithTitleIn(R.id.attendingContainer, editedTitle))
//                .check(doesNotExist());
//
//        Espresso.closeSoftKeyboard();
//        sleep(500);
//        onView(withId(R.id.btnCloseAttendingBottom))
//                .inRoot(isDialog())
//                .perform(click());
//        sleep(500);
//
//        // FINAL VERIFICATION
//        onView(withId(R.id.tabHangout)).perform(click());
//        sleep(4000);
//        onView(withId(R.id.scopeEvents)).perform(click());
//        sleep(2500);
//        onView(cardWithTitleIn(R.id.attendingContainer, editedTitle))
//                .check(doesNotExist());
//
//        Espresso.closeSoftKeyboard();
//        sleep(500);
//        onView(withId(R.id.btnCloseAttendingBottom))
//                .inRoot(isDialog())
//                .perform(click());
//        sleep(500);
//
//        // DELETE
//        onView(withId(R.id.tabEvents)).perform(click());
//        sleep(1500);
//        onView(withId(R.id.searchInput))
//                .perform(scrollTo(), replaceText(editedTitle), closeSoftKeyboard());
//        sleep(500);
//        onView(eventCardWithTitle(editedTitle)).perform(scrollTo(), click());
//        sleep(500);
//        onView(withId(R.id.btnDeleteEvent)).perform(click());
//        sleep(2000);
//        onView(eventCardWithTitle(editedTitle)).check(doesNotExist());
//    }

    @Test
    public void testEventCrudFlow() {
        login();
        onView(withId(R.id.tabEvents)).perform(click());
        sleep(1500);

        int suffix = (int) (Math.random() * 100000);
        String title       = "CRUD Event - #" + suffix;
        String description = "CRUD description";
        String location    = "CRUD location";

        // CREATE
        onView(withId(R.id.btnCreateEvent)).perform(click());
        sleep(500);
        onView(withId(R.id.inputTitle)).perform(typeText(title), closeSoftKeyboard());
        onView(withId(R.id.inputDescription)).perform(typeText(description), closeSoftKeyboard());
        onView(withId(R.id.inputLocation)).perform(typeText(location), closeSoftKeyboard());
        onView(withId(R.id.btnPostEvent)).perform(click());
        sleep(500);
        onView(withText("SKIP")).inRoot(isDialog()).perform(click());
        sleep(2000);

        // READ
        onView(eventCardWithTitle(title)).perform(scrollTo());
        onView(eventCardWithTitle(title)).check(matches(isDisplayed()));
        onView(eventCardWithTitle(title)).perform(click());
        sleep(500);
        onView(withId(R.id.dialogTitle)).check(matches(withText(title)));

        // EDIT
        String editedTitle       = "EDITED: " + title;
        String editedDescription = "EDITED: " + description;
        String editedLocation    = "EDITED: " + location;

        onView(withId(R.id.btnEditEvent)).perform(click());
        sleep(500);
        onView(withId(R.id.inputTitle)).perform(replaceText(editedTitle), closeSoftKeyboard());
        onView(withId(R.id.inputDescription)).perform(replaceText(editedDescription), closeSoftKeyboard());
        onView(withId(R.id.inputLocation)).perform(replaceText(editedLocation), closeSoftKeyboard());
        onView(withId(R.id.btnPostEvent)).perform(click());
        sleep(2000);

        onView(eventCardWithTitle(editedTitle)).perform(scrollTo());
        onView(eventCardWithTitle(editedTitle)).check(matches(isDisplayed()));

        onView(withId(R.id.searchInput))
                .perform(scrollTo(), typeText(editedTitle), closeSoftKeyboard());
        sleep(500);

        // RSVP
        onView(eventCardWithTitle(editedTitle)).perform(click());
        sleep(500);
        onView(withId(R.id.btnLockIn)).perform(click());
        sleep(1000);
        onView(withText("SKIP")).inRoot(isDialog()).perform(click());
        sleep(2000);

        // REMOVE RSVP
        onView(withId(R.id.btnViewAttending)).perform(click());
        sleep(1500);
        onView(removeBtnFor(editedTitle)).perform(scrollTo(), click());
        sleep(1500);
        onView(cardWithTitleIn(R.id.attendingContainer, editedTitle))
                .check(doesNotExist());

        Espresso.closeSoftKeyboard();
        sleep(500);
        onView(withId(R.id.btnCloseAttendingBottom))
                .inRoot(isDialog())
                .perform(click());
        sleep(500);

        // DELETE
        onView(eventCardWithTitle(editedTitle)).perform(scrollTo(), click());
        sleep(500);
        onView(withId(R.id.btnDeleteEvent)).perform(click());
        sleep(2000);
        onView(eventCardWithTitle(editedTitle)).check(doesNotExist());
    }

    @Test
    public void testCreatedEventShowsCreatorRow() {
        login();
        onView(withId(R.id.tabEvents)).perform(click());
        sleep(1500);

        int suffix = (int) (Math.random() * 100000);
        String title = "Creator Row Test - #" + suffix;

        onView(withId(R.id.btnCreateEvent)).perform(click());
        sleep(500);
        onView(withId(R.id.inputTitle)).perform(typeText(title), closeSoftKeyboard());
        onView(withId(R.id.inputDescription)).perform(typeText("creator row test"), closeSoftKeyboard());
        onView(withId(R.id.inputLocation)).perform(typeText("test loc"), closeSoftKeyboard());
        onView(withId(R.id.btnPostEvent)).perform(click());
        sleep(500);
        onView(withText("SKIP")).inRoot(isDialog()).perform(click());
        sleep(2000);

        onView(withId(R.id.searchInput))
                .perform(scrollTo(), typeText(title), closeSoftKeyboard());
        sleep(500);

        onView(eventCardWithTitle(title)).perform(scrollTo());
        onView(creatorRowForCard(title))
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE)));
        onView(creatorNameForCard(title))
                .check(matches(withText(USERNAME)));

        onView(eventCardWithTitle(title)).perform(click());
        sleep(500);
        onView(withId(R.id.btnDeleteEvent)).perform(click());
        sleep(2000);
    }

    @Test
    public void testIsuEventHidesCreatorRow() {
        login();
        onView(withId(R.id.tabEvents)).perform(click());
        sleep(1500);

        onView(withId(R.id.tabIsu)).perform(click());
        sleep(3000);

        onView(allOf(
                withId(R.id.eventCreatorRow),
                isDescendantOfA(firstCardIn(R.id.eventsContainer))))
                .check(matches(withEffectiveVisibility(Visibility.GONE)));
    }

    @Test
    public void testCategoryTabsFilterEvents() {
        login();
        onView(withId(R.id.tabEvents)).perform(click());
        sleep(1500);

        int suffix = (int) (Math.random() * 100000);
        String acadTitle = "AcadTab Test - #" + suffix;
        String socTitle  = "SocTab Test - #" + suffix;

        createEvent(acadTitle, "academic body", "loc", false);
        createEvent(socTitle,  "social body",   "loc", true);

        onView(withId(R.id.searchInput))
                .perform(scrollTo(), typeText(socTitle), closeSoftKeyboard());
        sleep(500);
        onView(eventCardWithTitle(socTitle)).check(doesNotExist());

        onView(withId(R.id.searchInput))
                .perform(scrollTo(), replaceText(""), closeSoftKeyboard());
        sleep(500);
        onView(withId(R.id.tabSocial)).perform(scrollTo(), click());
        sleep(500);
        onView(withId(R.id.searchInput))
                .perform(scrollTo(), typeText(acadTitle), closeSoftKeyboard());
        sleep(500);
        onView(eventCardWithTitle(acadTitle)).check(doesNotExist());

        onView(withId(R.id.searchInput))
                .perform(scrollTo(), replaceText(socTitle), closeSoftKeyboard());
        sleep(500);
        onView(eventCardWithTitle(socTitle)).perform(scrollTo());
        onView(eventCardWithTitle(socTitle))
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE)));

        deleteEvent(socTitle);
        onView(withId(R.id.tabAcademic)).perform(scrollTo(), click());
        sleep(500);
        onView(withId(R.id.searchInput))
                .perform(scrollTo(), replaceText(acadTitle), closeSoftKeyboard());
        sleep(500);
        deleteEvent(acadTitle);
    }

    @Test
    public void testSearchInputFiltersByTitle() {
        login();
        onView(withId(R.id.tabEvents)).perform(click());
        sleep(1500);

        int suffix = (int) (Math.random() * 100000);
        String marker = "TUNIQ" + suffix;
        String title  = "TitleSearch " + marker;
        String desc   = "generic body text";

        createEvent(title, desc, "loc", false);

        onView(withId(R.id.searchInput))
                .perform(scrollTo(), typeText(marker), closeSoftKeyboard());
        sleep(500);
        onView(eventCardWithTitle(title))
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE)));

        onView(withId(R.id.searchInput))
                .perform(scrollTo(), replaceText("ZZZZ_NO_MATCH"), closeSoftKeyboard());
        sleep(500);
        onView(eventCardWithTitle(title)).check(doesNotExist());

        onView(withId(R.id.searchInput))
                .perform(scrollTo(), replaceText(title), closeSoftKeyboard());
        sleep(500);
        deleteEvent(title);
    }

    @Test
    public void testSearchInputFiltersByDescription() {
        login();
        onView(withId(R.id.tabEvents)).perform(click());
        sleep(2000);

        int suffix = (int) (Math.random() * 100000);
        String descMarker = "DMARK" + suffix;
        String title      = "DescSearch Event " + suffix;
        String desc       = "body containing " + descMarker + " marker";

        createEvent(title, desc, "loc", false);

        onView(withId(R.id.searchInput))
                .perform(scrollTo(), typeText(descMarker), closeSoftKeyboard());
        sleep(2000);
        onView(eventCardWithTitle(title))
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE)));

        onView(withId(R.id.searchInput))
                .perform(scrollTo(), replaceText(title), closeSoftKeyboard());
        sleep(500);
        deleteEvent(title);
    }

    @Test
    public void testClearingSearchRestoresList() {
        login();
        onView(withId(R.id.tabEvents)).perform(click());
        sleep(1500);

        int suffix = (int) (Math.random() * 100000);
        String title = "ClearSearch Event " + suffix;

        createEvent(title, "desc", "loc", false);

        onView(withId(R.id.searchInput))
                .perform(scrollTo(), typeText("ZZZZ_NO_MATCH"), closeSoftKeyboard());
        sleep(500);
        onView(eventCardWithTitle(title)).check(doesNotExist());

        onView(withId(R.id.searchInput))
                .perform(scrollTo(), replaceText(""), closeSoftKeyboard());
        sleep(500);
        onView(eventCardWithTitle(title)).perform(scrollTo());
        onView(eventCardWithTitle(title))
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE)));

        onView(withId(R.id.searchInput))
                .perform(scrollTo(), replaceText(title), closeSoftKeyboard());
        sleep(500);
        deleteEvent(title);
    }

    @Test
    public void testIsuTabLoadsCards() {
        login();
        onView(withId(R.id.tabEvents)).perform(click());
        sleep(1500);
        onView(withId(R.id.tabIsu)).perform(scrollTo(), click());
        sleep(3000);

        onView(firstCardIn(R.id.eventsContainer))
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE)));
    }

    @Test
    public void testIsuEventCardOpensReadOnlyDialog() {
        login();
        onView(withId(R.id.tabEvents)).perform(click());
        sleep(1500);
        onView(withId(R.id.tabIsu)).perform(scrollTo(), click());
        sleep(3000);

        onView(firstCardIn(R.id.eventsContainer)).perform(scrollTo(), click());
        sleep(800);

        onView(withId(R.id.dialogTitle))
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE)));
        onView(withId(R.id.btnIsuPage))
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE)));
        onView(withId(R.id.btnEditEvent))
                .check(matches(withEffectiveVisibility(Visibility.GONE)));
        onView(withId(R.id.btnDeleteEvent))
                .check(matches(withEffectiveVisibility(Visibility.GONE)));

        onView(withId(R.id.btnClose)).perform(click());
        sleep(500);
    }

    @Test
    public void testIsuRsvpAddsToAttending() {
        login();
        onView(withId(R.id.tabEvents)).perform(click());
        sleep(1500);
        onView(withId(R.id.tabIsu)).perform(scrollTo(), click());
        sleep(3000);

        onView(allOf(
                withId(R.id.eventTitle),
                withText("Spring 2026 semester ends")
        )).perform(scrollTo(), click());
        sleep(800);
        onView(withId(R.id.btnLockIn)).perform(click());
        sleep(3000);

        onView(withId(R.id.btnViewAttending)).perform(scrollTo(), click());
        sleep(1500);
        onView(cardWithTitleIn(R.id.attendingContainer, "Spring 2026 semester ends"))
                .perform(scrollTo());
        onView(cardWithTitleIn(R.id.attendingContainer, "Spring 2026 semester ends"))
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE)));

        onView(removeBtnFor("Spring 2026 semester ends")).perform(scrollTo(), click());
        sleep(1500);

        Espresso.closeSoftKeyboard();
        sleep(500);
        onView(withId(R.id.btnCloseAttendingBottom))
                .inRoot(isDialog())
                .perform(click());
        sleep(500);
    }

    @Test
    public void testRsvpShowsCalendarPrompt() {
        login();
        onView(withId(R.id.tabEvents)).perform(click());
        sleep(1500);

        int suffix = (int) (Math.random() * 100000);
        String title = "CalPrompt Test - #" + suffix;

        createEvent(title, "desc", "loc", false);

        onView(withId(R.id.searchInput))
                .perform(scrollTo(), typeText(title), closeSoftKeyboard());
        sleep(500);

        onView(eventCardWithTitle(title)).perform(scrollTo(), click());
        sleep(500);
        onView(withId(R.id.btnLockIn)).perform(click());
        sleep(1000);

        onView(withText("Add to Google Calendar?"))
                .inRoot(isDialog())
                .check(matches(isDisplayed()));

        onView(withText("SKIP")).inRoot(isDialog()).perform(click());
        sleep(2000);

        onView(withId(R.id.btnViewAttending)).perform(scrollTo(), click());
        sleep(1500);
        onView(removeBtnFor(title)).perform(scrollTo(), click());
        sleep(1500);

        Espresso.closeSoftKeyboard();
        sleep(500);
        onView(withId(R.id.btnCloseAttendingBottom))
                .inRoot(isDialog())
                .perform(click());
        sleep(500);

        onView(withId(R.id.searchInput))
                .perform(scrollTo(), replaceText(title), closeSoftKeyboard());
        sleep(500);
        deleteEvent(title);
    }

    @Test
    public void testCalendarSkipDismissesCleanly() {
        login();
        onView(withId(R.id.tabEvents)).perform(click());
        sleep(1500);

        int suffix = (int) (Math.random() * 100000);
        String title = "CalSkip Test - #" + suffix;

        createEvent(title, "desc", "loc", false);

        onView(withId(R.id.searchInput))
                .perform(scrollTo(), typeText(title), closeSoftKeyboard());
        sleep(500);

        onView(eventCardWithTitle(title)).perform(scrollTo(), click());
        sleep(500);
        onView(withId(R.id.btnLockIn)).perform(click());
        sleep(1000);

        onView(withText("SKIP")).inRoot(isDialog()).perform(click());
        sleep(2000);

        onView(withText("Add to Google Calendar?")).check(doesNotExist());

        onView(withId(R.id.btnViewAttending)).perform(scrollTo(), click());
        sleep(1500);
        onView(cardWithTitleIn(R.id.attendingContainer, title)).perform(scrollTo());
        onView(cardWithTitleIn(R.id.attendingContainer, title))
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE)));

        onView(removeBtnFor(title)).perform(scrollTo(), click());
        sleep(1500);

        Espresso.closeSoftKeyboard();
        sleep(500);
        onView(withId(R.id.btnCloseAttendingBottom))
                .inRoot(isDialog())
                .perform(click());
        sleep(500);

        onView(withId(R.id.searchInput))
                .perform(scrollTo(), replaceText(title), closeSoftKeyboard());
        sleep(500);
        deleteEvent(title);
    }

    @Test
    public void testEventsLiveCountIsNumeric() {
        login();
        sleep(3000);

        final String[] count = new String[1];
        onView(withId(R.id.eventsLiveCount)).perform(captureText(count));

        int parsed = Integer.parseInt(count[0]);
        assertTrue("Expected non-negative count, got " + parsed, parsed >= 0);
    }

    @Test
    public void testEventsLiveCountUpdatesAfterCreate() {
        login();
        sleep(3000);

        final String[] before = new String[1];
        onView(withId(R.id.eventsLiveCount)).perform(captureText(before));
        int beforeCount = Integer.parseInt(before[0]);

        int suffix = (int) (Math.random() * 100000);
        String title = "HomeCount Test - #" + suffix;
        onView(withId(R.id.tabEvents)).perform(click());
        sleep(1500);
        createEvent(title, "desc", "loc", false);

        onView(withId(R.id.tabHome)).perform(click());
        sleep(4000);

        final String[] after = new String[1];
        onView(withId(R.id.eventsLiveCount)).perform(captureText(after));
        int afterCount = Integer.parseInt(after[0]);

        assertTrue("Expected count to grow after create. before=" + beforeCount
                + " after=" + afterCount, afterCount > beforeCount);

        onView(withId(R.id.tabEvents)).perform(click());
        sleep(1500);
        onView(withId(R.id.searchInput))
                .perform(scrollTo(), typeText(title), closeSoftKeyboard());
        sleep(500);
        deleteEvent(title);
    }

    @Test
    public void testEmptyMessageDoesNotSend() {
        login();
        onView(withId(R.id.tabHangout)).perform(click());
        sleep(4000);

        final int[] before = new int[1];
        onView(withId(R.id.chatRecyclerView)).perform(captureItemCount(before));

        onView(withId(R.id.sendButton)).perform(click());
        sleep(1500);

        final int[] after = new int[1];
        onView(withId(R.id.chatRecyclerView)).perform(captureItemCount(after));

        assertTrue("itemCount changed after empty send. before=" + before[0]
                + " after=" + after[0], after[0] == before[0]);
    }

    @Test
    public void testScopeSwitchUnsubscribesAndResubscribes() {
        login();
        onView(withId(R.id.tabHangout)).perform(click());
        sleep(4000);

        int suffix = (int) (Math.random() * 100000);
        String globalMarker = "GMK-" + suffix;
        onView(withId(R.id.messageInput))
                .perform(typeText(globalMarker), closeSoftKeyboard());
        onView(withId(R.id.sendButton)).perform(click());
        sleep(2000);
        onView(withText(globalMarker)).check(matches(isDisplayed()));

        String clubMarker = "CMK-" + suffix;
        onView(withId(R.id.scopeClubs)).perform(click());
        sleep(2500);
        onView(firstCardIn(R.id.attendingContainer)).perform(click());
        sleep(2000);
        onView(withId(R.id.messageInput))
                .perform(typeText(clubMarker), closeSoftKeyboard());
        onView(withId(R.id.sendButton)).perform(click());
        sleep(2000);

        onView(withId(R.id.scopeGlobal)).perform(click());
        sleep(3000);
        onView(withText(globalMarker)).check(matches(isDisplayed()));
    }

    private static ViewAction captureItemCount(final int[] holder) {
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return isAssignableFrom(RecyclerView.class);
            }
            @Override
            public String getDescription() {
                return "capture RecyclerView itemCount";
            }
            @Override
            public void perform(UiController uiController, View view) {
                RecyclerView rv = (RecyclerView) view;
                holder[0] = rv.getAdapter() == null ? 0 : rv.getAdapter().getItemCount();
            }
        };
    }

    private static ViewAction captureText(final String[] holder) {
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return isAssignableFrom(TextView.class);
            }
            @Override
            public String getDescription() {
                return "capture TextView text into holder";
            }
            @Override
            public void perform(UiController uiController, View view) {
                holder[0] = ((TextView) view).getText().toString();
            }
        };
    }

    private static Matcher<View> firstCardIn(final int parentId) {
        return new TypeSafeMatcher<View>() {
            @Override
            public void describeTo(Description description) {
                description.appendText("first child of view with id " + parentId);
            }
            @Override
            protected boolean matchesSafely(View view) {
                ViewParent parent = view.getParent();
                if (!(parent instanceof ViewGroup)) return false;
                ViewGroup vg = (ViewGroup) parent;
                return vg.getId() == parentId
                        && vg.getChildCount() > 0
                        && vg.getChildAt(0) == view;
            }
        };
    }

    private static Matcher<View> eventCardWithTitle(String title) {
        return allOf(
                withId(R.id.eventTitle),
                withText(title),
                isDescendantOfA(withId(R.id.eventsContainer)));
    }

    private static Matcher<View> cardWithTitleIn(int parentId, String title) {
        return allOf(
                withId(R.id.eventTitle),
                withText(title),
                isDescendantOfA(withId(parentId)));
    }

    private static Matcher<View> creatorRowForCard(String title) {
        return allOf(
                withId(R.id.eventCreatorRow),
                hasSibling(allOf(withId(R.id.eventTitle), withText(title))));
    }

    private static Matcher<View> creatorNameForCard(String title) {
        return allOf(
                withId(R.id.eventCreatorName),
                isDescendantOfA(creatorRowForCard(title)));
    }

    private static Matcher<View> removeBtnFor(String title) {
        return allOf(
                withText("REMOVE"),
                hasSibling(allOf(withId(R.id.eventTitle), withText(title))));
    }

    private static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}