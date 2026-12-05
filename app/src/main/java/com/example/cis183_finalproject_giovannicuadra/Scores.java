
//==========================================================
//Author: Giovanni Cuadra
//Date  : 12-05-2026
//Desc  : Final Project - Shut the Box
//==========================================================

package com.example.cis183_finalproject_giovannicuadra;

import android.content.Intent;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class Scores extends AppCompatActivity
{
    EditText et_j_playerName;
    EditText et_j_minScore;
    EditText et_j_maxScore;

    TextView tv_j_error;

    Button btn_j_filterScores;
    Button btn_j_back;

    ListView lv_j_scoreList;

    ArrayList<Game> listOfGames;

    ScoreListAdapter slAdapter;

    DatabaseHelper dbHelper;

    Intent intent_j_login;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_scores);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) ->
                {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());

                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);

                    return insets;
                });

        //Initialize GUI elements
        et_j_playerName = findViewById(R.id.et_v_scores_playerName);
        et_j_minScore = findViewById(R.id.et_v_scores_minScore);
        et_j_maxScore = findViewById(R.id.et_v_scores_maxScore);
        tv_j_error = findViewById(R.id.tv_v_scores_error);
        btn_j_filterScores = findViewById(R.id.btn_v_scores_filterScores);
        btn_j_back = findViewById(R.id.btn_v_scores_back);
        lv_j_scoreList = findViewById(R.id.lv_v_scores_scoreList);

        //Initialize intent
        intent_j_login = new Intent(
                Scores.this, Login.class);

        //Initialize the database
        dbHelper = new DatabaseHelper(this);

        //Verify that a player is logged in
        if (!SessionData.isLoggedIn())
        {
            returnToLogin();
            return;
        }

        //Initially hide the error message
        tv_j_error.setVisibility(View.INVISIBLE);

        //Initialize the ArrayList and adapter
        listOfGames = new ArrayList<>();
        slAdapter = new ScoreListAdapter(Scores.this, listOfGames);
        lv_j_scoreList.setAdapter(slAdapter);

        displayAllGameData();
        setAllClickListeners();
    }

    private void setAllClickListeners()
    {
        btn_j_back.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                finish();
            }
        });

        btn_j_filterScores.setOnClickListener(
                new View.OnClickListener()
                {
                    @Override
                    public void onClick(View v)
                    {
                        if (checkUserInput())
                        {
                            filterScores();
                        }
                    }
                });
    }

    private void displayAllGameData()
    {
        try
        {
            //Retrieve all games from the database
            listOfGames = dbHelper.getAllGames();

            //Update the ListView
            slAdapter.updateList(listOfGames);

            if (listOfGames.isEmpty())
            {
                displayError("No game scores found");
            }
        }
        catch (SQLiteException e)
        {
            displayError("Error: Unable to retrieve scores");
        }
    }

    private boolean checkUserInput()
    {
        //Hide any previous error messages
        tv_j_error.setVisibility(View.INVISIBLE);

        String minScoreInput = et_j_minScore.getText().toString().trim();
        String maxScoreInput = et_j_maxScore.getText().toString().trim();

        int minScore = 0;
        int maxScore = 45;

        try
        {
            //Only convert populated fields
            if (!minScoreInput.isEmpty())
            {
                minScore = Integer.parseInt(minScoreInput);
            }

            if (!maxScoreInput.isEmpty())
            {
                maxScore = Integer.parseInt(maxScoreInput);
            }
        }
        catch (NumberFormatException e)
        {
            displayError("Error: Scores must be whole numbers");
            return false;
        }

        //Check the minimum score
        if (minScore < 0 || minScore > 45)
        {
            displayError("Error: Minimum score must be between 0 and 45");

            return false;
        }

        //Check the maximum score
        if (maxScore < 0 || maxScore > 45)
        {
            displayError("Error: Maximum score must be between 0 and 45");

            return false;
        }

        //Check that the score range is valid
        if (minScore > maxScore)
        {
            displayError("Error: Minimum score cannot exceed maximum score");

            return false;
        }

        return true;
    }

    private void filterScores()
    {
        //Retrieve the entered filters
        String playerName = et_j_playerName.getText().toString().trim();
        String minScoreInput = et_j_minScore.getText().toString().trim();
        String maxScoreInput = et_j_maxScore.getText().toString().trim();

        //Assign default score values
        int minScore = 0;
        int maxScore = 45;

        //Only convert populated fields
        if (!minScoreInput.isEmpty())
        {
            minScore = Integer.parseInt(minScoreInput);
        }

        if (!maxScoreInput.isEmpty())
        {
            maxScore = Integer.parseInt(maxScoreInput);
        }

        try
        {
            //Retrieve games matching the entered criteria
            listOfGames = dbHelper.findGamesGivenCriteria(playerName, minScore, maxScore);

            //Update the ListView
            slAdapter.updateList(listOfGames);

            //Return to the top of the ListView
            lv_j_scoreList.setSelection(0);

            //Check if any matching games were found
            if (listOfGames.isEmpty())
            {
                displayError("No matching scores found");
            }
        }
        catch (SQLiteException e)
        {
            displayError("Error: Unable to retrieve scores");
        }
    }

    private void displayError(String errorMessage)
    {
        tv_j_error.setText(errorMessage);
        tv_j_error.setVisibility(View.VISIBLE);
    }

    private void returnToLogin()
    {
        SessionData.logout();

        intent_j_login.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent_j_login);

        finish();
    }

    @Override
    protected void onResume()
    {
        super.onResume();

        if (!isFinishing() && !SessionData.isLoggedIn())
        {
            returnToLogin();
        }
    }

    @Override
    protected void onDestroy()
    {
        dbHelper.close();
        super.onDestroy();
    }
}
