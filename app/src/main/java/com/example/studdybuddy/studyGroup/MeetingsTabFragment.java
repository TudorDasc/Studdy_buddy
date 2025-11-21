package com.example.studdybuddy.studyGroup;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Parcelable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.studdybuddy.Models.ViewModels.StudyGroupViewModel;
import com.example.studdybuddy.Models.ViewModels.StudyGroupViewModelFactory;
import com.example.studdybuddy.R;
import com.example.studdybuddy.Models.GroupDataHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link MeetingsTabFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class MeetingsTabFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_GROUP_ID = "groupID";
    private static final String ARG_GROUP_OBJ = "groupOBJ";

    // TODO: Rename and change types of parameters
    private String mGroupId;
    private StudyGroupViewModel model;

    private RecyclerView meetingsRV;
    private RVMeetingsAdapter meetingsRVAdapter;
    private FloatingActionButton createMeetingFab;

    public MeetingsTabFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @return A new instance of fragment MeetingsTabFragment.
     */
    public static MeetingsTabFragment newInstance(String groupID) {
        MeetingsTabFragment fragment = new MeetingsTabFragment();
        Bundle args = new Bundle();
        args.putString(ARG_GROUP_ID, groupID);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mGroupId = getArguments().getString(ARG_GROUP_ID);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View root = inflater.inflate(R.layout.fragment_meetings_tab, container, false);
        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        model = new ViewModelProvider(requireActivity(), new StudyGroupViewModelFactory(mGroupId))
                .get(StudyGroupViewModel.class);

        createMeetingFab = view.findViewById(R.id.createMeetingFAB);
        // init data for RecyclerView
        meetingsRV = view.findViewById(R.id.RVMeetings);
        meetingsRV.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false)
        );

        createMeetingFab.setOnClickListener(l -> {
            Intent intent = new Intent(getContext(), CreateMeetingActivity.class);
            intent.putExtra(CreateMeetingActivity.groupIdExtras, model.getGroupID());
            startActivity(intent);
        });

        model.getCurrentMeetingsData().observe(getViewLifecycleOwner(), item -> {
            meetingsRVAdapter = new RVMeetingsAdapter(item, getContext());
            meetingsRV.setAdapter(meetingsRVAdapter);
        });

    }
}