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

import com.google.android.material.navigation.NavigationView;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;



public class SetupActivity extends BaseActivity {

    DrawerLayout drawerLayout;
    NavigationView navigationView;
    ImageView openDrwer;

    CardView cardTimeSetting, cardQuizCount;

    int selectedTime = 30; // default seconds
    int selectedQuizCount = 5; // default questions

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_setup);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        openDrwer = findViewById(R.id.openDrawer);

        Menu menu = navigationView.getMenu();

        MenuItem menuItem = menu.findItem(R.id.nav_history);
        menuItem.setTitle("Home");
        MenuItem menuItem2 = menu.findItem(R.id.nav_datasets);
        menuItem2.setTitle("High Score");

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
                    startActivity(new Intent(SetupActivity.this, MainActivity.class));
                } else if (item.getItemId() == R.id.nav_datasets) {
                    // Handle Datasets Click
                    startActivity(new Intent(SetupActivity.this, HighScoreActivity.class));
                }
                drawerLayout.closeDrawers();
                return true;
            }
        });

        cardTimeSetting = findViewById(R.id.cardQuizTime);
        cardQuizCount = findViewById(R.id.cardQuizCount);

        // Time setting card
        cardTimeSetting.setOnClickListener(v -> showTimeDialog());

        // Quiz count setting card
        cardQuizCount.setOnClickListener(v -> showQuizCountDialog());

    }

    private void showTimeDialog() {
        final String[] timeOptions = {"10 seconds", "20 seconds", "30 seconds", "60 seconds"};
        final int[] timeValues = {10, 20, 30, 60};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Quiz Time");
        builder.setItems(timeOptions, (dialog, which) -> {
            selectedTime = timeValues[which];
            savePreferences();
            Toast.makeText(this, "Time set to " + selectedTime + " seconds", Toast.LENGTH_SHORT).show();
        });
        builder.show();
    }

    private void showQuizCountDialog() {
        final String[] quizOptions = {"5 Questions", "10 Questions", "15 Questions"};
        final int[] quizValues = {5, 10, 15};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Number of Questions");
        builder.setItems(quizOptions, (dialog, which) -> {
            selectedQuizCount = quizValues[which];
            savePreferences();
            Toast.makeText(this, "Quiz Count set to " + selectedQuizCount, Toast.LENGTH_SHORT).show();
        });
        builder.show();
    }

    private void savePreferences() {
        SharedPreferences prefs = getSharedPreferences("QuizSettings", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt("time_limit", selectedTime);
        editor.putInt("quiz_count", selectedQuizCount);
        editor.apply();
    }
}