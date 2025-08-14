package com.example.quizy;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

import android.app.AlertDialog;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


public class TakeQuizActivity extends BaseActivity {

    DrawerLayout drawerLayout;
    NavigationView navigationView;
    ImageView openDrwer;
    private TextView tvAttempted, tvTimer, tvQuestion;
    private ConstraintLayout option1, option2, option3, option4;
    private TextView tvOption1, tvOption2, tvOption3, tvOption4;

    private List<Question> questionList;
    private int currentQuestionIndex = 0;
    private int score = 0;

    private CountDownTimer countDownTimer;
    int quizTime; // default 30 seconds

    private long elapsedMillis = 0;

    private boolean answered = false;
    private long startTimeMillis;
    private long totalTimeMillis;
    private long timeLeftMillis;

    int quizCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_take_quiz);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        SharedPreferences prefs2 = getSharedPreferences("QuizSettings", MODE_PRIVATE);
        quizTime = prefs2.getInt("time_limit", 30); // default 30 seconds

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        openDrwer = findViewById(R.id.openDrawer);

        // Open drawer when clicking the image
        Menu menu = navigationView.getMenu();

        MenuItem menuItem = menu.findItem(R.id.nav_datasets);
        menuItem.setTitle("Home");

        openDrwer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                drawerLayout.openDrawer(navigationView);
            }
        });

        // Handle navigation item clicks
        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                if (item.getItemId() == R.id.nav_history) {
                    // Handle History Click
                    startActivity(new Intent(TakeQuizActivity.this, HighScoreActivity.class));
                } else if (item.getItemId() == R.id.nav_datasets) {
                    // Handle Datasets Click
                    startActivity(new Intent(TakeQuizActivity.this, MainActivity.class));
                }
                drawerLayout.closeDrawers();
                return true;
            }
        });

        // Init views
        tvAttempted = findViewById(R.id.tv_attempted);
        tvTimer = findViewById(R.id.tv_timer);
        tvQuestion = findViewById(R.id.tv_question);

        option1 = findViewById(R.id.option1);
        option2 = findViewById(R.id.option2);
        option3 = findViewById(R.id.option3);
        option4 = findViewById(R.id.option4);

        tvOption1 = findViewById(R.id.tv_option1);
        tvOption2 = findViewById(R.id.tv_option2);
        tvOption3 = findViewById(R.id.tv_option3);
        tvOption4 = findViewById(R.id.tv_option4);

        setupQuestions();
        showQuestion();
        startTimer();

        View.OnClickListener optionClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (answered) return; // Ignore multiple clicks

                answered = true;

                int selectedIndex = -1;
                if (v == option1) selectedIndex = 0;
                else if (v == option2) selectedIndex = 1;
                else if (v == option3) selectedIndex = 2;
                else if (v == option4) selectedIndex = 3;

                checkAnswer(selectedIndex);
            }
        };

        option1.setOnClickListener(optionClickListener);
        option2.setOnClickListener(optionClickListener);
        option3.setOnClickListener(optionClickListener);
        option4.setOnClickListener(optionClickListener);

        // Call this before starting the quiz
        SharedPreferences prefs = getSharedPreferences("QuizSettings", MODE_PRIVATE);
        quizCount = prefs.getInt("quiz_count", questionList.size());

        tvAttempted.setText((currentQuestionIndex+1)+"/"+quizCount);

