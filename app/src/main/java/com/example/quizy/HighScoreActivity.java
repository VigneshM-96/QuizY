package com.example.quizy;

import android.content.Intent;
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
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.navigation.NavigationView;

public class HighScoreActivity extends BaseActivity {
    DrawerLayout drawerLayout;
    NavigationView navigationView;
    ImageView openDrwer;
    private TextView highScoreText;
    private ImageView trophyImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_high_score);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        openDrwer = findViewById(R.id.openDrawer);

        highScoreText = findViewById(R.id.highScoreText);
        trophyImage = findViewById(R.id.trophyImage);

        // Get saved high score
        SharedPreferences prefs = getSharedPreferences("QuizPrefs", MODE_PRIVATE);
        int highScore = prefs.getInt("high_score", 0);
        String bestTime = prefs.getString("best_time", "00:00");
        SharedPreferences prefs2 = getSharedPreferences("QuizSettings", MODE_PRIVATE);
        int quizCount = prefs2.getInt("quiz_count", 5);

        // Display in text
        highScoreText.setText(highScore + "/"+ quizCount +" with " + bestTime + " sec");

        Menu menu = navigationView.getMenu();

        MenuItem menuItem = menu.findItem(R.id.nav_history);
        menuItem.setTitle("Home");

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
                    startActivity(new Intent(HighScoreActivity.this, MainActivity.class));
                } else if (item.getItemId() == R.id.nav_datasets) {
                    // Handle Datasets Click
                    startActivity(new Intent(HighScoreActivity.this, SetupActivity.class));
                }
                drawerLayout.closeDrawers();
                return true;
            }
        });
    }
}