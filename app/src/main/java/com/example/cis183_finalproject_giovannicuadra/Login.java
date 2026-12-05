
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

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Login extends AppCompatActivity
{
    EditText et_j_email;
    EditText et_j_password;

    TextView tv_j_error;
    TextView tv_j_create;

    Button btn_j_login;

    Intent intent_j_main;
    Intent intent_j_registration;

    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) ->
                {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());

                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);

                    return insets;
                });

        //Initialize GUI elements
        et_j_email = findViewById(R.id.et_v_login_email);
        et_j_password = findViewById(R.id.et_v_login_password);

        tv_j_error = findViewById(R.id.tv_v_login_error);
        tv_j_create = findViewById(R.id.tv_v_login_create);

        btn_j_login = findViewById(R.id.btn_v_login_login);

        //Initialize intents
        intent_j_main = new Intent(Login.this, MainActivity.class);

        intent_j_registration = new Intent(Login.this, Registration.class);

        //Initialize the database
        dbHelper = new DatabaseHelper(this);

        //Initially hide the error message
        tv_j_error.setVisibility(View.INVISIBLE);

        setAllClickListeners();
    }

    private void setAllClickListeners()
    {
        btn_j_login.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                if (checkUserInput())
                {
                    loginPlayer();
                }
            }
        });

        tv_j_create.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                startActivity(intent_j_registration);
            }
        });
    }

    private boolean checkUserInput()
    {
        //Hide any previous error messages
        tv_j_error.setVisibility(View.INVISIBLE);

        String email = et_j_email.getText().toString().trim();
        String password = et_j_password.getText().toString();

        //Check that all required fields are populated
        if (email.isEmpty() || password.trim().isEmpty())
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

        return true;
    }

    private void loginPlayer()
    {
        //Retrieve the entered credentials
        String email = et_j_email.getText().toString().trim();
        String password = et_j_password.getText().toString();

        try
        {
            //Validate the player's credentials
            Player p = dbHelper.validateLogin(email, password);

            if (p != null)
            {
                //Store the currently logged-in player
                SessionData.setLoggedInPlayer(p);

                //Clear the previous activity stack
                intent_j_main.setFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK |
                                Intent.FLAG_ACTIVITY_CLEAR_TASK);

                //Navigate to the main menu
                startActivity(intent_j_main);

                finish();
            }
            else
            {
                displayError("Error: Invalid email or password");
            }
        }
        catch (SQLiteException e)
        {
            displayError("Error: Unable to access database");
        }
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

        //Clear previous passwords and error messages
        et_j_password.setText("");
        tv_j_error.setVisibility(View.INVISIBLE);
    }

    @Override
    protected void onDestroy()
    {
        dbHelper.close();
        super.onDestroy();
    }
}
