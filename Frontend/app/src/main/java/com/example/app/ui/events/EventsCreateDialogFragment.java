package com.example.app.ui.events;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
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

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.app.R;
import com.example.app.model.Event;
import com.example.app.model.RoleResolver;
import com.example.app.model.RoleResolver.OrgRef;
import com.google.android.gms.common.api.Status;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.widget.Autocomplete;
import com.google.android.libraries.places.widget.AutocompleteActivity;
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode;

import java.util.Arrays;

public class EventsCreateDialogFragment extends DialogFragment {

    private static final String ARG_EVENT_ID = "eventId";
    private static final String ARG_TITLE = "title";
    private static final String ARG_DESC = "desc";
    private static final String ARG_DATE = "date";
    private static final String ARG_TIME = "time";
    private static final String ARG_LOCATION = "location";
    private static final String ARG_CATEGORY = "category";
    private static final String ARG_ORG_ID = "organizationId";
    private static final String ARG_ORG_NAME = "organizationName";

    public interface OnEventCreatedListener {
        void onEventCreated(Event event);
    }

    private OnEventCreatedListener listener;
    private String selectedCategory = "academic";
    private Long selectedOrgId = null;
    private String selectedOrgName = null;
    private String selectedBaseLocation = "";

    private android.widget.EditText locationField;

    private ActivityResultLauncher<Intent> placeLauncher;

