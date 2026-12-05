//==========================================================
//Author: Giovanni Cuadra
//Date  : 12-05-2026
//Desc  : Final Project - Shut the Box
//==========================================================

package com.example.cis183_finalproject_giovannicuadra;

import android.content.Intent;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class EditProfile extends AppCompatActivity
{
    EditText et_j_firstName;
    EditText et_j_lastName;
    EditText et_j_email;
    EditText et_j_password;
    EditText et_j_confirmPassword;

    TextView tv_j_error;

    Button btn_j_save;
    Button btn_j_deleteAccount;
    Button btn_j_back;

    Intent intent_j_login;

    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_profile);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) ->
                {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);

                    return insets;
                });

        //Initialize GUI elements
        et_j_firstName = findViewById(R.id.et_v_editProfile_firstName);
        et_j_lastName = findViewById(R.id.et_v_editProfile_lastName);
        et_j_email = findViewById(R.id.et_v_editProfile_email);
        et_j_password = findViewById(R.id.et_v_editProfile_password);
        et_j_confirmPassword = findViewById(R.id.et_v_editProfile_confirmPassword);
        tv_j_error = findViewById(R.id.tv_v_editProfile_error);
        btn_j_save = findViewById(R.id.btn_v_editProfile_save);
        btn_j_deleteAccount = findViewById(R.id.btn_v_editProfile_deleteAccount);
        btn_j_back = findViewById(R.id.btn_v_editProfile_back);

        //Initialize intent
        intent_j_login = new Intent(EditProfile.this, Login.class);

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

        displayPlayerData();
        setAllClickListeners();
    }

    private void displayPlayerData()
    {
        //Retrieve the currently logged-in player
        Player p = SessionData.getLoggedInPlayer();

        //Populate the player's existing information
        et_j_firstName.setText(p.getFirstName());
        et_j_lastName.setText(p.getLastName());
        et_j_email.setText(p.getEmail());

        //Leave password fields empty
        et_j_password.setText("");
        et_j_confirmPassword.setText("");

        et_j_password.setHint("New Password (Optional)");
        et_j_confirmPassword.setHint("Confirm New Password");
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

        btn_j_save.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                if (checkUserInput())
                {
                    updatePlayer();
                }
            }
        });

        btn_j_deleteAccount.setOnClickListener(
                new View.OnClickListener()
                {
                    @Override
                    public void onClick(View v)
                    {
                        confirmDeleteAccount();
                    }
                });
    }

    private boolean checkUserInput()
    {
        //Hide any previous error messages
        tv_j_error.setVisibility(View.INVISIBLE);

        String firstName = et_j_firstName.getText().toString().trim();
        String lastName = et_j_lastName.getText().toString().trim();
        String email = et_j_email.getText().toString().trim();
        String password = et_j_password.getText().toString();

        String confirmPassword = et_j_confirmPassword.getText().toString();

        //Check that all required fields are populated
        if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty())
        {
            displayError("Error: All required fields must be populated");
            return false;
        }

        //Check that the email address is valid
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches())
        {
            displayError("Error: Invalid email address");
            return false;
        }

        //Check the maximum name lengths
        if (firstName.length() > 50 || lastName.length() > 50)
        {
            displayError("Error: Names cannot exceed 50 characters");
            return false;
        }

        //Check the maximum email length
        if (email.length() > 100)
        {
            displayError("Error: Email cannot exceed 100 characters");
            return false;
        }

        //Only validate passwords if the player is changing them
        if (!password.isEmpty() || !confirmPassword.isEmpty())
        {
            if (password.trim().isEmpty() || confirmPassword.trim().isEmpty())
            {
                displayError("Error: Both password fields are required");
                return false;
            }

            if (password.length() < 8)
            {
                displayError("Error: Password must contain at least 8 characters");
                return false;
            }

            if (!password.equals(confirmPassword))
            {
                displayError("Error: Passwords do not match");
                return false;
            }
        }

        return true;
    }

    private void updatePlayer()
    {
        //Retrieve the currently logged-in player
        Player currentPlayer = SessionData.getLoggedInPlayer();

        if (currentPlayer == null)
        {
            returnToLogin();
            return;
        }

        //Store the original email before making changes
        String originalEmail = currentPlayer.getEmail();

        //Retrieve the updated information
        String firstName = et_j_firstName.getText().toString().trim();
        String lastName = et_j_lastName.getText().toString().trim();

        String email = et_j_email.getText().toString().trim().toLowerCase(Locale.ROOT);
        String password = et_j_password.getText().toString();

        try
        {
            //Check if the player is changing their email
            if (!originalEmail.equalsIgnoreCase(email))
            {
                //Check that the new email is not already registered
                if (dbHelper.emailExists(email))
                {
                    displayError("Error: Email is already registered");
                    return;
                }
            }

            //Keep the existing password if no new password was entered
            if (password.isEmpty())
            {
                password = currentPlayer.getPassword();
            }

            //Create a player object containing the updated information
            Player updatedPlayer = new Player();

            updatedPlayer.setFirstName(firstName);
            updatedPlayer.setLastName(lastName);
            updatedPlayer.setEmail(email);
            updatedPlayer.setPassword(password);

            //Update the player in the database
            if (dbHelper.updatePlayer(updatedPlayer, originalEmail))
            {
                //Update the current session
                SessionData.setLoggedInPlayer(updatedPlayer);

                //Display a confirmation message
                Toast.makeText(EditProfile.this, "Profile successfully updated!", Toast.LENGTH_SHORT).show();

                //Return to the main menu
                finish();
            }
            else
            {
                displayError("Error: Unable to update profile");
            }
        }
        catch (SQLiteException e)
        {
            displayError("Error: Unable to update profile");
        }
    }

    private void confirmDeleteAccount()
    {
        //Display a confirmation dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(EditProfile.this);
        builder.setTitle("Delete Account?");
        builder.setMessage("Are you sure you want to delete your account? " + "All of your game scores will also be deleted. " + "This action cannot be undone.");

        builder.setPositiveButton("Delete", (dialog, which) ->
        {
            deleteAccount();
        });

        builder.setNegativeButton("Cancel", (dialog, which) ->
        {
            dialog.dismiss();
        });

        builder.show();
    }

    private void deleteAccount()
    {
        //Retrieve the currently logged-in player
        Player p = SessionData.getLoggedInPlayer();

        if (p == null)
        {
            returnToLogin();
            return;
        }

        try
        {
            //Delete the player and their associated games
            if (dbHelper.deletePlayer(p.getEmail()))
            {
                Toast.makeText(EditProfile.this, "Account successfully deleted", Toast.LENGTH_SHORT).show();

                returnToLogin();
            }
            else
            {
                displayError("Error: Unable to delete account");
            }
        }
        catch (SQLiteException e)
        {
            displayError("Error: Unable to delete account");
        }
    }

    private void returnToLogin()
    {
        //Clear the current session
        SessionData.logout();

        //Clear the previous activity stack
        intent_j_login.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK);

        //Return to Login
        startActivity(intent_j_login);

        finish();
    }

    private void displayError(String errorMessage)
    {
        tv_j_error.setText(errorMessage);
        tv_j_error.setVisibility(View.VISIBLE);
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
