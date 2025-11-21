package com.example.studdybuddy.studyGroup;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import android.os.Bundle;
import android.util.Log;


import com.example.studdybuddy.Models.ViewModels.StudyGroupViewModel;
import com.example.studdybuddy.Models.ViewModels.StudyGroupViewModelFactory;
import com.example.studdybuddy.R;
import com.example.studdybuddy.Models.GroupDataHelper;
import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class MainGroupActivity extends AppCompatActivity implements OnFragmentInteractionListener {

    private static final String TAG = "MainGroupActivity";

    private SectionsPageAdapter mSectionsPageAdapter;
    private  ViewPager2 mViewPager;
    private TabLayout sampleTabLayout;

    // group related data
    private GroupDataHelper groupDataInfo;
    private int groupId;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_group);
        Log.d(TAG, "onCreate: starting");

        mViewPager = findViewById(R.id.chatsViewPager);
        sampleTabLayout = findViewById(R.id.chatsTabLayout);

        groupId = Integer.parseInt(getIntent().getExtras().getString("GROUP_ID"));

        setupViewPager(mViewPager);
        setupTabLayout(mViewPager);
    }

    private void setupViewPager(ViewPager2 viewPager) {

        // TODO: fetch groupID from activity bundle
        this.groupDataInfo = new GroupDataHelper(groupId);

        // TEST
        String groupIdTest = getIntent().getExtras().getString("GROUP_ID");

        mSectionsPageAdapter = new SectionsPageAdapter(this);
        mSectionsPageAdapter.addFragment(InfoTabFragment.newInstance(groupIdTest), "Info");
        mSectionsPageAdapter.addFragment(ChatTabFragment.newInstance(groupIdTest), "Chat");
        mSectionsPageAdapter.addFragment(MeetingsTabFragment.newInstance(groupIdTest), "Meetings");
        mSectionsPageAdapter.addFragment(NotesTabFragment.newInstance(groupIdTest), "Notes");
        viewPager.setAdapter(mSectionsPageAdapter);

    }

    private void setupTabLayout(ViewPager2 viewPager) {
        new TabLayoutMediator(
                sampleTabLayout,
                viewPager,
                (tab, position) ->
                {
                    tab.setText(mSectionsPageAdapter.getPageTitle(position));

                }
        ).attach();

        sampleTabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
//                switch (tab.getPosition()) {
//                    case 1: {
//                        BadgeDrawable badge = tab.getBadge();
//                        if(badge != null) {
//                            badge.setVisible(false);
//                        }
//                        break;
//                    }
//                }
                tab.getOrCreateBadge().setVisible(false);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {

            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
                tab.getOrCreateBadge().setVisible(false);
            }
        });
    }

    @Override
    public void updateTabBadge() {
        BadgeDrawable badge = sampleTabLayout.getTabAt(1).getOrCreateBadge();
        badge.setBackgroundColor(getResources().getColor(R.color.purple_500));
        badge.setVisible(true);
    }
}

/*
    Interface used for communication between fragments and main activity
 */
interface OnFragmentInteractionListener {
    void updateTabBadge();
}