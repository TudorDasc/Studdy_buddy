package com.example.studdybuddy;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.Lifecycle;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import android.os.Bundle;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.ArrayList;

public class selected_course extends AppCompatActivity {

    TabLayout tabLayout_course;
    ViewPager2 viewPager2_course;
    private final String[] titles2 = new String[]{"Info", "Questions", "Invitations"};
    private String mGroupId;

    ScreenSlidePagerAdapter pageAdapter;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_selected_course);

        if (savedInstanceState == null) {
            Bundle extras = getIntent().getExtras();
            mGroupId = extras.getString("COURSE_ID");

        } else {
            mGroupId = savedInstanceState.getString("COURSE_ID");
        }

        pageAdapter = new ScreenSlidePagerAdapter(this);
        viewPager2_course = findViewById(R.id.view_pager_course);
        tabLayout_course = findViewById(R.id.tab_layout_course);

        pageAdapter.addFragment(info_course.newInstance(mGroupId),"Info");
        pageAdapter.addFragment(questions_posted_course.newInstance(mGroupId),"Questions");
        pageAdapter.addFragment(invitation.newInstance(mGroupId),"Invitations");
        viewPager2_course.setAdapter(pageAdapter);
        new TabLayoutMediator(tabLayout_course,viewPager2_course,((tab, position) -> tab.setText(titles2[position]))).attach();
    }

    private class ScreenSlidePagerAdapter extends FragmentStateAdapter {

        ArrayList<Fragment> array1 = new ArrayList<>();
        ArrayList<String> array2 = new ArrayList<>();

        public ScreenSlidePagerAdapter(@NonNull FragmentActivity fragmentActivity) {
            super(fragmentActivity);
        }

        public ScreenSlidePagerAdapter(@NonNull Fragment fragment) {
            super(fragment);
        }

        public ScreenSlidePagerAdapter(@NonNull FragmentManager fragmentManager, @NonNull Lifecycle lifecycle) {
            super(fragmentManager, lifecycle);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            return array1.get(position);
        }

        @Override
        public int getItemCount() {
            return array1.size();
        }

        public void addFragment(Fragment fragment, String title){
            array1.add(fragment);
            array2.add(title);
        }
    }
}