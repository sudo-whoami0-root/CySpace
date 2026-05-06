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

    /**
     * Open the create dialog from the Events fragment, fill in the fields,
     * and post. If isSocial is true, taps the Social category tab in the
     * dialog before posting; otherwise leaves the default Academic tab.
     * Skips the "Add to Google Calendar?" prompt that appears after create.
     */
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
        sleep(2000); // create + loadEventsFromBackend refresh
    }

    /**
     * Delete the event whose card has the given title. Card must already be
     * visible in eventsContainer (search-filter to it first if needed).
     */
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

    @Test
    public void testFullDemoFlow() {
        login();
        onView(withId(R.id.tabEvents)).perform(click());
        sleep(1500);

        int suffix = (int) (Math.random() * 100000);
        String title       = "Test Event - #" + suffix;
        String description = "Test description";
        String location    = "Test location";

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

        // Filter the list down to the EDITED event so the card sits near the
        // top — that way the header (with btnViewAttending) stays on-screen
        // for the rest of the flow. searchInput is itself in the header, so
        // scroll back up to it first before typing.
        onView(withId(R.id.searchInput))
                .perform(scrollTo(), typeText(editedTitle), closeSoftKeyboard());
        sleep(500); // TextWatcher → refreshEvents

        // RSVP to the EDITED event. The dialog auto-dismisses 2s after btnLockIn
        // (EventsRsvpDialogFragment.java:161), so we just SKIP the calendar prompt.
        onView(eventCardWithTitle(editedTitle)).perform(click());
        sleep(500);
        onView(withId(R.id.btnLockIn)).perform(click());
        sleep(1000); // wait for RSVP API + calendar prompt to appear
        onView(withText("SKIP")).inRoot(isDialog()).perform(click());
        sleep(2000); // wait for RSVP dialog auto-dismiss to finish

        // VERIFY in attending list (btnViewAttending is on-screen because the
        // filtered list is short and the header is still at the top).
        onView(withId(R.id.btnViewAttending)).perform(click());
        sleep(1500);
        // Use withEffectiveVisibility instead of isDisplayed: the popup's
        // entrance animation leaves the view's getGlobalVisibleRect briefly
        // empty even with system animations off, so isDisplayed flakes here.
        onView(cardWithTitleIn(R.id.attendingContainer, editedTitle))
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE)));
        onView(withId(R.id.btnCloseAttending)).perform(click());
        sleep(500);

        // HANGOUTS — Global
        onView(withId(R.id.tabHangout)).perform(click());
        sleep(4000); // WebSocket connect
        onView(withId(R.id.messageInput)).perform(typeText("Testing 123"), closeSoftKeyboard());
        onView(withId(R.id.sendButton)).perform(click());
        sleep(1500);

        // HANGOUTS — Clubs (first available)
        onView(withId(R.id.scopeClubs)).perform(click());
        sleep(2500); // /organizations fetch + dialog
        onView(firstCardIn(R.id.attendingContainer)).perform(click());
        sleep(2000); // room switch + WS subscribe
        onView(withId(R.id.messageInput)).perform(typeText("Testing 123"), closeSoftKeyboard());
        onView(withId(R.id.sendButton)).perform(click());
        sleep(1500);

        // HANGOUTS — Events (the EDITED event we just RSVP'd to). The picker
        // dialog's attendingContainer sits inside a ScrollView, and JarMuser
        // accumulates RSVP'd events across runs, so scroll the EDITED card into
        // view before clicking.
        onView(withId(R.id.scopeEvents)).perform(click());
        sleep(2500); // /rsvp/user/{id} fetch + dialog
        onView(cardWithTitleIn(R.id.attendingContainer, editedTitle))
                .perform(scrollTo(), click());
        sleep(2000);
        onView(withId(R.id.messageInput)).perform(typeText("Testing 123"), closeSoftKeyboard());
        onView(withId(R.id.sendButton)).perform(click());
        sleep(1500);

        // CLEANUP — go back to Events and remove the EDITED event from the
        // RSVP attending list.
        onView(withId(R.id.tabEvents)).perform(click());
        sleep(1500);
        onView(withId(R.id.btnViewAttending)).perform(click());
        sleep(1500);
        onView(removeBtnFor(editedTitle)).perform(scrollTo(), click());
        sleep(1500);
        // The dialog stays open after REMOVE; the card should be gone from it.
        onView(cardWithTitleIn(R.id.attendingContainer, editedTitle))
                .check(doesNotExist());
        onView(withId(R.id.btnCloseAttending)).perform(click());
        sleep(500);

        // FINAL VERIFICATION — open the Hangouts events picker and confirm the
        // removed event no longer appears as an RSVP'd chat option either.
        onView(withId(R.id.tabHangout)).perform(click());
        sleep(4000); // WebSocket connect
        onView(withId(R.id.scopeEvents)).perform(click());
        sleep(2500); // /rsvp/user/{id} fetch + picker dialog
        onView(cardWithTitleIn(R.id.attendingContainer, editedTitle))
                .check(doesNotExist());

        // Close the picker dialog before tab-switching — while the picker is
        // open it's the focused window, so onView(tabEvents) can't see the
        // bottom nav underneath. Same gotcha as testHangoutEventsScopeTab*.
        onView(withId(R.id.btnCloseAttending)).inRoot(isDialog()).perform(click());
        sleep(500);

        // DELETE — backend delete is fixed. Close the create→edit→rsvp→remove
        // cycle by fully deleting the EDITED event from the Events fragment.
        onView(withId(R.id.tabEvents)).perform(click());
        sleep(1500);
        // Filter again — search resets on tab switch.
        onView(withId(R.id.searchInput))
                .perform(scrollTo(), replaceText(editedTitle), closeSoftKeyboard());
        sleep(500);
        onView(eventCardWithTitle(editedTitle)).perform(scrollTo(), click());
        sleep(500);
        onView(withId(R.id.btnDeleteEvent)).perform(click());
        sleep(2000); // delete API + loadEventsFromBackend refresh
        onView(eventCardWithTitle(editedTitle)).check(doesNotExist());
    }

    /**
     * Focused CRUD-only flow for a single event, no Hangouts:
     * create → read → edit → rsvp → remove rsvp → delete.
     */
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

        // READ — card is in the events list, dialog opens with correct title.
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

        // Filter so the EDITED card stays near the top and btnViewAttending /
        // header buttons remain on-screen for the rest of the flow.
        onView(withId(R.id.searchInput))
                .perform(scrollTo(), typeText(editedTitle), closeSoftKeyboard());
        sleep(500);

        // RSVP — dialog auto-dismisses 2s after btnLockIn, just SKIP calendar.
        onView(eventCardWithTitle(editedTitle)).perform(click());
        sleep(500);
        onView(withId(R.id.btnLockIn)).perform(click());
        sleep(1000);
        onView(withText("SKIP")).inRoot(isDialog()).perform(click());
        sleep(2000);

        // REMOVE RSVP from attending list, verify gone from that dialog.
        onView(withId(R.id.btnViewAttending)).perform(click());
        sleep(1500);
        onView(removeBtnFor(editedTitle)).perform(scrollTo(), click());
        sleep(1500);
        onView(cardWithTitleIn(R.id.attendingContainer, editedTitle))
                .check(doesNotExist());
        onView(withId(R.id.btnCloseAttending)).perform(click());
        sleep(500);

        // DELETE
        onView(eventCardWithTitle(editedTitle)).perform(scrollTo(), click());
        sleep(500);
        onView(withId(R.id.btnDeleteEvent)).perform(click());
        sleep(2000); // delete API + loadEventsFromBackend refresh
        onView(eventCardWithTitle(editedTitle)).check(doesNotExist());
    }

    /**
     * Segment C — verifies the new "posted by" creator row on user-created
     * event cards. Creates an event as JarMuser, filters the list down to it,
     * asserts the creator row is VISIBLE and the username text matches.
     */
    @Test
    public void testCreatedEventShowsCreatorRow() {
        login();
        onView(withId(R.id.tabEvents)).perform(click());
        sleep(1500);

        int suffix = (int) (Math.random() * 100000);
        String title = "Creator Row Test - #" + suffix;

        // CREATE
        onView(withId(R.id.btnCreateEvent)).perform(click());
        sleep(500);
        onView(withId(R.id.inputTitle)).perform(typeText(title), closeSoftKeyboard());
        onView(withId(R.id.inputDescription)).perform(typeText("creator row test"), closeSoftKeyboard());
        onView(withId(R.id.inputLocation)).perform(typeText("test loc"), closeSoftKeyboard());
        onView(withId(R.id.btnPostEvent)).perform(click());
        sleep(500);
        onView(withText("SKIP")).inRoot(isDialog()).perform(click());
        sleep(2000); // create + loadEventsFromBackend refresh

        // Filter so the new card is near the top of the list.
        onView(withId(R.id.searchInput))
                .perform(scrollTo(), typeText(title), closeSoftKeyboard());
        sleep(500);

        // VERIFY — creator row visible, name TextView shows the logged-in username.
        // (Backend returns creator as nested User object; Event.fromJson pulls username.)
        onView(eventCardWithTitle(title)).perform(scrollTo());
        onView(creatorRowForCard(title))
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE)));
        onView(creatorNameForCard(title))
                .check(matches(withText(USERNAME)));

        // CLEANUP — delete the event so the test is idempotent across runs.
        onView(eventCardWithTitle(title)).perform(click());
        sleep(500);
        onView(withId(R.id.btnDeleteEvent)).perform(click());
        sleep(2000);
    }

    /**
     * Segment C — verifies ISU-sourced event cards hide the creator row (they
     * have no user creator). Depends on the external ISU API being reachable;
     * if it's down, isuEvents is empty and this test fails NoMatchingView.
     */
    @Test
    public void testIsuEventHidesCreatorRow() {
        login();
        onView(withId(R.id.tabEvents)).perform(click());
        sleep(1500);

        onView(withId(R.id.tabIsu)).perform(click());
        sleep(3000); // ISU API fetch + render

        // Scope to the first ISU card to avoid AmbiguousViewMatcher across rows.
        onView(allOf(
                withId(R.id.eventCreatorRow),
                isDescendantOfA(firstCardIn(R.id.eventsContainer))))
                .check(matches(withEffectiveVisibility(Visibility.GONE)));
    }

    /**
     * Segment A — verifies the Academic / Social category tabs filter the
     * events list. Creates one event in each category, then proves each is
     * hidden when the OTHER tab is active.
     */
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

        // On Academic tab (default), searching for the Social title yields nothing —
        // the Social event is filtered out by category.
        onView(withId(R.id.searchInput))
                .perform(scrollTo(), typeText(socTitle), closeSoftKeyboard());
        sleep(500);
        onView(eventCardWithTitle(socTitle)).check(doesNotExist());

        // Clear search, switch to Social tab, search for the Academic title —
        // also yields nothing.
        onView(withId(R.id.searchInput))
                .perform(scrollTo(), replaceText(""), closeSoftKeyboard());
        sleep(500);
        onView(withId(R.id.tabSocial)).perform(scrollTo(), click());
        sleep(500);
        onView(withId(R.id.searchInput))
                .perform(scrollTo(), typeText(acadTitle), closeSoftKeyboard());
        sleep(500);
        onView(eventCardWithTitle(acadTitle)).check(doesNotExist());

        // Sanity: Social event IS visible on Social tab when we search its title.
        onView(withId(R.id.searchInput))
                .perform(scrollTo(), replaceText(socTitle), closeSoftKeyboard());
        sleep(500);
        onView(eventCardWithTitle(socTitle)).perform(scrollTo());
        onView(eventCardWithTitle(socTitle))
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE)));

        // CLEANUP — delete Social on Social tab, then switch back and delete Academic.
        deleteEvent(socTitle);
        onView(withId(R.id.tabAcademic)).perform(scrollTo(), click());
        sleep(500);
        onView(withId(R.id.searchInput))
                .perform(scrollTo(), replaceText(acadTitle), closeSoftKeyboard());
        sleep(500);
        deleteEvent(acadTitle);
    }

    /**
     * Segment A — searching for a unique substring of an event TITLE matches
     * the corresponding card; a non-matching query hides it.
     */
    @Test
    public void testSearchInputFiltersByTitle() {
        login();
        onView(withId(R.id.tabEvents)).perform(click());
        sleep(1500);

        int suffix = (int) (Math.random() * 100000);
        String marker = "TUNIQ" + suffix;       // appears only in title, not desc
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

        // CLEANUP
        onView(withId(R.id.searchInput))
                .perform(scrollTo(), replaceText(title), closeSoftKeyboard());
        sleep(500);
        deleteEvent(title);
    }

    /**
     * Segment A — searching for a substring that appears only in the
     * DESCRIPTION (not the title) still matches the card. Proves the OR
     * branch of the title-or-description filter in EventsFragment.refreshEvents.
     */
    @Test
    public void testSearchInputFiltersByDescription() {
        login();
        onView(withId(R.id.tabEvents)).perform(click());
        sleep(1500);

        int suffix = (int) (Math.random() * 100000);
        String descMarker = "DMARK" + suffix;        // only in description
        String title      = "DescSearch Event " + suffix;
        String desc       = "body containing " + descMarker + " marker";

        createEvent(title, desc, "loc", false);

        onView(withId(R.id.searchInput))
                .perform(scrollTo(), typeText(descMarker), closeSoftKeyboard());
        sleep(500);
        onView(eventCardWithTitle(title))
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE)));

        // CLEANUP
        onView(withId(R.id.searchInput))
                .perform(scrollTo(), replaceText(title), closeSoftKeyboard());
        sleep(500);
        deleteEvent(title);
    }

    /**
     * Segment A — clearing the search input restores the full event list.
     * Filters down to nothing, then clears, then verifies the created card
     * reappears (proving the empty-query branch shows all events).
     */
    @Test
    public void testClearingSearchRestoresList() {
        login();
        onView(withId(R.id.tabEvents)).perform(click());
        sleep(1500);

        int suffix = (int) (Math.random() * 100000);
        String title = "ClearSearch Event " + suffix;

        createEvent(title, "desc", "loc", false);

        // Filter to a query matching nothing — card disappears.
        onView(withId(R.id.searchInput))
                .perform(scrollTo(), typeText("ZZZZ_NO_MATCH"), closeSoftKeyboard());
        sleep(500);
        onView(eventCardWithTitle(title)).check(doesNotExist());

        // Clear — card reappears in the list.
        onView(withId(R.id.searchInput))
                .perform(scrollTo(), replaceText(""), closeSoftKeyboard());
        sleep(500);
        onView(eventCardWithTitle(title)).perform(scrollTo());
        onView(eventCardWithTitle(title))
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE)));

        // CLEANUP
        onView(withId(R.id.searchInput))
                .perform(scrollTo(), replaceText(title), closeSoftKeyboard());
        sleep(500);
        deleteEvent(title);
    }

    /**
     * Segment B — verifies the ISU tab populates eventsContainer with at least
     * one card (data sourced from the external ISU API; this test fails if
     * that API is unreachable).
     */
    @Test
    public void testIsuTabLoadsCards() {
        login();
        onView(withId(R.id.tabEvents)).perform(click());
        sleep(1500);
        onView(withId(R.id.tabIsu)).perform(scrollTo(), click());
        sleep(3000); // ISU API fetch + render

        onView(firstCardIn(R.id.eventsContainer))
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE)));
    }

    /**
     * Segment B — tapping an ISU card opens IsuEventDialogFragment. The dialog
     * shares its layout with EventsRsvpDialogFragment but sets the edit/delete
     * buttons to GONE in code (IsuEventDialogFragment.java:101-102), and shows
     * the btnIsuPage button which is hidden for user-created events.
     */
    @Test
    public void testIsuEventCardOpensReadOnlyDialog() {
        login();
        onView(withId(R.id.tabEvents)).perform(click());
        sleep(1500);
        onView(withId(R.id.tabIsu)).perform(scrollTo(), click());
        sleep(3000);

        onView(firstCardIn(R.id.eventsContainer)).perform(scrollTo(), click());
        sleep(800); // dialog entrance animation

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

    /**
     * Segment B — RSVP'ing an ISU event places its card in the attending list.
     * ISU titles come from the external API and aren't predictable, so we
     * capture the first ISU card's title at runtime via a small ViewAction.
     * No calendar prompt fires for ISU events; the dialog auto-dismisses 2s
     * after btnLockIn.
     */
    @Test
    public void testIsuRsvpAddsToAttending() {
        login();
        onView(withId(R.id.tabEvents)).perform(click());
        sleep(1500);
        onView(withId(R.id.tabIsu)).perform(scrollTo(), click());
        sleep(3000);

        final String[] capturedTitle = new String[1];
        onView(allOf(
                withId(R.id.eventTitle),
                isDescendantOfA(firstCardIn(R.id.eventsContainer))))
                .perform(captureText(capturedTitle));

        onView(firstCardIn(R.id.eventsContainer)).perform(scrollTo(), click());
        sleep(800);
        onView(withId(R.id.btnLockIn)).perform(click());
        sleep(3000); // RSVP API + 2s auto-dismiss

        onView(withId(R.id.btnViewAttending)).perform(scrollTo(), click());
        sleep(1500);
        onView(cardWithTitleIn(R.id.attendingContainer, capturedTitle[0]))
                .perform(scrollTo());
        onView(cardWithTitleIn(R.id.attendingContainer, capturedTitle[0]))
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE)));

        // CLEANUP — best-effort remove. Backend's removeRsvp(eventId) may not
        // map cleanly to ISU groupIds, but the local listener clears the
        // in-memory list either way (EventsFragment lines ~134-137).
        onView(removeBtnFor(capturedTitle[0])).perform(scrollTo(), click());
        sleep(1500);
        onView(withId(R.id.btnCloseAttending)).perform(click());
        sleep(500);
    }

    /**
     * Segment D — verifies that the "Add to Google Calendar?" AlertDialog
     * appears after a successful RSVP. EventsFragment.promptAddToCalendar()
     * fires from the rsvpToEvent success callback.
     */
    @Test
    public void testRsvpShowsCalendarPrompt() {
        login();
        onView(withId(R.id.tabEvents)).perform(click());
        sleep(1500);

        int suffix = (int) (Math.random() * 100000);
        String title = "CalPrompt Test - #" + suffix;

        createEvent(title, "desc", "loc", false);

        // Filter to the new event so its card sits near the top.
        onView(withId(R.id.searchInput))
                .perform(scrollTo(), typeText(title), closeSoftKeyboard());
        sleep(500);

        // Open the RSVP dialog and lock in.
        onView(eventCardWithTitle(title)).perform(scrollTo(), click());
        sleep(500);
        onView(withId(R.id.btnLockIn)).perform(click());
        sleep(1000); // RSVP API + calendar prompt to appear

        // ASSERT — calendar prompt is shown. Title text is unique to this AlertDialog.
        onView(withText("Add to Google Calendar?"))
                .inRoot(isDialog())
                .check(matches(isDisplayed()));

        // Dismiss the prompt to clean up before continuing.
        onView(withText("SKIP")).inRoot(isDialog()).perform(click());
        sleep(2000); // RSVP dialog auto-dismiss

        // CLEANUP — remove RSVP and delete the event.
        onView(withId(R.id.btnViewAttending)).perform(scrollTo(), click());
        sleep(1500);
        onView(removeBtnFor(title)).perform(scrollTo(), click());
        sleep(1500);
        onView(withId(R.id.btnCloseAttending)).perform(click());
        sleep(500);

        onView(withId(R.id.searchInput))
                .perform(scrollTo(), replaceText(title), closeSoftKeyboard());
        sleep(500);
        deleteEvent(title);
    }

    /**
     * Segment D — tapping SKIP on the calendar prompt dismisses cleanly without
     * crashing, and the RSVP itself is still recorded (the API call fired
     * before promptAddToCalendar opened, so SKIP only suppresses the calendar
     * intent, not the RSVP).
     */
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

        // SKIP the prompt.
        onView(withText("SKIP")).inRoot(isDialog()).perform(click());
        sleep(2000); // RSVP dialog auto-dismiss

        // ASSERT 1 — the calendar prompt's title text is gone from every root.
        onView(withText("Add to Google Calendar?")).check(doesNotExist());

        // ASSERT 2 — the RSVP was still recorded (card present in attending list).
        onView(withId(R.id.btnViewAttending)).perform(scrollTo(), click());
        sleep(1500);
        onView(cardWithTitleIn(R.id.attendingContainer, title)).perform(scrollTo());
        onView(cardWithTitleIn(R.id.attendingContainer, title))
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE)));

        // CLEANUP
        onView(removeBtnFor(title)).perform(scrollTo(), click());
        sleep(1500);
        onView(withId(R.id.btnCloseAttending)).perform(click());
        sleep(500);

        onView(withId(R.id.searchInput))
                .perform(scrollTo(), replaceText(title), closeSoftKeyboard());
        sleep(500);
        deleteEvent(title);
    }

    /**
     * Segment E — verifies the Home dashboard's "Events Live" count is
     * populated as a non-negative integer after HomeFragment.onCreateView
     * runs api.getEvents() and writes events.length() into eventsLiveCount.
     * Default placeholder text is "—" — if the API hasn't responded by the
     * sleep window, parseInt fails with a clear NumberFormatException.
     */
    @Test
    public void testEventsLiveCountIsNumeric() {
        login();
        sleep(3000); // getEvents() round-trip + UI update

        final String[] count = new String[1];
        onView(withId(R.id.eventsLiveCount)).perform(captureText(count));

        int parsed = Integer.parseInt(count[0]);
        assertTrue("Expected non-negative count, got " + parsed, parsed >= 0);
    }

    /**
     * Segment E — creating an event in the Events fragment then returning to
     * the Home tab should show an incremented count. NavController's default
     * replace() rebuilds HomeFragment, which re-fires api.getEvents().
     */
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

        // Back to Home — HomeFragment recreates and refetches the count.
        onView(withId(R.id.tabHome)).perform(click());
        sleep(4000);

        final String[] after = new String[1];
        onView(withId(R.id.eventsLiveCount)).perform(captureText(after));
        int afterCount = Integer.parseInt(after[0]);

        assertTrue("Expected count to grow after create. before=" + beforeCount
                + " after=" + afterCount, afterCount > beforeCount);

        // CLEANUP — go back to Events and delete the event we created.
        onView(withId(R.id.tabEvents)).perform(click());
        sleep(1500);
        onView(withId(R.id.searchInput))
                .perform(scrollTo(), typeText(title), closeSoftKeyboard());
        sleep(500);
        deleteEvent(title);
    }

    /**
     * Segment F — sending with empty input should be a no-op. HangoutFragment
     * .sendMessage() trims and early-returns on an empty string, so the
     * RecyclerView's itemCount must not change.
     */
    @Test
    public void testEmptyMessageDoesNotSend() {
        login();
        onView(withId(R.id.tabHangout)).perform(click());
        sleep(4000); // WS connect + history fetch

        final int[] before = new int[1];
        onView(withId(R.id.chatRecyclerView)).perform(captureItemCount(before));

        onView(withId(R.id.sendButton)).perform(click());
        sleep(1500); // would-be echo window if anything had been sent

        final int[] after = new int[1];
        onView(withId(R.id.chatRecyclerView)).perform(captureItemCount(after));

        assertTrue("itemCount changed after empty send. before=" + before[0]
                + " after=" + after[0], after[0] == before[0]);
    }

    /**
     * Segment F — switching from GLOBAL → CLUB → GLOBAL must unsubscribe
     * from the old topic and re-subscribe to the new one (HangoutFragment
     * .switchRoom). After the round-trip, the marker we sent in GLOBAL
     * should reappear via the history fetch on re-entry.
     */
    @Test
    public void testScopeSwitchUnsubscribesAndResubscribes() {
        login();
        onView(withId(R.id.tabHangout)).perform(click());
        sleep(4000);

        // Send a unique marker in GLOBAL and wait for the server echo.
        int suffix = (int) (Math.random() * 100000);
        String globalMarker = "GMK-" + suffix;
        onView(withId(R.id.messageInput))
                .perform(typeText(globalMarker), closeSoftKeyboard());
        onView(withId(R.id.sendButton)).perform(click());
        sleep(2000);
        onView(withText(globalMarker)).check(matches(isDisplayed()));

        // Switch to Clubs scope, pick the first available club, and send
        // a message there to confirm the new subscription is wired up.
        String clubMarker = "CMK-" + suffix;
        onView(withId(R.id.scopeClubs)).perform(click());
        sleep(2500); // /organizations fetch + picker dialog
        onView(firstCardIn(R.id.attendingContainer)).perform(click());
        sleep(2000); // room switch + WS resubscribe + history
        onView(withId(R.id.messageInput))
                .perform(typeText(clubMarker), closeSoftKeyboard());
        onView(withId(R.id.sendButton)).perform(click());
        sleep(2000);

        // Switch back to GLOBAL — fetchHistory reloads /topic/chat.global.
        // The earlier marker must still be present.
        onView(withId(R.id.scopeGlobal)).perform(click());
        sleep(3000); // history fetch + render
        onView(withText(globalMarker)).check(matches(isDisplayed()));
    }

    /**
     * Captures a RecyclerView's adapter itemCount into a single-element
     * holder. Used to compare before/after counts when asserting that an
     * action did or did not append messages.
     */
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

    /**
     * Captures a TextView's text into a single-element holder. Lets a test
     * grab a dynamically-rendered title (e.g. from the external ISU API) and
     * use it in later assertions.
     */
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

    /**
     * The "posted by" row on a specific event card. eventCreatorRow and
     * eventTitle are siblings inside the card's vertical LinearLayout, so we
     * scope by sibling-of-title.
     */
    private static Matcher<View> creatorRowForCard(String title) {
        return allOf(
                withId(R.id.eventCreatorRow),
                hasSibling(allOf(withId(R.id.eventTitle), withText(title))));
    }

    /**
     * The username TextView inside the creator row of a specific event card.
     */
    private static Matcher<View> creatorNameForCard(String title) {
        return allOf(
                withId(R.id.eventCreatorName),
                isDescendantOfA(creatorRowForCard(title)));
    }

    /**
     * The REMOVE button on an attending-list card. The button is the last
     * child of cardContent and is a sibling of eventTitle, so we identify the
     * right one by matching a "REMOVE" TextView whose sibling is the title we
     * care about. (Avoids any nth-child gymnastics.)
     */
    private static Matcher<View> removeBtnFor(String title) {
        return allOf(
                withText("REMOVE"),
                hasSibling(allOf(withId(R.id.eventTitle), withText(title))));
    }

    private static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}
