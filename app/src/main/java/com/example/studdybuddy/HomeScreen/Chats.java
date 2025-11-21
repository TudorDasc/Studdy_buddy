package com.example.studdybuddy.HomeScreen;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.example.studdybuddy.R;
import com.example.studdybuddy.studyGroup.MainGroupActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link Chats#newInstance} factory method to
 * create an instance of this fragment.
 */
public class Chats extends Fragment {


    private DatabaseReference fDatabase;
    private ArrayList<String> groupsCollection;
    private RVGroupsAdapter adapter;
    private RecyclerView groupsRV;

    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public Chats() {
        // Required empty public constructor
    }

    public static Chats newInstance(String param1, String param2) {
        Chats fragment = new Chats();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }

        groupsCollection = new ArrayList();
        fDatabase = FirebaseDatabase.getInstance()
                 .getReferenceFromUrl("https://studdy-buddy-52d65-default-rtdb.europe-west1.firebasedatabase.app");

        getUsersJoinedGroups();
    }

        groupsCollection = new ArrayList();
        fDatabase = FirebaseDatabase.getInstance()
                 .getReferenceFromUrl("https://studdy-buddy-52d65-default-rtdb.europe-west1.firebasedatabase.app");

        getUsersJoinedGroups();
}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_chats, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);


        groupsRV = view.findViewById(R.id.joinedGroupsRV);
        adapter = new RVGroupsAdapter(getContext(), groupsCollection);
        groupsRV.setAdapter(adapter);

    }

    private void getUsersJoinedGroups() {
        fDatabase.child("users").child(FirebaseAuth.getInstance().getCurrentUser().getUid())
                .child("groups")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        groupsCollection.clear();

                        for(DataSnapshot ds: snapshot.getChildren()) {
                            String groupId = ds.getValue().toString();

                            groupsCollection.add(groupId);
                            Log.d("HomeChats", "Group id fetched " + groupId);
                            adapter.notifyDataSetChanged();
                        }

                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });

    }
}


class RVGroupsAdapter extends RecyclerView.Adapter<RVGroupsAdapter.ViewHolder> {

    private Context context;
    private ArrayList<String> groups;

    public RVGroupsAdapter(Context context, ArrayList<String> groups) {
        this.context = context;
        this.groups = groups;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.row_joined_groups, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.groupIdTV.setText(groups.get(position));

        holder.itemView.setOnClickListener(view -> {
            Intent intent = new Intent(context, MainGroupActivity.class);
            intent.putExtra("GROUP_ID", groups.get(position));
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return groups.size();
    }

    public class ViewHolder extends  RecyclerView.ViewHolder {

        private TextView groupIdTV;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            groupIdTV = itemView.findViewById(R.id.groupIdTV);
        }
    }
}