package com.example.app;

import static android.content.Context.MODE_PRIVATE;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;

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
    }
}
