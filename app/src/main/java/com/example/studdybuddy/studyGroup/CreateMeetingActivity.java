package com.example.studdybuddy.studyGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.DialogFragment;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;

import com.example.studdybuddy.Models.MeetingData;
import com.example.studdybuddy.R;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.DateFormat;
import java.util.Calendar;
import java.util.Date;

public class CreateMeetingActivity extends AppCompatActivity implements DatePickerDialog.OnDateSetListener, OnMapReadyCallback {

    private String TAG = "CreateMeetingActivity";
    public static String groupIdExtras = "GROUP_ID";

    private Button pickDate;
    private Button confirmButton;
    private EditText meetingTitleEdit;
    private TextView pickedDateTV;
    private TextView dateError;
    private SupportMapFragment mapFragment;

    private DatabaseReference dbRef;
    private String groupId;
    private Date meetingDate;
    private Marker marker;
    private LatLng meetingLocation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_meeting);

        if (savedInstanceState == null) {
            Bundle extras = getIntent().getExtras();
            groupId = extras.getString(groupIdExtras);

        } else {
            groupId = savedInstanceState.getString(groupIdExtras);
        }
        dbRef = FirebaseDatabase.getInstance().getReference("/groups/" + groupId + "/meetings");

        pickDate = findViewById(R.id.pickDateButton);
        pickedDateTV = findViewById(R.id.pickedDateTV);
        meetingTitleEdit = findViewById(R.id.meetingTitleEditText);
        confirmButton = findViewById(R.id.confirmMeetingButton);
        dateError = findViewById(R.id.dateMeetingError);

        // google maps
        mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);


        getSupportActionBar().setTitle("Create a meeting");

        pickDate.setOnClickListener(l -> {
            DialogFragment datePicker = new DatePickerFragment();
            datePicker.show(getSupportFragmentManager(), "date picker");
        });

        confirmButton.setOnClickListener(l -> {
            createMeeting();
        });
    }

    @Override
    public void onDateSet(DatePicker datePicker, int year, int month, int day) {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.YEAR, year);
        c.set(Calendar.MONTH, month);
        c.set(Calendar.DAY_OF_MONTH, day);

        meetingDate = c.getTime();
        String currentDateString = DateFormat.getDateInstance().format(meetingDate);
        dateError.setVisibility(View.GONE);

        pickedDateTV.setText(currentDateString);
    }

    private void createMeeting() {
        String meetingTitle = meetingTitleEdit.getText().toString();
//        String meetingDate = pickedDateTV.getText().toString();
//        String meetingLocation = "Online"; // TODO: change this

        if(meetingTitle.length() == 0) {
            meetingTitleEdit.setError("Pick a title for your meeting!");
            return;
        }

        if(meetingDate == null) {
            dateError.setVisibility(View.VISIBLE);
            return;
        }

        String meetingId = dbRef.push().getKey();
        MeetingData meeting = new MeetingData(
                meetingId,
                meetingTitle,
                meetingDate,
                constructGoogleMapsUrl(meetingLocation));

        Log.d(TAG, "createMeeting:" + meeting.toString());

        dbRef.child(meetingId).setValue(meeting);
        Log.d(TAG, "Meeting created successfully");

        // return to previous screen
        finish();

    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {

        // add marker on Tu/e
        meetingLocation = new LatLng(51.44878696850278, 5.490752349108266);
        placeMarkerOnMap(googleMap, meetingLocation);

        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(meetingLocation, 15));
        googleMap.setPadding(0, 0, 0, 15);
        googleMap.setOnMapClickListener(latLng -> {
            marker.remove();
            meetingLocation = latLng;
            placeMarkerOnMap(googleMap, latLng);

        });

    }

    private void placeMarkerOnMap(@NonNull GoogleMap googleMap, LatLng latLng) {
        marker = googleMap.addMarker(new MarkerOptions()
                .position(latLng)
                .title("Meeting location"));
    }

    private String constructGoogleMapsUrl(LatLng latLng) {
        return "https://www.google.com/maps/search/?api=1&query=" +
                latLng.latitude +
                "%2C" +
                latLng.longitude;
    }
}