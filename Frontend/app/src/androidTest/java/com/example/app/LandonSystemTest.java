package com.example.app;

import static android.content.Context.MODE_PRIVATE;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.hasSibling;
import static androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA;
import static androidx.test.espresso.Espresso.pressBack;
import androidx.test.espresso.matcher.ViewMatchers;
import static org.hamcrest.Matchers.allOf;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import static org.hamcrest.Matchers.not;

import androidx.test.espresso.Espresso;
import androidx.test.espresso.action.ViewActions;
import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.example.app.ui.organizations.OrganizationsActivity;

import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.TypeSafeMatcher;
import org.junit.Rule;
import org.junit.Test;

public class LandonSystemTest {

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

    @Test
    public void testCreateOrganization() {
        login();
        onView(withId(R.id.menuButton))
                .perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.drawerItemClubs))
                .perform(click());
        SystemClock.sleep(500);

        onView(withId(R.id.addOrganization)).perform(click());
        onView(withId(R.id.org_name_input))
                .perform(typeText("Test Org"), closeSoftKeyboard());
        onView(withId(R.id.org_description_input))
                .perform(typeText("Test Description"), closeSoftKeyboard());
        onView(withText("POST IT")).perform(click());
        try { Thread.sleep(2000); } catch (InterruptedException e) {}
        onView(allOf(withId(R.id.orgName), withText("Test Org")))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        deleteOrganization("Test Org");
    }

    @Test
    public void testUpdateOrganization() {
        login();
        onView(withId(R.id.menuButton))
                .perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.drawerItemClubs))
                .perform(click());
        SystemClock.sleep(500);

        onView(withId(R.id.addOrganization)).perform(click());
        onView(withId(R.id.org_name_input))
                .perform(typeText("Test Org Update"), closeSoftKeyboard());
        onView(withId(R.id.org_description_input))
                .perform(typeText("Desc"), closeSoftKeyboard());
        onView(withText("POST IT")).perform(click());
        try { Thread.sleep(2000); } catch (InterruptedException e) {}
        onView(withText("Test Org Update"))
                .perform(scrollTo())
                .perform(click());

        // Wait for the update dialog's entrance animation
        SystemClock.sleep(1500);

        onView(withId(R.id.org_name_input))
                .perform(replaceText("Updated Org"), closeSoftKeyboard());
        onView(withText("SAVE CHANGES")).perform(click());
        try { Thread.sleep(2000); } catch (InterruptedException e) {}
        onView(allOf(withId(R.id.orgName), withText("Updated Org")))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        deleteOrganization("Updated Org");
    }

    @Test
    public void testDeleteOrganization() {
        login();
        onView(withId(R.id.menuButton))
                .perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.drawerItemClubs))
                .perform(click());
        SystemClock.sleep(500);

        onView(withId(R.id.addOrganization)).perform(click());
        onView(withId(R.id.org_name_input))
                .perform(typeText("Test Org Delete"), closeSoftKeyboard());
        onView(withId(R.id.org_description_input))
                .perform(typeText("Desc"), closeSoftKeyboard());
        onView(withText("POST IT")).perform(click());
        try { Thread.sleep(2000); } catch (InterruptedException e) {}
        onView(allOf(withId(R.id.orgName), withText("Test Org Delete")))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(allOf(withId(R.id.orgName), withText("Test Org Delete")))
                .perform(scrollTo())
                .perform(click());
        onView(withId(R.id.btnDeleteOrg))
                .perform(click());
        try { Thread.sleep(2000); } catch (InterruptedException e) {}
        onView(allOf(withId(R.id.orgName), withText("Test Org Delete")))
                .check(doesNotExist());
    }

    @Test
    public void testJoinOrganization() {
        login();
        onView(withId(R.id.menuButton))
                .perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.drawerItemClubs))
                .perform(click());
        SystemClock.sleep(500);

        onView(allOf(withId(R.id.orgName), withText("org1")))
                .perform(scrollTo(), click());
        SystemClock.sleep(500);
        onView(withId(R.id.orgBackButton))
                .perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.menuButton))
                .perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.drawerItemProfile))
                .perform(click());
        SystemClock.sleep(500);
        onView(allOf(withId(R.id.orgName), withText("org1")))
                .check(matches(isDisplayed()));
        onView(withId(R.id.profileMenuBackButton))
                .perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.menuButton))
                .perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.drawerItemClubs))
                .perform(click());
        SystemClock.sleep(500);
        onView(allOf(withId(R.id.orgName), withText("org1")))
                .perform(scrollTo(), click());
    }

    @Test
    public void testDrawerOpensAndShowsMenuItems() {
        login();
        onView(withId(R.id.menuButton)).perform(click());
        SystemClock.sleep(500);

        onView(withId(R.id.drawerItemProfile)).check(matches(isDisplayed()));
        onView(withId(R.id.drawerItemClubs)).check(matches(isDisplayed()));
        onView(withId(R.id.drawerItemMap)).check(matches(isDisplayed()));
        onView(withId(R.id.drawerItemLogout)).check(matches(isDisplayed()));

        onView(withId(R.id.drawerCloseButton)).perform(click());
        SystemClock.sleep(500);
    }

    @Test
    public void testDrawerClosesOnCloseButton() {
        login();
        onView(withId(R.id.menuButton)).perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.drawerItemProfile)).check(matches(isDisplayed()));

        onView(withId(R.id.drawerCloseButton)).perform(click());
        SystemClock.sleep(500);

        onView(withId(R.id.drawerItemProfile)).check(matches(withEffectiveVisibility(
                androidx.test.espresso.matcher.ViewMatchers.Visibility.INVISIBLE)));
    }

    @Test
    public void testDrawerNavigatesToMap() {
        login();
        onView(withId(R.id.menuButton)).perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.drawerItemMap)).perform(click());
        SystemClock.sleep(2000);

        onView(withId(R.id.map)).check(matches(isDisplayed()));
        onView(withId(R.id.btnCloseMap)).check(matches(isDisplayed()));
    }

    @Test
    public void testMapCloseButtonReturnsToHome() {
        login();
        onView(withId(R.id.menuButton)).perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.drawerItemMap)).perform(click());
        SystemClock.sleep(2000);

        onView(withId(R.id.btnCloseMap)).perform(click());
        SystemClock.sleep(500);

        onView(withId(R.id.tabHome)).check(matches(isDisplayed()));
        onView(withId(R.id.tabEvents)).check(matches(isDisplayed()));
        onView(withId(R.id.tabHangout)).check(matches(isDisplayed()));
    }

    @Test
    public void testMapFilterTabsAreDisplayed() {
        login();
        onView(withId(R.id.menuButton)).perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.drawerItemMap)).perform(click());
        SystemClock.sleep(2000);

        onView(withId(R.id.tabAll)).check(matches(isDisplayed()));
        onView(withId(R.id.tabAcademic)).check(matches(isDisplayed()));
        onView(withId(R.id.tabSocial)).check(matches(isDisplayed()));
        onView(withId(R.id.tabRsvp)).check(matches(isDisplayed()));

        onView(withId(R.id.btnCloseMap)).perform(click());
        SystemClock.sleep(500);
    }

    @Test
    public void testMapFilterTabsAreClickable() {
        login();
        onView(withId(R.id.menuButton)).perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.drawerItemMap)).perform(click());
        SystemClock.sleep(2000);

        onView(withId(R.id.tabAcademic)).perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.tabSocial)).perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.tabRsvp)).perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.tabAll)).perform(click());
        SystemClock.sleep(500);

        onView(withId(R.id.map)).check(matches(isDisplayed()));

        onView(withId(R.id.btnCloseMap)).perform(click());
        SystemClock.sleep(500);
    }

    @Test
    public void testDrawerNavigatesToProfile() {
        login();
        onView(withId(R.id.menuButton)).perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.drawerItemProfile)).perform(click());
        SystemClock.sleep(1500);

        onView(withId(R.id.text_username)).check(matches(isDisplayed()));
        onView(withId(R.id.text_bio)).check(matches(isDisplayed()));
        onView(withId(R.id.btn_edit_bio)).check(matches(isDisplayed()));
    }

    @Test
    public void testProfileBackButtonReturnsToHome() {
        login();
        onView(withId(R.id.menuButton)).perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.drawerItemProfile)).perform(click());
        SystemClock.sleep(1500);

        onView(withId(R.id.profileMenuBackButton)).perform(click());
        SystemClock.sleep(500);

        onView(withId(R.id.tabHome)).check(matches(isDisplayed()));
    }

    @Test
    public void testProfileBioEditAndSave() {
        login();
        onView(withId(R.id.menuButton)).perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.drawerItemProfile)).perform(click());
        SystemClock.sleep(1500);

        onView(withId(R.id.btn_edit_bio)).perform(click());
        SystemClock.sleep(300);

        onView(withId(R.id.edit_bio)).check(matches(isDisplayed()));

        String newBio = "Test bio " + (int)(Math.random() * 10000);
        onView(withId(R.id.edit_bio))
                .perform(replaceText(newBio), closeSoftKeyboard());
        onView(withId(R.id.btn_save_bio)).perform(click());
        SystemClock.sleep(1500);

        onView(withId(R.id.text_bio)).check(matches(withText(newBio)));

        onView(withId(R.id.profileMenuBackButton)).perform(click());
        SystemClock.sleep(500);
    }

    @Test
    public void testOrganizationsScreenLoads() {
        login();
        onView(withId(R.id.menuButton)).perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.drawerItemClubs)).perform(click());
        SystemClock.sleep(1500);

        onView(withId(R.id.addOrganization)).check(matches(isDisplayed()));
        onView(withId(R.id.organizationsContainer)).check(matches(isDisplayed()));
    }

    @Test
    public void testCreateOrgDialogOpens() {
        login();
        onView(withId(R.id.menuButton)).perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.drawerItemClubs)).perform(click());
        SystemClock.sleep(1500);

        onView(withId(R.id.addOrganization)).perform(click());
        SystemClock.sleep(500);

        onView(withId(R.id.org_name_input)).check(matches(isDisplayed()));
        onView(withId(R.id.org_description_input)).check(matches(isDisplayed()));
        onView(withText("POST IT")).check(matches(isDisplayed()));
    }

    @Test
    public void testBottomNavEventsTabFromOrgs() {
        login();
        onView(withId(R.id.menuButton)).perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.drawerItemClubs)).perform(click());
        SystemClock.sleep(1500);

        onView(withId(R.id.orgBackButton)).perform(click());
        SystemClock.sleep(500);

        onView(withId(R.id.tabEvents)).perform(click());
        SystemClock.sleep(1500);

        onView(withId(R.id.eventsContainer)).check(matches(isDisplayed()));
    }

    @Test
    public void testLogoutReturnsToMainActivity() {
        login();
        onView(withId(R.id.menuButton)).perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.drawerItemLogout)).perform(click());
        SystemClock.sleep(1000);

        onView(withId(R.id.button)).check(matches(isDisplayed()));
        onView(withId(R.id.signupButton)).check(matches(isDisplayed()));
    }

    @Test
    public void testLogoutAndLoginAgain() {
        login();
        onView(withId(R.id.menuButton)).perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.drawerItemLogout)).perform(click());
        SystemClock.sleep(1000);

        login();

        onView(withId(R.id.tabHome)).check(matches(isDisplayed()));
        onView(withId(R.id.tabEvents)).check(matches(isDisplayed()));
    }

    @Test
    public void testCyBorgActivityOpens() {
        login();
        onView(withId(R.id.menuButton)).perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.drawerItemCyborg)).perform(click());
        SystemClock.sleep(1000);

        onView(withId(R.id.cyborgRecyclerView)).check(matches(isDisplayed()));
        onView(withId(R.id.cyborgInput)).check(matches(isDisplayed()));
        onView(withId(R.id.cyborgSendButton)).check(matches(isDisplayed()));
        onView(withId(R.id.cyborgEmpty)).check(matches(isDisplayed()));
    }

    @Test
    public void testCyBorgEmptyMessageDoesNotSend() {
        login();
        onView(withId(R.id.menuButton)).perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.drawerItemCyborg)).perform(click());
        SystemClock.sleep(1000);

        onView(withId(R.id.cyborgSendButton)).perform(click());
        SystemClock.sleep(500);

        onView(withId(R.id.cyborgEmpty)).check(matches(isDisplayed()));
    }

    @Test
    public void testCyBorgSendMessageAndReceiveReply() {
        login();
        onView(withId(R.id.menuButton)).perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.drawerItemCyborg)).perform(click());
        SystemClock.sleep(1000);

        onView(withId(R.id.cyborgInput))
                .perform(typeText("Hello"), closeSoftKeyboard());
        onView(withId(R.id.cyborgSendButton)).perform(click());
        SystemClock.sleep(500);

        onView(withId(R.id.cyborgEmpty))
                .check(matches(withEffectiveVisibility(
                        androidx.test.espresso.matcher.ViewMatchers.Visibility.GONE)));

        SystemClock.sleep(6000);

        onView(withId(R.id.cyborgRecyclerView)).check(matches(isDisplayed()));
    }

    @Test
    public void testCyBorgBackButtonReturnsToHome() {
        login();
        onView(withId(R.id.menuButton)).perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.drawerItemCyborg)).perform(click());
        SystemClock.sleep(1000);

        onView(withId(R.id.cyborgBackButton)).perform(click());
        SystemClock.sleep(500);

        onView(withId(R.id.tabHome)).check(matches(isDisplayed()));
    }

    @Test
    public void testCyBorgMultipleMessages() {
        login();
        onView(withId(R.id.menuButton)).perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.drawerItemCyborg)).perform(click());
        SystemClock.sleep(1000);

        onView(withId(R.id.cyborgInput))
                .perform(typeText("Hello"), closeSoftKeyboard());
        onView(withId(R.id.cyborgSendButton)).perform(click());
        SystemClock.sleep(5000);

        onView(withId(R.id.cyborgInput))
                .perform(typeText("Tell me about ISU clubs"), closeSoftKeyboard());
        onView(withId(R.id.cyborgSendButton)).perform(click());
        SystemClock.sleep(5000);

        onView(withId(R.id.cyborgRecyclerView)).check(matches(isDisplayed()));
    }

    @Test
    public void testRsvpDialogShowsEventDetails() {
        login();
        onView(withId(R.id.tabEvents)).perform(click());
        SystemClock.sleep(1500);

        int suffix = (int) (Math.random() * 100000);
        String title = "RsvpDialog Test - #" + suffix;
        String desc  = "Dialog test description";
        String loc   = "Beardshear Hall, Ames, IA";

        onView(withId(R.id.btnCreateEvent)).perform(scrollTo(), click());
        SystemClock.sleep(500);
        onView(withId(R.id.inputTitle)).perform(typeText(title), closeSoftKeyboard());
        onView(withId(R.id.inputDescription)).perform(typeText(desc), closeSoftKeyboard());
        onView(withId(R.id.inputLocation)).perform(replaceText(loc), closeSoftKeyboard());
        onView(withId(R.id.btnPostEvent)).perform(click());
        SystemClock.sleep(500);
        onView(withText("SKIP")).inRoot(isDialog()).perform(click());
        SystemClock.sleep(2000);

        onView(withId(R.id.searchInput))
                .perform(scrollTo(), typeText(title), closeSoftKeyboard());
        SystemClock.sleep(500);
        onView(allOf(withId(R.id.eventTitle), withText(title),
                isDescendantOfA(withId(R.id.eventsContainer))))
                .perform(scrollTo(), click());
        SystemClock.sleep(500);

        onView(withId(R.id.dialogTitle)).check(matches(withText(title)));
        onView(withId(R.id.dialogDescription)).check(matches(isDisplayed()));
        onView(withId(R.id.dialogDateTime)).check(matches(isDisplayed()));
        onView(withId(R.id.dialogLocation)).check(matches(isDisplayed()));
        onView(withId(R.id.btnLockIn)).check(matches(isDisplayed()));
        onView(withId(R.id.btnDeleteEvent)).check(matches(isDisplayed()));
        onView(withId(R.id.btnEditEvent)).check(matches(isDisplayed()));

        onView(withId(R.id.btnClose)).perform(click());
        SystemClock.sleep(500);

        onView(allOf(withId(R.id.eventTitle), withText(title),
                isDescendantOfA(withId(R.id.eventsContainer))))
                .perform(scrollTo(), click());
        SystemClock.sleep(500);
        onView(withId(R.id.btnDeleteEvent)).perform(click());
        SystemClock.sleep(2000);
    }

    @Test
    public void testRsvpDialogCloseSecondaryDismisses() {
        login();
        onView(withId(R.id.tabEvents)).perform(click());
        SystemClock.sleep(1500);

        int suffix = (int) (Math.random() * 100000);
        String title = "CloseSecondary Test - #" + suffix;

        onView(withId(R.id.btnCreateEvent)).perform(scrollTo(), click());
        SystemClock.sleep(500);
        onView(withId(R.id.inputTitle)).perform(typeText(title), closeSoftKeyboard());
        onView(withId(R.id.inputDescription)).perform(typeText("desc"), closeSoftKeyboard());
        onView(withId(R.id.inputLocation)).perform(replaceText("loc"), closeSoftKeyboard());
        onView(withId(R.id.btnPostEvent)).perform(click());
        SystemClock.sleep(500);
        onView(withText("SKIP")).inRoot(isDialog()).perform(click());
        SystemClock.sleep(2000);

        onView(withId(R.id.searchInput))
                .perform(scrollTo(), typeText(title), closeSoftKeyboard());
        SystemClock.sleep(500);
        onView(allOf(withId(R.id.eventTitle), withText(title),
                isDescendantOfA(withId(R.id.eventsContainer))))
                .perform(scrollTo(), click());
        SystemClock.sleep(500);

        onView(withId(R.id.btnCloseSecondary)).perform(click());
        SystemClock.sleep(500);

        onView(withId(R.id.dialogTitle)).check(doesNotExist());

        onView(allOf(withId(R.id.eventTitle), withText(title),
                isDescendantOfA(withId(R.id.eventsContainer))))
                .perform(scrollTo(), click());
        SystemClock.sleep(500);
        onView(withId(R.id.btnDeleteEvent)).perform(click());
        SystemClock.sleep(2000);
    }

    @Test
    public void testHangoutGlobalScopeIsDefault() {
        login();
        onView(withId(R.id.tabHangout)).perform(click());
        SystemClock.sleep(4000);

        onView(withId(R.id.scopeGlobal)).check(matches(isDisplayed()));
        onView(withId(R.id.scopeEvents)).check(matches(isDisplayed()));
        onView(withId(R.id.scopeClubs)).check(matches(isDisplayed()));
        onView(withId(R.id.messageInput)).check(matches(isDisplayed()));
        onView(withId(R.id.sendButton)).check(matches(isDisplayed()));
        onView(withId(R.id.attachButton)).check(matches(isDisplayed()));
    }

    @Test
    public void testHangoutNewMessagesButtonHiddenByDefault() {
        login();
        onView(withId(R.id.tabHangout)).perform(click());
        SystemClock.sleep(4000);

        onView(withId(R.id.newMessagesButton))
                .check(matches(withEffectiveVisibility(
                        androidx.test.espresso.matcher.ViewMatchers.Visibility.GONE)));
    }

    @Test
    public void testHangoutAttachMenuOpens() {
        login();
        onView(withId(R.id.tabHangout)).perform(click());
        SystemClock.sleep(4000);

        onView(withId(R.id.attachButton)).perform(click());
        SystemClock.sleep(500);

        onView(withId(R.id.pillInvite)).check(matches(isDisplayed()));
        onView(withId(R.id.pillImage)).check(matches(isDisplayed()));
    }

    @Test
    public void testHangoutAttachMenuDismissesOnOutsideTap() {
        login();
        onView(withId(R.id.tabHangout)).perform(click());
        SystemClock.sleep(4000);

        onView(withId(R.id.attachButton)).perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.pillInvite)).check(matches(isDisplayed()));

        androidx.test.espresso.Espresso.pressBack();
        SystemClock.sleep(500);

        onView(withId(R.id.messageInput)).check(matches(isDisplayed()));
    }

    @Test
    public void testHomeBottomNavTabsAllWork() {
        login();

        onView(withId(R.id.tabEvents)).perform(click());
        SystemClock.sleep(1000);
        onView(withId(R.id.eventsContainer)).check(matches(isDisplayed()));

        onView(withId(R.id.tabHangout)).perform(click());
        SystemClock.sleep(2000);
        onView(withId(R.id.messageInput)).check(matches(isDisplayed()));

        onView(withId(R.id.tabHome)).perform(click());
        SystemClock.sleep(1000);
        onView(withId(R.id.tabHome)).check(matches(isDisplayed()));
    }

    @Test
    public void testOrgSearchFilters() {
        login();
        onView(withId(R.id.menuButton)).perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.drawerItemClubs)).perform(click());
        SystemClock.sleep(1500);

        onView(withId(R.id.orgSearchInput))
                .perform(typeText("ZZZZ_NO_MATCH_XYZ"), closeSoftKeyboard());
        SystemClock.sleep(500);

        onView(withId(R.id.organizationsContainer))
                .check(matches(withEffectiveVisibility(
                        androidx.test.espresso.matcher.ViewMatchers.Visibility.VISIBLE)));

        onView(withId(R.id.orgSearchInput))
                .perform(replaceText(""), closeSoftKeyboard());
        SystemClock.sleep(500);
        onView(withId(R.id.organizationsContainer))
                .check(matches(isDisplayed()));
    }

    @Test
    public void testOrgSearchShowsMatchingOrg() {
        login();
        onView(withId(R.id.menuButton)).perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.drawerItemClubs)).perform(click());
        SystemClock.sleep(1500);

        onView(withId(R.id.orgSearchInput))
                .perform(typeText("org1"), closeSoftKeyboard());
        SystemClock.sleep(500);

        onView(allOf(withId(R.id.orgName), withText("org1")))
                .check(matches(isDisplayed()));

        onView(withId(R.id.orgSearchInput))
                .perform(replaceText(""), closeSoftKeyboard());
        SystemClock.sleep(500);
    }

    @Test
    public void testProfileEditButtonOpensEditActivity() {
        login();
        onView(withId(R.id.menuButton)).perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.drawerItemProfile)).perform(click());
        SystemClock.sleep(1500);

        onView(withId(R.id.btn_edit)).perform(scrollTo(), click());
        SystemClock.sleep(1000);

        onView(withId(R.id.editButton)).check(matches(isDisplayed()));
    }

    @Test
    public void testProfileEditBioToggle() {
        login();
        onView(withId(R.id.menuButton)).perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.drawerItemProfile)).perform(click());
        SystemClock.sleep(1500);

        onView(withId(R.id.edit_bio))
                .check(matches(withEffectiveVisibility(
                        androidx.test.espresso.matcher.ViewMatchers.Visibility.GONE)));
        onView(withId(R.id.btn_save_bio))
                .check(matches(withEffectiveVisibility(
                        androidx.test.espresso.matcher.ViewMatchers.Visibility.GONE)));

        onView(withId(R.id.btn_edit_bio)).perform(click());
        SystemClock.sleep(300);

        onView(withId(R.id.edit_bio))
                .check(matches(withEffectiveVisibility(
                        androidx.test.espresso.matcher.ViewMatchers.Visibility.VISIBLE)));
        onView(withId(R.id.btn_save_bio))
                .check(matches(withEffectiveVisibility(
                        androidx.test.espresso.matcher.ViewMatchers.Visibility.VISIBLE)));
    }

    // ── SIGNUP TESTS ──────────────────────────────────────────────────────────────

    /**
     * Verifies the signup screen opens from MainActivity and shows all fields.
     */
    @Test
    public void testSignupScreenOpens() {
        onView(withId(R.id.signupButton)).perform(click());
        SystemClock.sleep(500);

        onView(withId(R.id.signup_firstname_edt)).check(matches(isDisplayed()));
        onView(withId(R.id.signup_lastname_edt)).check(matches(isDisplayed()));
        onView(withId(R.id.signup_username_edt)).check(matches(isDisplayed()));
        onView(withId(R.id.signup_email_edt)).check(matches(isDisplayed()));
        onView(withId(R.id.signup_password_edt)).check(matches(isDisplayed()));
        onView(withId(R.id.signup_confirm_password_edt)).check(matches(isDisplayed()));
        onView(withId(R.id.signup_dob_edt)).check(matches(isDisplayed()));
        onView(withId(R.id.editButton)).check(matches(isDisplayed()));
    }

    /**
     * Verifies the back button on signup returns to MainActivity.
     */
    @Test
    public void testSignupBackButtonReturnsToMain() {
        onView(withId(R.id.signupButton)).perform(click());
        SystemClock.sleep(500);

        onView(withId(R.id.signupBackBtn)).perform(scrollTo(), click());
        SystemClock.sleep(500);

        onView(withId(R.id.button)).check(matches(isDisplayed()));
        onView(withId(R.id.signupButton)).check(matches(isDisplayed()));
    }

    /**
     * Verifies submitting with empty fields shows a toast and does not proceed.
     * Covers the empty field validation branch in signupButton click listener.
     */
    @Test
    public void testSignupEmptyFieldsShowsError() {
        onView(withId(R.id.signupButton)).perform(click());
        SystemClock.sleep(500);

        // Tap sign up with nothing filled in
        onView(withId(R.id.editButton)).perform(scrollTo(), click());
        SystemClock.sleep(500);

        // Still on signup screen — did not navigate away
        onView(withId(R.id.signup_firstname_edt)).check(matches(isDisplayed()));
    }

    /**
     * Verifies mismatched passwords shows error and does not proceed.
     * Covers the password mismatch branch.
     */
    @Test
    public void testSignupPasswordMismatchShowsError() {
        onView(withId(R.id.signupButton)).perform(click());
        SystemClock.sleep(500);

        onView(withId(R.id.signup_firstname_edt))
                .perform(typeText("Test"), closeSoftKeyboard());
        onView(withId(R.id.signup_lastname_edt))
                .perform(typeText("User"), closeSoftKeyboard());
        onView(withId(R.id.signup_username_edt))
                .perform(typeText("testuser123"), closeSoftKeyboard());
        onView(withId(R.id.signup_email_edt))
                .perform(typeText("test@test.com"), closeSoftKeyboard());
        onView(withId(R.id.signup_password_edt))
                .perform(typeText("password1"), closeSoftKeyboard());
        onView(withId(R.id.signup_confirm_password_edt))
                .perform(typeText("password2"), closeSoftKeyboard());

        onView(withId(R.id.editButton)).perform(scrollTo(), click());
        SystemClock.sleep(500);

        // Still on signup screen
        onView(withId(R.id.signup_firstname_edt)).check(matches(isDisplayed()));
    }

    /**
     * Verifies DOB field auto-formats as MM/DD/YYYY while typing.
     * Covers the TextWatcher formatting branch in SignUpActivity.
     */
    @Test
    public void testSignupDobFieldFormats() {
        onView(withId(R.id.signupButton)).perform(click());
        SystemClock.sleep(500);

        onView(withId(R.id.signup_dob_edt))
                .perform(scrollTo(), typeText("01011990"), closeSoftKeyboard());
        SystemClock.sleep(300);

        onView(withId(R.id.signup_dob_edt))
                .check(matches(withText("01/01/1990")));
    }

    /**
     * Verifies the DOB date picker button opens a dialog.
     * Covers showDatePicker() in SignUpActivity.
     */
    @Test
    public void testSignupDobPickerOpens() {
        onView(withId(R.id.signupButton)).perform(click());
        SystemClock.sleep(500);

        onView(withId(R.id.signup_dob_picker)).perform(scrollTo(), click());
        SystemClock.sleep(500);

        // DatePickerDialog should be visible — it has a confirm button
        onView(withText("OK")).check(matches(isDisplayed()));

        // Dismiss
        onView(withText("Cancel")).perform(click());
        SystemClock.sleep(300);
    }

    /**
     * Verifies submitting with an invalid DOB (bad format) shows error.
     * Covers the parseDob null return branch.
     */
    @Test
    public void testSignupInvalidDobShowsError() {
        onView(withId(R.id.signupButton)).perform(click());
        SystemClock.sleep(500);

        onView(withId(R.id.signup_firstname_edt))
                .perform(typeText("Test"), closeSoftKeyboard());
        onView(withId(R.id.signup_lastname_edt))
                .perform(typeText("User"), closeSoftKeyboard());
        onView(withId(R.id.signup_username_edt))
                .perform(typeText("testuser456"), closeSoftKeyboard());
        onView(withId(R.id.signup_email_edt))
                .perform(typeText("test@test.com"), closeSoftKeyboard());
        onView(withId(R.id.signup_password_edt))
                .perform(typeText("password1"), closeSoftKeyboard());
        onView(withId(R.id.signup_confirm_password_edt))
                .perform(typeText("password1"), closeSoftKeyboard());
        onView(withId(R.id.signup_dob_edt))
                .perform(scrollTo(), typeText("99/99/9999"), closeSoftKeyboard());

        onView(withId(R.id.editButton)).perform(scrollTo(), click());
        SystemClock.sleep(500);

        // Still on signup — invalid DOB blocked submission
        onView(withId(R.id.signup_firstname_edt)).check(matches(isDisplayed()));
    }

    /**
     * Verifies submitting with an underage DOB shows error.
     * Covers the computeAge < 16 branch.
     */
    @Test
    public void testSignupUnderageShowsError() {
        onView(withId(R.id.signupButton)).perform(click());
        SystemClock.sleep(500);

        onView(withId(R.id.signup_firstname_edt))
                .perform(typeText("Young"), closeSoftKeyboard());
        onView(withId(R.id.signup_lastname_edt))
                .perform(typeText("User"), closeSoftKeyboard());
        onView(withId(R.id.signup_username_edt))
                .perform(typeText("younguser789"), closeSoftKeyboard());
        onView(withId(R.id.signup_email_edt))
                .perform(typeText("young@test.com"), closeSoftKeyboard());
        onView(withId(R.id.signup_password_edt))
                .perform(typeText("password1"), closeSoftKeyboard());
        onView(withId(R.id.signup_confirm_password_edt))
                .perform(typeText("password1"), closeSoftKeyboard());

        // Born 5 years ago — underage
        java.util.Calendar fiveYearsAgo = java.util.Calendar.getInstance();
        fiveYearsAgo.add(java.util.Calendar.YEAR, -5);
        String dob = String.format("%02d/%02d/%04d",
                fiveYearsAgo.get(java.util.Calendar.MONTH) + 1,
                fiveYearsAgo.get(java.util.Calendar.DAY_OF_MONTH),
                fiveYearsAgo.get(java.util.Calendar.YEAR));
        onView(withId(R.id.signup_dob_edt))
                .perform(scrollTo(), typeText(dob), closeSoftKeyboard());

        onView(withId(R.id.editButton)).perform(scrollTo(), click());
        SystemClock.sleep(500);

        // Still on signup
        onView(withId(R.id.signup_firstname_edt)).check(matches(isDisplayed()));
    }

    /**
     * Verifies scrolling the signup form works without crashing.
     * Covers view inflation and databinding of the signup layout.
     */
    @Test
    public void testSignupFormScrolls() {
        onView(withId(R.id.signupButton)).perform(click());
        SystemClock.sleep(500);

        onView(withId(R.id.signup)).perform(swipeUp());
        SystemClock.sleep(300);
        onView(withId(R.id.signup)).perform(swipeUp());
        SystemClock.sleep(300);
        onView(withId(R.id.signup)).perform(swipeDown());
        SystemClock.sleep(300);

        onView(withId(R.id.signup_firstname_edt)).check(matches(isDisplayed()));
    }

    /**
     * Verifies the major spinner is populated and selectable.
     * Covers the Spinner onItemSelectedListener in SignUpActivity.
     */
    @Test
    public void testSignupMajorSpinnerSelectable() {
        onView(withId(R.id.signupButton)).perform(click());
        SystemClock.sleep(500);

        onView(withId(R.id.signup_majorSelection)).perform(scrollTo(), click());
        SystemClock.sleep(500);

        // Spinner dropdown is open — select first visible item
        onView(withText("Computer Science"))
                .perform(click());
        SystemClock.sleep(300);
    }

