package com.example.app.ui.events;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.app.R;
import com.example.app.model.Event;
import com.example.app.model.RoleResolver;
import com.example.app.model.RoleResolver.OrgRef;

public class EventsCreateDialogFragment extends DialogFragment {

    private static final String ARG_EVENT_ID = "eventId";
    private static final String ARG_TITLE = "title";
    private static final String ARG_DESC = "desc";
    private static final String ARG_DATE = "date";
    private static final String ARG_TIME = "time";
    private static final String ARG_LOCATION = "location";
    private static final String ARG_CATEGORY = "category";

    public interface OnEventCreatedListener {
        void onEventCreated(Event event);
    }

    private OnEventCreatedListener listener;
    private String selectedCategory = "academic";
    private Long selectedOrgId = null;
    private String selectedOrgName = null;

    public void setOnEventCreatedListener(OnEventCreatedListener listener) {
        this.listener = listener;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NO_FRAME, android.R.style.Theme_Translucent_NoTitleBar);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.events_create_dialog, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        android.widget.EditText inputTitle = view.findViewById(R.id.inputTitle);
        android.widget.EditText inputDesc = view.findViewById(R.id.inputDescription);
        android.widget.EditText inputLocation = view.findViewById(R.id.inputLocation);
        TextView tabAcademic = view.findViewById(R.id.createTabAcademic);
        TextView tabSocial = view.findViewById(R.id.createTabSocial);
        TextView btnPost = view.findViewById(R.id.btnPostEvent);
        TextView btnCancel = view.findViewById(R.id.btnCancelCreate);
        ImageView btnClose = view.findViewById(R.id.btnCloseCreate);

        // Date spinners
        Spinner spinnerMonth = view.findViewById(R.id.spinnerMonth);
        Spinner spinnerDay   = view.findViewById(R.id.spinnerDay);
        Spinner spinnerYear  = view.findViewById(R.id.spinnerYear);

        String[] months = {"JAN","FEB","MAR","APR","MAY","JUN","JUL","AUG","SEP","OCT","NOV","DEC"};
        spinnerMonth.setAdapter(makeAdapter(months));

        List<String> days = new ArrayList<>();
        for (int d = 1; d <= 31; d++) days.add(String.valueOf(d));
        spinnerDay.setAdapter(makeAdapter(days.toArray(new String[0])));

        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        List<String> years = new ArrayList<>();
        for (int y = currentYear; y <= currentYear + 5; y++) years.add(String.valueOf(y));
        spinnerYear.setAdapter(makeAdapter(years.toArray(new String[0])));

        // Time spinners
        Spinner spinnerHour   = view.findViewById(R.id.spinnerHour);
        Spinner spinnerMinute = view.findViewById(R.id.spinnerMinute);

        List<String> hours = new ArrayList<>();
        for (int h = 0; h <= 23; h++) hours.add(String.format("%02d", h));
        spinnerHour.setAdapter(makeAdapter(hours.toArray(new String[0])));

        spinnerMinute.setAdapter(makeAdapter(new String[]{"00","15","30","45"}));

        // Default to current date/time
        Calendar now = Calendar.getInstance();
        spinnerMonth.setSelection(now.get(Calendar.MONTH));
        spinnerDay.setSelection(now.get(Calendar.DAY_OF_MONTH) - 1);
        spinnerYear.setSelection(0);
        spinnerHour.setSelection(now.get(Calendar.HOUR_OF_DAY));
        spinnerMinute.setSelection(now.get(Calendar.MINUTE) / 15);

        Bundle args = getArguments();
        if (args != null) {
            inputTitle.setText(args.getString(ARG_TITLE, ""));
            inputDesc.setText(args.getString(ARG_DESC, ""));
            inputLocation.setText(args.getString(ARG_LOCATION, ""));
            selectedCategory = args.getString(ARG_CATEGORY, "ACADEMIC").toLowerCase();
            btnPost.setText("SAVE CHANGES");

            // Pre-fill spinners from existing event date ("YYYY-MM-DD") and time ("HH:MM")
            try {
                String[] dateParts = args.getString(ARG_DATE, "").split("-");
                if (dateParts.length == 3) {
                    int yr = Integer.parseInt(dateParts[0]);
                    int mo = Integer.parseInt(dateParts[1]) - 1; // 0-indexed
                    int dy = Integer.parseInt(dateParts[2]) - 1; // 0-indexed (day list starts at 1)
                    int yearIdx = yr - currentYear;
                    if (yearIdx >= 0 && yearIdx < years.size()) spinnerYear.setSelection(yearIdx);
                    if (mo >= 0 && mo < 12) spinnerMonth.setSelection(mo);
                    if (dy >= 0 && dy < 31) spinnerDay.setSelection(dy);
                }
            } catch (Exception ignored) {}
            try {
                String[] timeParts = args.getString(ARG_TIME, "").split(":");
                if (timeParts.length == 2) {
                    int hr = Integer.parseInt(timeParts[0]);
                    int min = Integer.parseInt(timeParts[1]) / 15;
                    if (hr >= 0 && hr < 24) spinnerHour.setSelection(hr);
                    if (min >= 0 && min < 4) spinnerMinute.setSelection(min);
                }
            } catch (Exception ignored) {}

            // Restore category tab state
            if ("social".equals(selectedCategory)) {
                tabSocial.setBackgroundResource(R.drawable.bg_tab_social_active);
                tabSocial.setTextColor(Color.BLACK);
                tabAcademic.setBackgroundResource(R.drawable.bg_tab_inactive);
                tabAcademic.setTextColor(Color.BLACK);
            }
        }

