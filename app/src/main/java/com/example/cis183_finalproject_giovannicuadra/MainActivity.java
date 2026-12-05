//==========================================================
//Author: Giovanni Cuadra
//Date  : 12-05-2026
//Desc  : Final Project - Shut the Box
//==========================================================

package com.example.cis183_finalproject_giovannicuadra;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity
{
    TextView tv_j_welcome;
    TextView tv_j_bestScore;
    TextView tv_j_gamesPlayed;

    Button btn_j_playGame;
    Button btn_j_viewScores;
    Button btn_j_myProfile;
    Button btn_j_logout;

    Intent intent_j_game;
    Intent intent_j_scores;
    Intent intent_j_editProfile;
    Intent intent_j_login;

    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) ->
                {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);

                    return insets;
                });

        //Initialize GUI elements
        tv_j_welcome = findViewById(R.id.tv_v_main_welcome);
        tv_j_bestScore = findViewById(R.id.tv_v_main_bestScore);
        tv_j_gamesPlayed = findViewById(R.id.tv_v_main_gamesPlayed);

        btn_j_playGame = findViewById(R.id.btn_v_main_playGame);
        btn_j_viewScores = findViewById(R.id.btn_v_main_viewScores);
        btn_j_myProfile = findViewById(R.id.btn_v_main_myProfile);
        btn_j_logout = findViewById(R.id.btn_v_main_logout);

        //Initialize intents
        intent_j_game = new Intent(MainActivity.this, GameActivity.class);

        intent_j_scores = new Intent(MainActivity.this, Scores.class);

        intent_j_editProfile = new Intent(MainActivity.this, EditProfile.class);

        intent_j_login = new Intent(MainActivity.this, Login.class);

        //Initialize the database
        dbHelper = new DatabaseHelper(this);

        //Verify that a player is logged in
        if (!SessionData.isLoggedIn())
        {
            logoutPlayer();
            return;
        }

        setAllClickListeners();
    }

    private void setAllClickListeners()
    {
        btn_j_playGame.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                startActivity(intent_j_game);
            }
        });

        btn_j_viewScores.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                startActivity(intent_j_scores);
            }
        });

        btn_j_myProfile.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                startActivity(intent_j_editProfile);
            }
        });

        btn_j_logout.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                logoutPlayer();
            }
        });
    }

    private void displayPlayerData()
    {
        //Retrieve the currently logged-in player
        Player p = SessionData.getLoggedInPlayer();

        //Display the player's welcome message
        tv_j_welcome.setText("Welcome, " + p.getFirstName() + "!");

        //Retrieve the player's game statistics
        int bestScore = dbHelper.getBestScore(p.getEmail());
        int gamesPlayed = dbHelper.getGamesPlayed(p.getEmail());

        //Display the player's best score
        if (bestScore == -1)
        {
            tv_j_bestScore.setText("N/A");
        }
        else
        {
            tv_j_bestScore.setText(String.valueOf(bestScore));
        }

        //Display the total number of completed games
        tv_j_gamesPlayed.setText(String.valueOf(gamesPlayed));
    }

    private void logoutPlayer()
    {
        //Clear the currently logged-in player
        SessionData.logout();

        //Clear the previous activity stack
        intent_j_login.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK);

        //Return to the Login screen
        startActivity(intent_j_login);

        finish();
    }

    @Override
    protected void onResume()
    {
        super.onResume();

        if (isFinishing())
        {
            return;
        }

        //Verify that the session is still active
        if (!SessionData.isLoggedIn())
        {
            logoutPlayer();
            return;
        }

        //Refresh the player's information and statistics
        displayPlayerData();
    }

    @Override
    protected void onDestroy()
    {
        dbHelper.close();
        super.onDestroy();
    }
}
