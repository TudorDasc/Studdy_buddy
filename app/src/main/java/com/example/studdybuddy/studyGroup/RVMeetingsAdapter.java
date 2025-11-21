package com.example.studdybuddy.studyGroup;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studdybuddy.R;
import com.example.studdybuddy.Models.GroupDataHelper;
import com.example.studdybuddy.Models.MeetingData;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.HashMap;

public class RVMeetingsAdapter extends RecyclerView.Adapter<RVMeetingsAdapter.ViewHolder> {

    private Context context;
    private ArrayList<MeetingData> meetingsList;

    public RVMeetingsAdapter(ArrayList<MeetingData> meetingsMap, Context context) {
        this.context = context;
//        this.meetingsList = new ArrayList<>(meetingsMap.values());
        this.meetingsList = meetingsMap;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.row_group_meetings, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RVMeetingsAdapter.ViewHolder holder, int position) {

        boolean isOnline = false;
        final MeetingData meetingInfo = meetingsList.get(position);
        holder.meetingTitle.setText(meetingInfo.getTitle());
        holder.meetingDate.setText(DateFormat.getDateInstance().format(meetingInfo.getDate()));

        if(meetingInfo.getLocation().toLowerCase().equals("online")) {
            holder.meetingLocation.setText("Online");
            isOnline = true;
        }

        // click event when location is not online
        boolean finalIsOnline = isOnline;
        holder.itemView.setOnClickListener(view -> {
            if(finalIsOnline) {
               return;
            }

            Intent geoIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(meetingInfo.getLocation()));
            context.startActivity(geoIntent);
        });

    }

    @Override
    public int getItemCount() {
//        return groupData.getMeetingsCount();
        return meetingsList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        private TextView meetingTitle;
        private TextView meetingDate;
        private TextView meetingLocation;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            meetingTitle = itemView.findViewById(R.id.meetingTitleTV);
            meetingDate = itemView.findViewById(R.id.meetingDateTV);
            meetingLocation = itemView.findViewById(R.id.meetingLocationTV);

        }
    }
}
