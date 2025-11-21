package com.example.studdybuddy.studyGroup;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.example.studdybuddy.Models.ViewModels.StudyGroupViewModel;
import com.example.studdybuddy.Models.ViewModels.StudyGroupViewModelFactory;
import com.example.studdybuddy.R;
import com.example.studdybuddy.Models.GroupDataHelper;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link InfoTabFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class InfoTabFragment extends Fragment {

    private static final String ARG_GROUP_ID = "groupID";

    private String mGroupID;
    private StudyGroupViewModel model;

    private RecyclerView groupMembersRV;
    private RVUserAdapter groupMembersRVAdapter;

    public InfoTabFragment() {
        // Required empty public constructor
    }

    public static InfoTabFragment newInstance( String param2) {
        InfoTabFragment fragment = new InfoTabFragment();
        Bundle args = new Bundle();
        args.putString(ARG_GROUP_ID, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mGroupID = getArguments().getString(ARG_GROUP_ID);
        }

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View root = inflater.inflate(R.layout.fragment_info_tab, container, false);
        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        model = new ViewModelProvider(requireActivity(), new StudyGroupViewModelFactory(mGroupID)).get(StudyGroupViewModel.class);

        TextView memberCount = view.findViewById(R.id.groupMemberCountTV);
        TextView groupID = view.findViewById(R.id.infoGroupIdTV);

        groupID.setText(model.getGroupID());

        // initialize data for RecyclerView
        groupMembersRV = view.findViewById(R.id.infoRecView);

        // adding vertical layout to RV
        groupMembersRV.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));

        // adding the array list to adapter class
        model.getCurrentMembersData().observe(getViewLifecycleOwner(), item -> {
            memberCount.setText(Integer.toString(item.size()) + " member(s)");

            groupMembersRVAdapter = new RVUserAdapter(item, model.getOwnerId().getValue(), getContext());
            groupMembersRV.setAdapter(groupMembersRVAdapter);
        });

    }
}