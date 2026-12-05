//==========================================================
//Author: Giovanni Cuadra
//Date  : 12-05-2026
//Desc  : Final Project - Shut the Box
//==========================================================
package com.example.cis183_finalproject_giovannicuadra;

import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class Registration extends AppCompatActivity
{
    EditText et_j_firstName;
    EditText et_j_lastName;
    EditText et_j_email;
    EditText et_j_password;
    EditText et_j_confirmPassword;

    TextView tv_j_error;

    Button btn_j_register;
    Button btn_j_back;

    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registration);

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
        et_j_firstName = findViewById(R.id.et_v_registration_firstName);
        et_j_lastName = findViewById(R.id.et_v_registration_lastName);
        et_j_email = findViewById(R.id.et_v_registration_email);
        et_j_password = findViewById(R.id.et_v_registration_password);
        et_j_confirmPassword = findViewById(R.id.et_v_registration_confirmPassword);
        tv_j_error = findViewById(R.id.tv_v_registration_error);
        btn_j_register = findViewById(R.id.btn_v_registration_register);
        btn_j_back = findViewById(R.id.btn_v_registration_back);

        //Initialize the database
        dbHelper = new DatabaseHelper(this);

        //Initially hide the error message
        tv_j_error.setVisibility(View.INVISIBLE);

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

        btn_j_register.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                if (checkUserInput())
                {
                    registerPlayer();
                }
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

        String confirmPassword =
                et_j_confirmPassword.getText().toString();

        //Check that all required fields are populated
        if (firstName.isEmpty() || lastName.isEmpty() ||
                email.isEmpty() || password.trim().isEmpty() ||
                confirmPassword.trim().isEmpty())
        {
            displayError("Error: All fields are required");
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

        //Check the minimum password length
        if (password.length() < 8)
        {
            displayError("Error: Password must contain at least 8 characters");
            return false;
        }

        //Check that the passwords match
        if (!password.equals(confirmPassword))
        {
            displayError("Error: Passwords do not match");
            return false;
        }

        return true;
    }

    private void registerPlayer()
    {
        //Retrieve the player's information
        String firstName = et_j_firstName.getText().toString().trim();
        String lastName = et_j_lastName.getText().toString().trim();

        String email = et_j_email.getText().toString().trim().toLowerCase(Locale.ROOT);

        String password = et_j_password.getText().toString();

        try
        {
            //Check that the email is not already registered
            if (dbHelper.emailExists(email))
            {
                displayError("Error: Email is already registered");
                return;
            }

            //Create the player object
            Player p = new Player();

            p.setFirstName(firstName);
            p.setLastName(lastName);
            p.setEmail(email);
            p.setPassword(password);

            //Insert the player into the database
            dbHelper.addPlayerToDB(p);

            //Display a confirmation message
            Toast.makeText(Registration.this, "Account successfully created!", Toast.LENGTH_SHORT).show();

            //Return to the Login screen
            finish();
        }
        catch (SQLiteException e)
        {
            displayError("Error: Unable to create account");
        }
    }

    private void displayError(String errorMessage)
    {
        tv_j_error.setText(errorMessage);
        tv_j_error.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onDestroy()
    {
        dbHelper.close();
        super.onDestroy();
    }
}
