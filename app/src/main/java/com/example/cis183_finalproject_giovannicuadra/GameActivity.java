
//==========================================================
//Author: Giovanni Cuadra
//Date  : 12-05-2026
//Desc  : Final Project - Shut the Box
//==========================================================

package com.example.cis183_finalproject_giovannicuadra;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.sqlite.SQLiteException;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class GameActivity extends AppCompatActivity
{
    Button btn_j_tile1;
    Button btn_j_tile2;
    Button btn_j_tile3;
    Button btn_j_tile4;
    Button btn_j_tile5;
    Button btn_j_tile6;
    Button btn_j_tile7;
    Button btn_j_tile8;
    Button btn_j_tile9;

    Button btn_j_rollDice;
    Button btn_j_quit;

    ImageView iv_j_dice1;
    ImageView iv_j_dice2;

    TextView tv_j_rollTotal;
    TextView tv_j_remainingTotal;
    TextView tv_j_ptsLeft;
    TextView tv_j_bestScore;

    Button[] tileButtons;

    GameManager gameManager;
    DatabaseHelper dbHelper;

    Intent intent_j_login;

    private boolean scoreSaved = false;

    //Tile colors
    private final int availableColor = Color.parseColor("#D7B98E");
    private final int selectedColor = Color.parseColor("#FFB300");
    private final int unavailableColor = Color.parseColor("#9E9E9E");
    private final int shutColor = Color.parseColor("#424242");

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_game);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) ->
                {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);

                    return insets;
                });

        //Initialize tile buttons
        btn_j_tile1 = findViewById(R.id.btn_v_game_tile1);
        btn_j_tile2 = findViewById(R.id.btn_v_game_tile2);
        btn_j_tile3 = findViewById(R.id.btn_v_game_tile3);
        btn_j_tile4 = findViewById(R.id.btn_v_game_tile4);
        btn_j_tile5 = findViewById(R.id.btn_v_game_tile5);
        btn_j_tile6 = findViewById(R.id.btn_v_game_tile6);
        btn_j_tile7 = findViewById(R.id.btn_v_game_tile7);
        btn_j_tile8 = findViewById(R.id.btn_v_game_tile8);
        btn_j_tile9 = findViewById(R.id.btn_v_game_tile9);

        //Initialize remaining GUI elements
        btn_j_rollDice = findViewById(R.id.btn_v_game_rollDice);
        btn_j_quit = findViewById(R.id.btn_v_game_quit);

        iv_j_dice1 = findViewById(R.id.iv_v_game_dice1);
        iv_j_dice2 = findViewById(R.id.iv_v_game_dice2);

        tv_j_rollTotal = findViewById(R.id.tv_v_game_rollTotal);
        tv_j_remainingTotal = findViewById(R.id.tv_v_game_remainingTotal);
        tv_j_ptsLeft = findViewById(R.id.tv_v_game_ptsLeft);
        tv_j_bestScore = findViewById(R.id.tv_v_game_bestScore);

        //Store tile buttons in an array
        tileButtons = new Button[]{btn_j_tile1, btn_j_tile2, btn_j_tile3, btn_j_tile4, btn_j_tile5, btn_j_tile6, btn_j_tile7, btn_j_tile8, btn_j_tile9};

        //Initialize the game manager and database
        gameManager = new GameManager();
        dbHelper = new DatabaseHelper(this);

        //Initialize intent
        intent_j_login = new Intent(GameActivity.this, Login.class);

        //Verify that a player is logged in
        if (!SessionData.isLoggedIn())
        {
            returnToLogin();
            return;
        }

        setAllClickListeners();
        setBackButtonListener();
        startNewGame();
    }

    private void setAllClickListeners()
    {
        //Assign a click listener to each tile button
        for (int i = 0; i < tileButtons.length; i++)
        {
            final int number = i + 1;

            tileButtons[i].setOnClickListener(new View.OnClickListener()
                    {
                        @Override
                        public void onClick(View v)
                        {
                            selectTile(number);
                        }
                    });
        }

        btn_j_rollDice.setOnClickListener(new View.OnClickListener()
                {
                    @Override
                    public void onClick(View v)
                    {
                        //Start another game if the current game has ended
                        if (gameManager.isGameOver())
                        {
                            //Retry saving if the previous attempt failed
                            if (!scoreSaved && !saveGame())
                            {
                                return;
                            }

                            startNewGame();
                        }
                        else
                        {
                            rollDice();
                        }
                    }
                });

        btn_j_quit.setOnClickListener(new View.OnClickListener()
                {
                    @Override
                    public void onClick(View v)
                    {
                        quitGame();
                    }
                });
    }

    private void startNewGame()
    {
        //Reset the game manager
        gameManager.startNewGame();

        //Allow the new game's score to be saved
        scoreSaved = false;

        //Assign the tile numbers
        for (int i = 0; i < tileButtons.length; i++)
        {
            tileButtons[i].setText(String.valueOf(i + 1));
        }

        //Reset the GUI
        btn_j_rollDice.setText("Roll Dice");
        btn_j_quit.setText("Quit");

        updateGameDisplay();
        updateBestScore();
    }

    private void updatePointsLeft()
    {
        int pointsLeft = gameManager.calculateScore();
        tv_j_ptsLeft.setText("Left " + pointsLeft + " pts");
    }

    private void updateBestScore()
    {
        Player p = SessionData.getLoggedInPlayer();
        int bestScore = dbHelper.getBestScore(p.getEmail());

        if (bestScore == -1)
        {
            tv_j_bestScore.setText("Your Best: N/A");
        }
        else
        {
            tv_j_bestScore.setText("Your Best: " + bestScore);
        }
    }

    private void rollDice()
    {
        //Verify that the player can roll
        if (!gameManager.canRollDice())
        {
            return;
        }

        //Submit the previous selection and roll again
        gameManager.rollDice();

        //Update the GUI
        updateGameDisplay();

        //Check if the game has ended
        if (gameManager.isGameOver())
        {
            displayGameOver();
        }
    }

    private void selectTile(int number)
    {
        //Select or deselect the number
        gameManager.selectNumber(number);

        //Update the GUI
        updateGameDisplay();
    }

    private void updateGameDisplay()
    {
        updateTileButtons();
        updateDiceImages();
        updateRollButton();
        updateRollTotal();
        updateRemainingTotal();
        updatePointsLeft();
    }

    private void updateTileButtons()
    {
        for (int i = 0; i < tileButtons.length; i++)
        {
            int number = i + 1;

            Button currentButton = tileButtons[i];

            //Check if the tile has been permanently shut
            if (!gameManager.isNumberAvailable(number))
            {
                currentButton.setEnabled(false);
                currentButton.setBackgroundTintList(ColorStateList.valueOf(shutColor));
                currentButton.setTextColor(Color.GRAY);
            }

            //Check if the game has ended
            else if (gameManager.isGameOver())
            {
                currentButton.setEnabled(false);
                currentButton.setBackgroundTintList(ColorStateList.valueOf(unavailableColor));
                currentButton.setTextColor(Color.WHITE);
            }

            //Check if the tile is currently selected
            else if (gameManager.isNumberSelected(number))
            {
                currentButton.setEnabled(true);
                currentButton.setBackgroundTintList(ColorStateList.valueOf(selectedColor));
                currentButton.setTextColor(Color.BLACK);
            }

            //Disable all tiles until the dice have been rolled
            else if (!gameManager.isDiceRolled())
            {
                currentButton.setEnabled(false);
                currentButton.setBackgroundTintList(ColorStateList.valueOf(unavailableColor));
                currentButton.setTextColor(Color.WHITE);
            }

            //Check if the tile can be selected
            else if (gameManager.isNumberSelectable(number))
            {
                currentButton.setEnabled(true);
                currentButton.setBackgroundTintList(ColorStateList.valueOf(availableColor));
                currentButton.setTextColor(Color.BLACK);
            }

            //Temporarily disable unavailable tiles
            else
            {
                currentButton.setEnabled(false);
                currentButton.setBackgroundTintList(ColorStateList.valueOf(unavailableColor));
                currentButton.setTextColor(Color.WHITE);
            }
        }
    }

    private void updateDiceImages()
    {
        //Dice drawable resources will be added later
        int dice1 = gameManager.getDice1();
        int dice2 = gameManager.getDice2();

        if (dice1 == 0 || dice2 == 0)
        {
            iv_j_dice1.setVisibility(View.INVISIBLE);
            iv_j_dice2.setVisibility(View.INVISIBLE);
        }
        else
        {
            iv_j_dice1.setVisibility(View.VISIBLE);
            iv_j_dice2.setVisibility(View.VISIBLE);
        }
    }

    private void updateRollButton()
    {
        //Check if the game has ended
        if (gameManager.isGameOver())
        {
            btn_j_rollDice.setEnabled(true);
            btn_j_rollDice.setText("Play Again");
        }

        //Check if the selected numbers will shut the entire box
        else if (gameManager.willShutBox())
        {
            btn_j_rollDice.setEnabled(true);
            btn_j_rollDice.setText("Finish Game");
        }

        //Enable rolling only when the combination is complete
        else
        {
            btn_j_rollDice.setText("Roll Dice");

            btn_j_rollDice.setEnabled(gameManager.canRollDice());
        }
    }

    private void updateRollTotal()
    {
        int rollTotal = gameManager.getRollTotal();

        if (rollTotal == 0)
        {
            tv_j_rollTotal.setText("Roll Total: --");
        }
        else
        {
            //Only display the total of the dice
            tv_j_rollTotal.setText("Roll Total: " + rollTotal);
        }
    }

    private void updateRemainingTotal()
    {
        //Check if the game has ended
        if (gameManager.isGameOver())
        {
            tv_j_remainingTotal.setText("Final Score: " + gameManager.calculateScore());
        }

        //Check if the player has rolled yet
        else if (!gameManager.isDiceRolled())
        {
            tv_j_remainingTotal.setText(
                    "Roll the dice to begin");
        }

        //Check if the selected numbers will shut the entire box
        else if (gameManager.willShutBox())
        {
            tv_j_remainingTotal.setText("All tiles selected! Finish the game.");
        }

        //Check if the combination is complete
        else if (gameManager.canSubmit())
        {
            tv_j_remainingTotal.setText("Combination complete! Roll again.");
        }

        //Check if no numbers have been selected
        else if (gameManager.calculateSelectedTotal() == 0)
        {
            tv_j_remainingTotal.setText("Select tiles that add up to " + gameManager.getRollTotal());
        }

        //Display how much more is needed
        else
        {
            tv_j_remainingTotal.setText(gameManager.getRemainingTotal() + " more to go");
        }
    }

    private boolean saveGame()
    {
        //Only save completed games
        if (!gameManager.isGameOver())
        {
            return false;
        }

        //Prevent duplicate game records
        if (scoreSaved)
        {
            return true;
        }

        //Retrieve the currently logged-in player
        Player p = SessionData.getLoggedInPlayer();

        if (p == null)
        {
            returnToLogin();
            return false;
        }

        //Retrieve the final score
        int score = gameManager.calculateScore();

        //Create the completed game object
        Game g = new Game(p, score);

        try
        {
            //Save the completed game to the database
            dbHelper.addGameToDB(g);

            scoreSaved = true;
            updateBestScore();

            return true;
        }
        catch (SQLiteException e)
        {
            Toast.makeText(GameActivity.this,
                    "Error: Unable to save game",
                    Toast.LENGTH_LONG).show();

            return false;
        }
    }

    private void displayGameOver()
    {
        //Save the completed game
        boolean saved = saveGame();

        if (isFinishing())
        {
            return;
        }

        int finalScore = gameManager.calculateScore();

        String title;
        String message;

        //Check for a perfect game
        if (finalScore == 0)
        {
            title = "You Shut the Box!";

            message = "Congratulations! You shut every tile.";
        }
        else
        {
            title = "Game Over";

            message = "You rolled " + gameManager.getRollTotal() + ", but none of the remaining tiles " + "add up to it.";
        }

        message += "\n\nFinal Score: " + finalScore;

        if (saved)
        {
            message += "\nYour score has been saved.";
        }
        else
        {
            message += "\nYour score could not be saved.";
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(GameActivity.this);

        builder.setTitle(title);
        builder.setMessage(message);

        builder.setPositiveButton("Play Again", (dialog, which) ->
        {
            if (scoreSaved || saveGame())
            {
                startNewGame();
            }
        });

        builder.setNegativeButton("Main Menu", (dialog, which) ->
        {
            quitGame();
        });

        builder.setCancelable(false);

        builder.show();
    }

    private void quitGame()
    {
        //A completed and saved game can be exited immediately
        if (gameManager.isGameOver() && scoreSaved)
        {
            finish();
            return;
        }

        AlertDialog.Builder builder =
                new AlertDialog.Builder(GameActivity.this);

        builder.setTitle("Quit Game?");

        if (gameManager.isGameOver())
        {
            builder.setMessage("Your completed game's score has not been saved. " + "Are you sure you want to leave?");
        }
        else
        {
            builder.setMessage("Are you sure you want to quit? " + "Your current game will not be saved.");
        }

        builder.setPositiveButton("Quit", (dialog, which) ->
        {
            finish();
        });

        builder.setNegativeButton("Cancel", (dialog, which) ->
        {
            dialog.dismiss();
        });

        builder.show();
    }

    private void setBackButtonListener()
    {
        //Make the Android Back button behave like Quit
        getOnBackPressedDispatcher().addCallback(
                this, new OnBackPressedCallback(true)
                {
                    @Override
                    public void handleOnBackPressed()
                    {
                        quitGame();
                    }
                });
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