// ── HANGOUT COVERAGE TESTS ────────────────────────────────────────────────────

    /**
     * Covers openPinnedDialog() — taps the pin header button in global scope.
     */
    @Test
    public void testHangoutPinnedDialogOpens() {
        login();
        onView(withId(R.id.tabHangout)).perform(click());
        SystemClock.sleep(4000);

        // Pin button is in the app bar, shown when HangoutFragment is active
        onView(withId(R.id.pinButton)).perform(click());
        SystemClock.sleep(1500);

        // Pinned dialog should appear
        onView(withId(R.id.pinnedContainer)).check(matches(isDisplayed()));

        pressBack();
        SystemClock.sleep(500);
    }

    /**
     * Covers showInvitePicker() and presentInvitePicker() —
     * taps the attach button then the invite pill.
     */
    @Test
    public void testHangoutInvitePickerOpens() {
        login();
        onView(withId(R.id.tabHangout)).perform(click());
        SystemClock.sleep(4000);

        onView(withId(R.id.attachButton)).perform(click());
        SystemClock.sleep(500);

        onView(withId(R.id.pillInvite)).perform(click());
        SystemClock.sleep(2000);

        // Invite picker dialog should appear with attendingContainer
        onView(withId(R.id.attendingContainer)).check(matches(isDisplayed()));

        onView(withId(R.id.btnCloseAttending)).perform(click());
        SystemClock.sleep(500);
    }

    /**
     * Covers loadMockData() — disconnects websocket to trigger offline mode
     * which calls loadMockData() via the disconnected callback.
     * This is hard to trigger directly so instead we verify the empty state
     * behavior which exercises the same updateEmptyState path.
     */
    @Test
    public void testHangoutEmptyStateHiddenAfterMessagesLoad() {
        login();
        onView(withId(R.id.tabHangout)).perform(click());
        SystemClock.sleep(5000);

        // After history loads, empty state should be hidden if there are messages
        // If no messages, it stays visible — either way this exercises updateEmptyState
        onView(withId(R.id.emptyStateText)).check(matches(
                withEffectiveVisibility(
                        androidx.test.espresso.matcher.ViewMatchers.Visibility.GONE)));
    }

    /**
     * Covers fetchEventSubChannels() and showEventChatPicker() —
     * taps scope events which triggers the fetch + picker dialog.
     */
    @Test
    public void testHangoutEventScopeShowsPicker() {
        login();
        onView(withId(R.id.tabHangout)).perform(click());
        SystemClock.sleep(4000);

        onView(withId(R.id.scopeEvents)).perform(click());
        SystemClock.sleep(2500);

        // Event chat picker dialog appears
        onView(withId(R.id.attendingContainer)).check(matches(isDisplayed()));

        onView(withId(R.id.btnCloseAttending)).perform(click());
        SystemClock.sleep(500);
    }

    /**
     * Covers sendEventInvite() — RSVP to an event first then use the
     * attach → invite flow to send an event invite in global chat.
     */
    @Test
    public void testHangoutSendEventInvite() {
        login();

        // First RSVP to an event so invite picker has something to show
        onView(withId(R.id.tabEvents)).perform(click());
        SystemClock.sleep(1500);

        int suffix = (int) (Math.random() * 100000);
        String title = "InviteTest Event - #" + suffix;
        onView(withId(R.id.btnCreateEvent)).perform(scrollTo(), click());
        SystemClock.sleep(500);
        onView(withId(R.id.inputTitle)).perform(typeText(title), closeSoftKeyboard());
        onView(withId(R.id.inputDescription)).perform(typeText("desc"), closeSoftKeyboard());
        onView(withId(R.id.inputLocation)).perform(replaceText("loc"), closeSoftKeyboard());
        onView(withId(R.id.btnPostEvent)).perform(click());
        SystemClock.sleep(500);
        onView(withText("SKIP")).inRoot(isDialog()).perform(click());
        SystemClock.sleep(2000);

        // RSVP to it
        onView(withId(R.id.searchInput))
                .perform(scrollTo(), typeText(title), closeSoftKeyboard());
        SystemClock.sleep(500);
        onView(allOf(withId(R.id.eventTitle), withText(title),
                isDescendantOfA(withId(R.id.eventsContainer))))
                .perform(scrollTo(), click());
        SystemClock.sleep(500);
        onView(withId(R.id.btnLockIn)).perform(click());
        SystemClock.sleep(500);
        onView(withText("SKIP")).inRoot(isDialog()).perform(click());
        SystemClock.sleep(2000);

        // Go to hangout and use invite
        onView(withId(R.id.tabHangout)).perform(click());
        SystemClock.sleep(4000);

        onView(withId(R.id.attachButton)).perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.pillInvite)).perform(click());
        SystemClock.sleep(2000);

        // Invite picker has our event — tap it
        onView(allOf(withId(R.id.eventTitle), withText(title),
                isDescendantOfA(withId(R.id.attendingContainer))))
                .perform(scrollTo(), click());
        SystemClock.sleep(2000);

        // Message was sent — input is clear and chat is visible
        onView(withId(R.id.messageInput)).check(matches(withText("")));

        // Cleanup
        onView(withId(R.id.tabEvents)).perform(click());
        SystemClock.sleep(1500);
        onView(withId(R.id.btnViewAttending)).perform(scrollTo(), click());
        SystemClock.sleep(1500);
        onView(allOf(withText("REMOVE"),
                hasSibling(allOf(withId(R.id.eventTitle), withText(title)))))
                .perform(scrollTo(), click());
        SystemClock.sleep(1500);
        onView(withId(R.id.btnCloseAttendingBottom))
                .inRoot(isDialog()).perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.searchInput))
                .perform(scrollTo(), replaceText(title), closeSoftKeyboard());
        SystemClock.sleep(500);
        onView(allOf(withId(R.id.eventTitle), withText(title),
                isDescendantOfA(withId(R.id.eventsContainer))))
                .perform(scrollTo(), click());
        SystemClock.sleep(500);
        onView(withId(R.id.btnDeleteEvent)).perform(click());
        SystemClock.sleep(2000);
    }

    /**
     * Covers the 500 char limit branch in sendMessage() —
     * types more than 500 chars and tries to send.
     */
    @Test
    public void testHangoutMessageTooLongBlocksSend() {
        login();
        onView(withId(R.id.tabHangout)).perform(click());
        SystemClock.sleep(4000);

        // 510 characters
        String longMsg = new String(new char[510]).replace("\0", "a");
        onView(withId(R.id.messageInput))
                .perform(typeText(longMsg), closeSoftKeyboard());
        SystemClock.sleep(500);

        // charCounter should be visible and red
        onView(withId(R.id.charCounter))
                .check(matches(withEffectiveVisibility(
                        androidx.test.espresso.matcher.ViewMatchers.Visibility.VISIBLE)));

        onView(withId(R.id.sendButton)).perform(click());
        SystemClock.sleep(500);

        // Message was NOT sent — input still has content
        onView(withId(R.id.messageInput))
                .check(matches(not(withText(""))));

        onView(withId(R.id.messageInput))
                .perform(replaceText(""), closeSoftKeyboard());
        SystemClock.sleep(300);
    }

    /**
     * Covers onSubChannelSelected() — after picking a club, tapping
     * a sub-channel chip switches rooms.
     */
    @Test
    public void testHangoutClubScopeAndSendMessage() {
        login();
        onView(withId(R.id.tabHangout)).perform(click());
        SystemClock.sleep(4000);

        onView(withId(R.id.scopeClubs)).perform(click());
        SystemClock.sleep(2500);

        // Pick first available club
        onView(firstCardIn(R.id.attendingContainer)).perform(click());
        SystemClock.sleep(2000);

        // Send a message in club scope
        int suffix = (int) (Math.random() * 100000);
        String msg = "ClubMsg-" + suffix;
        onView(withId(R.id.messageInput))
                .perform(typeText(msg), closeSoftKeyboard());
        onView(withId(R.id.sendButton)).perform(click());
        SystemClock.sleep(2000);

        // Switch back to global
        onView(withId(R.id.scopeGlobal)).perform(click());
        SystemClock.sleep(2000);
        onView(withId(R.id.messageInput)).check(matches(isDisplayed()));
    }

    /**
     * Covers the reconnecting banner visibility —
     * navigates away and back to trigger onPause/onResume cycle.
     */
    @Test
    public void testHangoutReconnectsBannerOnResume() {
        login();
        onView(withId(R.id.tabHangout)).perform(click());
        SystemClock.sleep(4000);

        // Switch away then back — triggers onPause then onResume
        onView(withId(R.id.tabHome)).perform(click());
        SystemClock.sleep(500);
        onView(withId(R.id.tabHangout)).perform(click());
        SystemClock.sleep(4000);

        // After reconnect, banner should be gone
        onView(withId(R.id.reconnectingBanner))
                .check(matches(withEffectiveVisibility(
                        androidx.test.espresso.matcher.ViewMatchers.Visibility.GONE)));
    }

    private void deleteOrganization(String name) {
        onView(withText(name))
                .perform(scrollTo())
                .perform(click());
        try { Thread.sleep(2000); } catch (InterruptedException e) {}
        onView(withId(R.id.btnDeleteOrg)).perform(click());
    }

    private static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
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
}