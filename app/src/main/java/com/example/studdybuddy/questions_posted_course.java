package com.example.studdybuddy;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import com.example.studdybuddy.Models.Question;
import com.example.studdybuddy.Models.ViewModels.CourseViewModel;
import com.example.studdybuddy.Models.ViewModels.CourseViewModelFactory;

import org.w3c.dom.Text;

import java.util.ArrayList;


public class questions_posted_course extends Fragment {

    private static final String TAG = "questions_posted_course";
    public static final String COURSE_ID = "COURSE_ID";

    private CourseViewModel viewModel;
    private RecyclerView questionsRv;
    private RVQuestionsAdapter adapter;

    private String mCourseId;

    Button button_post;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState){
        // Necessary initializations
        View v = inflater.inflate(R.layout.fragment_questions_posted_course, container, false);
        return v;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        button_post = (Button) view.findViewById(R.id.post_question);
        questionsRv = view.findViewById(R.id.questionsRV);
        viewModel = new ViewModelProvider(requireActivity(), new CourseViewModelFactory(mCourseId))
                .get(CourseViewModel.class);

        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getContext());
        linearLayoutManager.setReverseLayout(true);
        linearLayoutManager.setStackFromEnd(true);
        questionsRv.setLayoutManager(linearLayoutManager);

        button_post.setOnClickListener(l -> {
            openActivity();
        });

        viewModel.getQuestions().observe(getViewLifecycleOwner(), item -> {
            adapter = new RVQuestionsAdapter(getContext(), item);
            questionsRv.setAdapter(adapter);
            Log.d(TAG, "onViewCreated: " + item.size());
        });
    }

    public questions_posted_course(){
    }

    public static questions_posted_course newInstance(String courseId) {
        Bundle args = new Bundle();
        questions_posted_course fragment = new questions_posted_course();
        args.putString(COURSE_ID, courseId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mCourseId = getArguments().getString(COURSE_ID);
        }

    }

    public void openActivity(){
        Intent intent = new Intent(getContext(), post_question.class);
        intent.putExtra(COURSE_ID, viewModel.getCourseId());
        startActivity(intent);
    }
}

class RVQuestionsAdapter extends RecyclerView.Adapter<RVQuestionsAdapter.ViewHolder> {

    private Context context;
    private ArrayList<Question> questions;

    public RVQuestionsAdapter(Context context, ArrayList<Question> questions) {
        this.context = context;
        this.questions = questions;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.row_question_posted, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Question currentQuestion = questions.get(position);

        holder.author.setText(currentQuestion.getAuthor());
        holder.title.setText(currentQuestion.getTitle());
        holder.content.setText(currentQuestion.getContent());

    }

    @Override
    public int getItemCount() {
        return questions.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        private TextView author;
        private TextView title;
        private TextView content;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            author = itemView.findViewById(R.id.questionAuthorTV);
            title = itemView.findViewById(R.id.questionTitleTV);
            content = itemView.findViewById(R.id.questionContentTV);
        }
    }
}