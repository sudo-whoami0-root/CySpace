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

import androidx.test.espresso.Espresso;
import androidx.test.espresso.action.ViewActions;
import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.example.app.ui.organizations.OrganizationsActivity;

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
}