    public void setOnEventCreatedListener(OnEventCreatedListener listener) {
        this.listener = listener;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setStyle(DialogFragment.STYLE_NORMAL, android.R.style.Theme_DeviceDefault_Light_NoActionBar_Fullscreen);

        placeLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    Log.d("PLACES", "Result code: " + result.getResultCode());
                    if (result.getResultCode() == android.app.Activity.RESULT_OK && result.getData() != null) {
                        Place place = Autocomplete.getPlaceFromIntent(result.getData());
                        selectedBaseLocation = place.getAddress() != null ? place.getAddress() : "";
                        if (locationField != null) {
                            locationField.setText(selectedBaseLocation);
                        }
                    } else if (result.getResultCode() == AutocompleteActivity.RESULT_ERROR) {
                        Status status = Autocomplete.getStatusFromIntent(result.getData());
                        Log.e("PLACES", "Error: " + status.getStatusMessage());
                    }
                }
        );
    }

    @Override
    public void onStart() {
        super.onStart();

        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setSoftInputMode(
                    android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN |
                            android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING
            );
        }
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
        android.widget.EditText inputRoom = view.findViewById(R.id.inputRoom);

        locationField = view.findViewById(R.id.inputLocation);

        TextView tabAcademic = view.findViewById(R.id.createTabAcademic);
        TextView tabSocial = view.findViewById(R.id.createTabSocial);
        TextView btnPost = view.findViewById(R.id.btnPostEvent);
        TextView btnCancel = view.findViewById(R.id.btnCancelCreate);
        ImageView btnClose = view.findViewById(R.id.btnCloseCreate);

        // Location: allow direct typing as a fallback. Tap the icon next to the field
        // (or long-press the field) to launch the Places picker when it's working.
        locationField.setFocusableInTouchMode(true);
        locationField.setCursorVisible(true);

        locationField.setOnLongClickListener(v -> {
            List<Place.Field> fields = Arrays.asList(
                    Place.Field.ID,
                    Place.Field.NAME,
                    Place.Field.ADDRESS,
                    Place.Field.LAT_LNG
            );
            Intent intent = new Autocomplete.IntentBuilder(
                    AutocompleteActivityMode.FULLSCREEN,
                    fields
            ).build(requireActivity());
            placeLauncher.launch(intent);
            return true;
        });

        Spinner spinnerMonth = view.findViewById(R.id.spinnerMonth);
        Spinner spinnerDay = view.findViewById(R.id.spinnerDay);
        Spinner spinnerYear = view.findViewById(R.id.spinnerYear);

        String[] months = {"JAN","FEB","MAR","APR","MAY","JUN","JUL","AUG","SEP","OCT","NOV","DEC"};
        spinnerMonth.setAdapter(makeAdapter(months));

        List<String> days = new ArrayList<>();
        for (int d = 1; d <= 31; d++) days.add(String.valueOf(d));
        spinnerDay.setAdapter(makeAdapter(days.toArray(new String[0])));

        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        List<String> years = new ArrayList<>();
        for (int y = currentYear; y <= currentYear + 5; y++) years.add(String.valueOf(y));
        spinnerYear.setAdapter(makeAdapter(years.toArray(new String[0])));

        Spinner spinnerHour = view.findViewById(R.id.spinnerHour);
        Spinner spinnerMinute = view.findViewById(R.id.spinnerMinute);

        List<String> hours = new ArrayList<>();
        for (int h = 0; h <= 23; h++) hours.add(String.format("%02d", h));
        spinnerHour.setAdapter(makeAdapter(hours.toArray(new String[0])));

        spinnerMinute.setAdapter(makeAdapter(new String[]{"00","15","30","45"}));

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

            selectedBaseLocation = args.getString(ARG_LOCATION, "");

            if (locationField != null) {
                locationField.setText(selectedBaseLocation);
            }

            selectedCategory = args.getString(ARG_CATEGORY, "ACADEMIC").toLowerCase();
            btnPost.setText("SAVE CHANGES");
        }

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

        btnClose.setOnClickListener(v -> dismiss());
        btnCancel.setOnClickListener(v -> dismiss());

        // Rep your club?
        View repRow = view.findViewById(R.id.repYourClubRow);
        TextView btnRepYes = view.findViewById(R.id.btnRepYes);
        TextView btnRepNo = view.findViewById(R.id.btnRepNo);
        TextView repLabel = view.findViewById(R.id.repSelectionLabel);

        android.content.SharedPreferences auth = requireContext()
                .getSharedPreferences("auth", android.content.Context.MODE_PRIVATE);
        int userId = auth.getInt("userId", -1);
        boolean admin = RoleResolver.isAdmin(auth);

        // Pre-fill from edit args so the "REPPING" state survives reopen.
        Bundle repArgs = getArguments();
        if (repArgs != null && repArgs.containsKey(ARG_ORG_ID)) {
            selectedOrgId = repArgs.getLong(ARG_ORG_ID);
            selectedOrgName = repArgs.getString(ARG_ORG_NAME, "");
            repRow.setVisibility(View.VISIBLE);
            if (selectedOrgName != null && !selectedOrgName.isEmpty()) {
                repLabel.setText("REPPING: " + selectedOrgName.toUpperCase());
                repLabel.setVisibility(View.VISIBLE);
            }
        }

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
            String title = inputTitle.getText().toString().trim();
            String desc = inputDesc.getText().toString().trim();
            String room = inputRoom.getText().toString().trim();

            if (title.isEmpty()) {
                inputTitle.setHintTextColor(Color.parseColor("#C8102E"));
                return;
            }

            // Prefer the Places-picker result, fall back to whatever the user typed.
            String baseLocation = !selectedBaseLocation.isEmpty()
                    ? selectedBaseLocation
                    : locationField.getText().toString().trim();
            if (baseLocation.isEmpty()) baseLocation = "TBD";

            String location = room.isEmpty()
                    ? baseLocation
                    : baseLocation + " - Room " + room;

            int selectedYear = Integer.parseInt((String) spinnerYear.getSelectedItem());
            int selectedMonth = spinnerMonth.getSelectedItemPosition() + 1;
            int selectedDay = spinnerDay.getSelectedItemPosition() + 1;
            int selectedHour = spinnerHour.getSelectedItemPosition();
            int selectedMin = spinnerMinute.getSelectedItemPosition() * 15;

            String date = String.format("%04d-%02d-%02d", selectedYear, selectedMonth, selectedDay);
            String time = String.format("%02d:%02d", selectedHour, selectedMin);

            Event event = new Event(
                    -1,
                    title,
                    desc.isEmpty() ? "No description." : desc,
                    date,
                    time,
                    location,
                    0,
                    Event.Category.valueOf(selectedCategory.toUpperCase())
            );

            if (selectedOrgId != null) {
                event.setOrganizationId(selectedOrgId);
            }

            if (listener != null) listener.onEventCreated(event);
            dismiss();
        });

        View popup = view.findViewById(R.id.createPopupContainer);
        popup.setScaleX(0.8f);
        popup.setScaleY(0.8f);
        popup.setAlpha(0f);
        popup.setRotation(-8f);
        popup.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .rotation(0f)
                .setDuration(300)
                .setInterpolator(new OvershootInterpolator(0.8f))
                .start();
    }

    public static EventsCreateDialogFragment newInstanceForEdit(Event event) {
        return newInstanceForEdit(event, null);
    }

    public static EventsCreateDialogFragment newInstanceForEdit(Event event, String existingOrgName) {
        EventsCreateDialogFragment frag = new EventsCreateDialogFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_EVENT_ID, event.getEventId());
        args.putString(ARG_TITLE, event.getTitle());
        args.putString(ARG_DESC, event.getDescription());
        args.putString(ARG_DATE, event.getDate());
        args.putString(ARG_TIME, event.getTime());
        args.putString(ARG_LOCATION, event.getLocation());
        args.putString(ARG_CATEGORY, event.getCategory().name());
        if (event.getOrganizationId() != null) {
            args.putLong(ARG_ORG_ID, event.getOrganizationId());
            if (existingOrgName != null) args.putString(ARG_ORG_NAME, existingOrgName);
        }
        frag.setArguments(args);
        return frag;
    }

    private ArrayAdapter<String> makeAdapter(String[] items) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                R.layout.layout_spinner_item,
                items
        );
        adapter.setDropDownViewResource(R.layout.layout_spinner_item);
        return adapter;
    }
}