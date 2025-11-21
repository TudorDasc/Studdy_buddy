package com.example.studdybuddy.studyGroup;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studdybuddy.R;
import com.example.studdybuddy.Models.GroupDataHelper;
import com.example.studdybuddy.Models.User;

import org.w3c.dom.Text;

import java.util.ArrayList;
import java.util.HashMap;

public class RVUserAdapter extends RecyclerView.Adapter<RVUserAdapter.ViewHolder> {

    // this will hold all group members
    // probably as a separate class

    private ArrayList<String> usersList;
    private ArrayList<String> userIds;
    private String ownerId;
    private Context context;

    public RVUserAdapter(HashMap<String, String> usersMap, String ownerId, Context context) {
        this.context = context;
        this.usersList = new ArrayList<String>(usersMap.values());
        this.userIds = new ArrayList<>(usersMap.keySet());
        this.ownerId = ownerId;
    }


    // RecyclerView calls this method whenever it needs to create a new ViewHolder.
    // The method creates and initializes the ViewHolder and its associated View,
    // but does not fill in the view's contents—the ViewHolder has not yet been
    // bound to specific data.
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.group_info_user_row, parent, false);

        return new ViewHolder(view);
    }

    // RecyclerView calls this method to associate a ViewHolder with data.
    // The method fetches the appropriate data and uses the data to fill in the view holder's layout.
    // For example, if the RecyclerView displays a list of names, the method might find
    // the appropriate name in the list and fill in the view holder's TextView widget.
    @Override
    public void onBindViewHolder(@NonNull RVUserAdapter.ViewHolder holder, int position) {


        final String userInfo = usersList.get(position);
        holder.userName.setText(userInfo);

        if(userIds.get(position).equals(ownerId)) {
            holder.ownerTV.setVisibility(View.VISIBLE);
            Log.d("RVUserAdapter", "Owner tv set to visible");
        }

        // dummy click event
        holder.itemView.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {
                Toast.makeText(context, "User " + userInfo, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return usersList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        // vars for views of recycler items
        private ImageView userImage;
        private TextView userName;
        private TextView ownerTV;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            userImage = itemView.findViewById(R.id.infoMemberImg);
            userName = itemView.findViewById(R.id.infoMemberName);
            ownerTV = itemView.findViewById(R.id.infoMemberOwner);
        }
    }
}
