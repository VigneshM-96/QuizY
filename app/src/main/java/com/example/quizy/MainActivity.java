package com.example.quizy;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

public class MainActivity extends BaseActivity {

    DrawerLayout drawerLayout;
    NavigationView navigationView;
    ImageView openDrwer;
    private TextView topicsTitle;
    private Handler typingHandler = new Handler();

    private String[] sentences = {

            "Data Structures",
            "OOPS",
            "Operating System",
            "Computer Networks",
            "Programming"
    };

    private int sentenceIndex = 0;
    private int charIndex = 0;
    private final int TYPING_DELAY = 100;
    private final int SENTENCE_DELAY = 1500;
    Button takeQuiz;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        openDrwer = findViewById(R.id.openDrawer);

        topicsTitle = findViewById(R.id.topicsTitle);

        takeQuiz = findViewById(R.id.takeQuizButton);

        // Open drawer when clicking the image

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
                    startActivity(new Intent(MainActivity.this, HighScoreActivity.class));
                } else if (item.getItemId() == R.id.nav_datasets) {
                    // Handle Datasets Click
                    startActivity(new Intent(MainActivity.this, SetupActivity.class));
                }
                drawerLayout.closeDrawers();
                return true;
            }
        });

        startMultiTypingAnimation();

        takeQuiz.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, TakeQuizActivity.class));
            }
        });


    }

    private void startMultiTypingAnimation(){

        charIndex = 0;
        topicsTitle.setText("");

        typingHandler.postDelayed(multiTypeRunnable, TYPING_DELAY);

    }

    private final Runnable multiTypeRunnable = new Runnable() {
        @Override
        public void run() {

            String currentSentence = sentences[sentenceIndex];

            if (charIndex <= currentSentence.length()){

                topicsTitle.setText(currentSentence.substring(0, charIndex));
                charIndex++;

                typingHandler.postDelayed(this, TYPING_DELAY);

            }else {

                typingHandler.postDelayed(() -> {

                    sentenceIndex = (sentenceIndex + 1) % sentences.length;

                    startMultiTypingAnimation();
                }, SENTENCE_DELAY);
            }

        }
    };
}