// Trim question list if user chose fewer questions
        if (quizCount < questionList.size()) {
            questionList = questionList.subList(0, quizCount);
        }

    }

    private void setupQuestions() {
        questionList = new ArrayList<>();

        questionList.add(new Question("What is OOP?",
                new String[]{"Object Oriented Programming", "Only Old Programs", "Open Operating Procedure", "Output Oriented Programming"},
                0));

        questionList.add(new Question("Which data structure uses FIFO?",
                new String[]{"Stack", "Queue", "Array", "Tree"},
                1));

        questionList.add(new Question("Which is not an OS?",
                new String[]{"Windows", "Linux", "Google Chrome", "Android"},
                2));

        questionList.add(new Question("What does TCP stand for in networking?",
                new String[]{"Transmission Control Protocol", "Transfer Control Protocol", "Transport Connection Protocol", "Transmission Control Program"},
                0));

        questionList.add(new Question("Which language is platform-independent?",
                new String[]{"C", "Java", "Assembly", "Python"},
                1));

        questionList.add(new Question("What does HTML stand for?",
                new String[]{"Hyper Text Markup Language", "Hyper Transfer Markup Language", "High Text Markup Language", "Hyper Tool Multi Language"},
                0));

        questionList.add(new Question("Which symbol is used to denote a comment in Java?",
                new String[]{"//", "#", "/*", "<!--"},
                0));

        questionList.add(new Question("Which SQL command is used to retrieve data?",
                new String[]{"SELECT", "GET", "RETRIEVE", "FETCH"},
                0));

        questionList.add(new Question("What does RAM stand for?",
                new String[]{"Random Access Memory", "Read Access Memory", "Run Access Memory", "Rapid Access Memory"},
                0));

        questionList.add(new Question("Which of the following is NOT a programming language?",
                new String[]{"Python", "HTML", "Java", "C++"},
                1));

        questionList.add(new Question("Which data structure uses LIFO?",
                new String[]{"Queue", "Stack", "Array", "Graph"},
                1));

        questionList.add(new Question("Which keyword is used to inherit a class in Java?",
                new String[]{"implements", "extends", "inherits", "include"},
                1));

        questionList.add(new Question("What is the default value of a boolean variable in Java?",
                new String[]{"true", "false", "0", "null"},
                1));

        questionList.add(new Question("Which protocol is used for secure communication over the internet?",
                new String[]{"HTTP", "HTTPS", "FTP", "SMTP"},
                1));

        questionList.add(new Question("What is the binary equivalent of decimal 10?",
                new String[]{"1010", "1001", "1100", "1111"},
                0));

    }

    private void showQuestion() {


        if (currentQuestionIndex >= questionList.size()) {
            finishQuiz();
            return;
        }



        Question current = questionList.get(currentQuestionIndex);

        tvAttempted.setText((currentQuestionIndex + 1) + "/" + questionList.size());
        tvQuestion.setText(current.question);

        tvOption1.setText(current.options[0]);
        tvOption2.setText(current.options[1]);
        tvOption3.setText(current.options[2]);
        tvOption4.setText(current.options[3]);

        resetOptionBackgrounds();

        answered = false;
    }

    private void resetOptionBackgrounds() {
        int defaultColor = getResources().getColor(android.R.color.darker_gray);

        option1.setBackgroundResource(R.drawable.option_background);
        option2.setBackgroundResource(R.drawable.option_background);
        option3.setBackgroundResource(R.drawable.option_background);
        option4.setBackgroundResource(R.drawable.option_background);

    }

    private void checkAnswer(int selectedIndex) {
        Question current = questionList.get(currentQuestionIndex);

        if (selectedIndex == current.correctAnswerIndex) {
            // Correct
            highlightOption(selectedIndex, true);
            score++;
        } else {
            // Wrong
            highlightOption(selectedIndex, false);
            // Also highlight correct answer green
            highlightOption(current.correctAnswerIndex, true);
        }

        // Move to next question after 1.5 seconds delay
        option1.postDelayed(new Runnable() {
            @Override
            public void run() {
                currentQuestionIndex++;
                showQuestion();
            }
        }, 500);
    }

    private void highlightOption(int index, boolean correct) {
        int color;
        if (correct) {
            color = getResources().getColor(android.R.color.holo_green_light);
        } else {
            color = getResources().getColor(android.R.color.holo_red_light);
        }

        switch (index) {
            case 0:
                option1.setBackgroundColor(color);
                break;
            case 1:
                option2.setBackgroundColor(color);
                break;
            case 2:
                option3.setBackgroundColor(color);
                break;
            case 3:
                option4.setBackgroundColor(color);
                break;
        }
    }

    private void startTimer() {
        SharedPreferences prefs = getSharedPreferences("QuizSettings", MODE_PRIVATE);
        int quizTimeSeconds = prefs.getInt("time_limit", 30); // default 30 sec

        totalTimeMillis = quizTimeSeconds * 1000L;
        timeLeftMillis = totalTimeMillis;
        startTimeMillis = System.currentTimeMillis();

        countDownTimer = new CountDownTimer(timeLeftMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftMillis = millisUntilFinished;
                updateTimerText();
            }

            @Override
            public void onFinish() {
                finishQuiz();
            }
        }.start();
    }

    private void updateTimerText() {
        int minutes = (int) (timeLeftMillis / 1000) / 60;
        int seconds = (int) (timeLeftMillis / 1000) % 60;
        String timeFormatted = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
        tvTimer.setText(timeFormatted);
    }

    private void finishQuiz() {

        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        long timeTakenMillis = totalTimeMillis - timeLeftMillis;
        int secondsTaken = (int) (timeTakenMillis / 1000);
        int minutes = secondsTaken / 60;
        int seconds = secondsTaken % 60;

        String finalTime = String.format("%02d:%02d", minutes, seconds+1);

        // Save high score & time in SharedPreferences
        SharedPreferences prefs = getSharedPreferences("QuizPrefs", MODE_PRIVATE);
        SharedPreferences prefs2 = getSharedPreferences("QuizSettings", MODE_PRIVATE);
        int highScore = prefs.getInt("high_score", 0);

        if (score > highScore) {

            SharedPreferences.Editor editor = prefs.edit();
            editor.putInt("high_score", score);
            editor.putString("best_time", finalTime);
            editor.apply();

            SharedPreferences.Editor editor1 = prefs2.edit();
            editor1.putInt("quiz_count", quizCount);
            editor1.apply();
        }

        // Show alert dialog
        new AlertDialog.Builder(this)
                .setTitle("Quiz Finished")
                .setMessage("Your Score: " + score + "\nTime Taken: " + finalTime)
                .setPositiveButton("OK", (dialog, which) -> finish())
                .show();
    }

    // Question class
    private static class Question {
        String question;
        String[] options;
        int correctAnswerIndex;

        Question(String question, String[] options, int correctAnswerIndex) {
            this.question = question;
            this.options = options;
            this.correctAnswerIndex = correctAnswerIndex;
        }
    }


}