        // Category tab switching
        tabAcademic.setOnClickListener(v -> {
            selectedCategory = "academic";
            tabAcademic.setBackgroundResource(R.drawable.bg_tab_academic_active);
            tabAcademic.setTextColor(Color.WHITE);
            tabSocial.setBackgroundResource(R.drawable.bg_tab_inactive);
            tabSocial.setTextColor(Color.BLACK);
        });

        tabSocial.setOnClickListener(v -> {
            selectedCategory = "social";
            tabSocial.setBackgroundResource(R.drawable.bg_tab_social_active);
            tabSocial.setTextColor(Color.BLACK);
            tabAcademic.setBackgroundResource(R.drawable.bg_tab_inactive);
            tabAcademic.setTextColor(Color.BLACK);
        });

        // Close / Cancel
        btnClose.setOnClickListener(v -> dismiss());
        btnCancel.setOnClickListener(v -> dismiss());
        view.setOnClickListener(v -> dismiss());

        // Rep your club?
        View repRow = view.findViewById(R.id.repYourClubRow);
        TextView btnRepYes = view.findViewById(R.id.btnRepYes);
        TextView btnRepNo = view.findViewById(R.id.btnRepNo);
        TextView repLabel = view.findViewById(R.id.repSelectionLabel);

        android.content.SharedPreferences auth = requireContext()
                .getSharedPreferences("auth", android.content.Context.MODE_PRIVATE);
        int userId = auth.getInt("userId", -1);
        boolean admin = RoleResolver.isAdmin(auth);

        if (userId != -1) {
            RoleResolver.fetchEligibleOrgs(requireContext(), userId, admin, eligible -> {
                if (!isAdded() || eligible == null || eligible.isEmpty()) return;
                final ArrayList<OrgRef> eligibleList = new ArrayList<>(eligible);
                repRow.setVisibility(View.VISIBLE);

                btnRepYes.setOnClickListener(v -> {
                    OrgPickerDialogFragment picker = OrgPickerDialogFragment.newInstance(eligibleList);
                    picker.setOnOrgPickedListener((orgId, orgName) -> {
                        selectedOrgId = orgId;
                        selectedOrgName = orgName;
                        repLabel.setText("REPPING: " + orgName.toUpperCase());
                        repLabel.setVisibility(View.VISIBLE);
                    });
                    picker.show(getParentFragmentManager(), "org_picker");
                });

                btnRepNo.setOnClickListener(v -> {
                    selectedOrgId = null;
                    selectedOrgName = null;
                    repLabel.setVisibility(View.GONE);
                });
            });
        }

        // POST IT
        btnPost.setOnClickListener(v -> {
            String title    = inputTitle.getText().toString().trim();
            String desc     = inputDesc.getText().toString().trim();
            String location = inputLocation.getText().toString().trim();

            if (title.isEmpty()) {
                inputTitle.setHintTextColor(Color.parseColor("#C8102E"));
                return;
            }

            int selectedYear  = Integer.parseInt((String) spinnerYear.getSelectedItem());
            int selectedMonth = spinnerMonth.getSelectedItemPosition() + 1;
            int selectedDay   = spinnerDay.getSelectedItemPosition() + 1;
            int selectedHour  = spinnerHour.getSelectedItemPosition();
            int selectedMin   = spinnerMinute.getSelectedItemPosition() * 15;

            String date = String.format("%04d-%02d-%02d", selectedYear, selectedMonth, selectedDay);
            String time = String.format("%02d:%02d", selectedHour, selectedMin);

            Event event = new Event(
                    -1,
                    title,
                    desc.isEmpty() ? "No description." : desc,
                    date,
                    time,
                    location.isEmpty() ? "TBD" : location,
                    0,
                    Event.Category.valueOf(selectedCategory.toUpperCase()));

            if (selectedOrgId != null) {
                event.setOrganizationId(selectedOrgId);
            }

            if (listener != null) listener.onEventCreated(event);
            dismiss();
        });

        // Entrance animation
        View popup = view.findViewById(R.id.createPopupContainer);
        popup.setScaleX(0.8f);
        popup.setScaleY(0.8f);
        popup.setAlpha(0f);
        popup.setRotation(-8f);
        popup.animate()
                .scaleX(1f).scaleY(1f)
                .alpha(1f).rotation(0f)
                .setDuration(300)
                .setInterpolator(new OvershootInterpolator(0.8f))
                .start();
    }

    private ArrayAdapter<String> makeAdapter(String[] items) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                R.layout.layout_spinner_item,
                items);
        adapter.setDropDownViewResource(R.layout.layout_spinner_item);
        return adapter;
    }

    //EDIT Events
    public static EventsCreateDialogFragment newInstanceForEdit(Event event) {
        EventsCreateDialogFragment frag = new EventsCreateDialogFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_EVENT_ID, event.getEventId());
        args.putString(ARG_TITLE, event.getTitle());
        args.putString(ARG_DESC, event.getDescription());
        args.putString(ARG_DATE, event.getDate());
        args.putString(ARG_TIME, event.getTime());
        args.putString(ARG_LOCATION, event.getLocation());
        args.putString(ARG_CATEGORY, event.getCategory().name());
        frag.setArguments(args);
        return frag;
    }
}
