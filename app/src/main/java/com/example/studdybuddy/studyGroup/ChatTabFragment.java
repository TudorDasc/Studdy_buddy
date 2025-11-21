package com.example.studdybuddy.studyGroup;

import static android.content.Context.MODE_PRIVATE;

import  com.example.studdybuddy.MainActivity;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;

import com.example.studdybuddy.Models.ViewModels.StudyGroupViewModel;
import com.example.studdybuddy.Models.ViewModels.StudyGroupViewModelFactory;
import com.example.studdybuddy.R;
import com.example.studdybuddy.Models.GroupDataHelper;
import com.example.studdybuddy.Models.Message;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Date;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link ChatTabFragment#newInstance} factory method to
 * create an instance of this fragment.
 */


public class ChatTabFragment extends Fragment {

    private static final String TAG = "CHAT_TAB_FRAGMENT";
    private static final String ARG_GROUP_ID = "groupID";
    private boolean INIT_SCROLL = true;
    private boolean CHAT_ACTIVE;
    private Context appContext;

    // views
    private RecyclerView messageRV;
    private EditText messageBox;
    private ImageButton sendMessageBTN;
    private DatabaseReference dbRef;
    private MessagesAdapter messagesAdapter;
    private ArrayList<Message> messageList;
    SharedPreferences shpref;

    private LinearLayoutManager mLayoutManager;
    private  ValueEventListener receiveMessageEL;

    // received parameters
    private String mGroupId;
    private OnFragmentInteractionListener mListener;
    private StudyGroupViewModel model;

    public ChatTabFragment() {
        // Required empty public constructor
    }

    public static ChatTabFragment newInstance(String groupId) {
        ChatTabFragment fragment = new ChatTabFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_GROUP_ID, groupId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mGroupId = getArguments().getString(ARG_GROUP_ID);
        }
        appContext = getActivity().getApplicationContext();
        model = new ViewModelProvider(requireActivity(), new StudyGroupViewModelFactory(mGroupId)).get(StudyGroupViewModel.class);
        dbRef = model.getDbGroupRef();

        createNotifcationChannel();
        shpref = getActivity().getSharedPreferences("sharedPrefs", MODE_PRIVATE);




    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnFragmentInteractionListener) {
            // mListener is used for sending events up the chain
            // aka. from fragment to parent
            mListener = (OnFragmentInteractionListener) context;
        } else {
            throw new RuntimeException(context.toString()
                    + " must implement OnFragmentInteractionListener");
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        Log.d(TAG, "onStop fired...");
        mListener = null;
        CHAT_ACTIVE = false;
        dbRef.child("messages").removeEventListener(receiveMessageEL);
    }

    @Override
    public void onDetach() {
        super.onDetach();
        Log.d(TAG, "onDetach fired...");

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        Log.d(TAG, "onCreateView fired...");
        return inflater.inflate(R.layout.fragment_chat_tab, container, false);
    }

    @Override
    public void onStart() {
        super.onStart();
        Log.d(TAG, "onStart fired...");
        CHAT_ACTIVE = true;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, "onViewCreated fired...");


        messageRV = view.findViewById(R.id.messagesRV);
        messageBox = view.findViewById(R.id.messageEditText);
        sendMessageBTN = view.findViewById(R.id.sendMessageButton);

        messageList = new ArrayList();
        messagesAdapter = new MessagesAdapter(getContext(), messageList);

        mLayoutManager = new LinearLayoutManager(getContext());
        messageRV.setLayoutManager(mLayoutManager);
        messageRV.setAdapter(messagesAdapter);
        sendMessageBTN.setEnabled(false);

        messageBox.addTextChangedListener(new TextWatcher() {

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                if(charSequence.toString().trim().length() == 0) {
                    sendMessageBTN.setEnabled(false);
                    return;
                }

                sendMessageBTN.setEnabled(true);
            }

            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        // add data to RV
        receiveMessageEL = receiveMessageEventListener();
        dbRef.child("messages").addValueEventListener(receiveMessageEL);
        dbRef.child("messages").addChildEventListener(sendMessageNotification());

        // adding messages to DB
        sendMessageBTN.setOnClickListener(sendMessageOCL());

    }

    private void createNotifcationChannel() {
        NotificationChannel channel;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            channel = new NotificationChannel("100", "NAME",
                    NotificationManager.IMPORTANCE_HIGH);

            NotificationManager manager = (NotificationManager) getActivity().getSystemService(Context.NOTIFICATION_SERVICE);
            manager.createNotificationChannel(channel);
        }

    }

    public ChildEventListener sendMessageNotification() {

        return new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                Message mess = snapshot.getValue(Message.class);
                String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();


                Boolean pref;
                pref = shpref.getBoolean("Notif_switch", false);

                if(CHAT_ACTIVE || (uid == mess.getSenderId()) || pref) {
                    return;
                }

                Intent resultIntent = new Intent(appContext, MainActivity.class);
                PendingIntent resultPendingIntent = PendingIntent.getActivity(appContext, 1, resultIntent, PendingIntent.FLAG_UPDATE_CURRENT);

                NotificationCompat.Builder notification = new NotificationCompat.
                        Builder(appContext, "100" )
                        .setContentTitle("New Message")
                        .setContentText(mess.getSenderName()+ ": " +mess.getMessage())
                        .setSmallIcon(R.drawable.logodraft1)
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true)
                        .setPriority(Notification.PRIORITY_MAX)
                        .setContentIntent(resultPendingIntent);

                NotificationManagerCompat notificationManager = NotificationManagerCompat.from(appContext);

                // notificationId is a unique int for each notification that you must define
                notificationManager.notify(0, notification.build());
            }

            @Override
            public void onChildChanged(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
//                Boolean prefs = (Boolean) snapshot.getValue();
//                Log.d("this", "aa: " + prefs);
            }

            @Override
            public void onChildRemoved(@NonNull DataSnapshot snapshot) {

            }

            @Override
            public void onChildMoved(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        };
    }

    private ValueEventListener receiveMessageEventListener() {
        return new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                messageList.clear();

                for(DataSnapshot postSnapshot: snapshot.getChildren() ) {
                    Message message = postSnapshot.getValue(Message.class);
                    messageList.add(message);
                }

                // update tab badge
                mListener.updateTabBadge();

                // might cause performance issues
                // consider switching it to notifyItemChanged()
                messagesAdapter.notifyDataSetChanged();

                // Naive way to start the fragment scrolled all the way down
                // TODO: maybe find a better way to do this
                if(INIT_SCROLL) {
                    mLayoutManager.scrollToPosition(mLayoutManager.getItemCount() - 1);
                    INIT_SCROLL = false;
                    Log.d(TAG, "Scrolled to bottom");

                }

                // view should scroll to the bottom if user has not scrolled past latest 4 messages
                if(mLayoutManager.getItemCount() - mLayoutManager.findLastVisibleItemPosition() < 5) {
                    mLayoutManager.scrollToPosition(mLayoutManager.getItemCount() - 1);
                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.d(TAG, "messageReceived: onCancelled", error.toException());
            }
        };
    }

    public View.OnClickListener sendMessageOCL() {

        return view -> {
            String message = messageBox.getText().toString();

            // do not allow empty messages
            if(message.length() == 0) {
                return;
            }

            String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

            Message messageObj = new Message(message,uid, model.getUserNameById(uid), new Date());

            // scroll to the bottom so that latest messages are always visible
            messageRV.scrollToPosition(messageRV.getAdapter().getItemCount() - 1);

            dbRef.child("messages").push()
                    .setValue(messageObj);

            messageBox.setText("");

        };
    }



}