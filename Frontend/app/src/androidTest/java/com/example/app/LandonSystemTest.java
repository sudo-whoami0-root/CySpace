package com.example.app;

import static android.content.Context.MODE_PRIVATE;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;

import static org.hamcrest.Matchers.allOf;

import android.os.SystemClock;

import androidx.test.espresso.action.ViewActions;
import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.example.app.ui.organizations.OrganizationsActivity;

import org.junit.Rule;
import org.junit.Test;

public class LandonSystemTest {

    @Rule
    public ActivityScenarioRule<OrganizationsActivity> activityRule =
            new ActivityScenarioRule<>(OrganizationsActivity.class);

    @Test
    public void testCreateOrganization() {

        activityRule.getScenario().onActivity(activity -> {
            activity.getSharedPreferences("auth", MODE_PRIVATE)
                    .edit()
                    .putInt("userId", 35)
                    .apply();
        });

        onView(withId(R.id.addOrganization)).perform(click());
        onView(withId(R.id.org_name_input))
                .perform(typeText("Test Org"), closeSoftKeyboard());
        onView(withId(R.id.org_description_input))
                .perform(typeText("Test Description"), closeSoftKeyboard());
        onView(withText("POST IT")).perform(click());
        try { Thread.sleep(2000); } catch (InterruptedException e) {}
        onView(withText("Test Org"))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        deleteOrganization("Test Org");
    }

    @Test
    public void testUpdateOrganization() {

        activityRule.getScenario().onActivity(activity -> {
            activity.getSharedPreferences("auth", MODE_PRIVATE)
                    .edit()
                    .putInt("userId", 35)
                    .apply();
        });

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
        onView(withId(R.id.org_name_input))
                .perform(replaceText("Updated Org"), closeSoftKeyboard());
        onView(withText("SAVE CHANGES")).perform(click());
        try { Thread.sleep(2000); } catch (InterruptedException e) {}
        onView(withText("Updated Org"))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        deleteOrganization("Updated Org");
    }

    @Test
    public void testDeleteOrganization() {

        activityRule.getScenario().onActivity(activity -> {
            activity.getSharedPreferences("auth", MODE_PRIVATE)
                    .edit()
                    .putInt("userId", 35)
                    .apply();
        });

        onView(withId(R.id.addOrganization)).perform(click());
        onView(withId(R.id.org_name_input))
                .perform(typeText("Test Org Delete"), closeSoftKeyboard());
        onView(withId(R.id.org_description_input))
                .perform(typeText("Desc"), closeSoftKeyboard());
        onView(withText("POST IT")).perform(click());
        try { Thread.sleep(2000); } catch (InterruptedException e) {}
        onView(withText("Test Org Delete"))
                .perform(scrollTo())
                .check(matches(isDisplayed()));
        onView(withText("Test Org Delete"))
                .perform(scrollTo())
                .perform(click());
        onView(withId(R.id.btnDeleteOrg))
                .perform(click());
        try { Thread.sleep(2000); } catch (InterruptedException e) {}
        onView(withText("Test Org Delete"))
                .check(doesNotExist());
    }

    @Test
    public void testJoinOrganization() {

        activityRule.getScenario().onActivity(activity -> {
            activity.getSharedPreferences("auth", MODE_PRIVATE)
                    .edit()
                    .putInt("userId", 35)
                    .apply();
        });

        onView(withText("org1"))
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
        onView(withText("org1"))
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
        onView(withText("org1"))
                .perform(scrollTo(), click());
    }

    private void deleteOrganization(String name) {
        onView(withText(name))
                .perform(scrollTo())
                .perform(click());
        try { Thread.sleep(2000); } catch (InterruptedException e) {}
        onView(withId(R.id.btnDeleteOrg)).perform(click());
    }
}
