//==========================================================
//Author: Giovanni Cuadra
//Date  : 12-05-2026
//Desc  : Final Project - Shut the Box
//==========================================================

package com.example.cis183_finalproject_giovannicuadra;

public class SessionData
{
    private static Player loggedInPlayer;

    //Retrieve the currently logged-in player
    public static Player getLoggedInPlayer()
    {
        return loggedInPlayer;
    }

    //Assign the currently logged-in player
    public static void setLoggedInPlayer(Player loggedInPlayer)
    {
        SessionData.loggedInPlayer = loggedInPlayer;
    }

    //Check if a player is currently logged in
    public static boolean isLoggedIn()
    {
        return loggedInPlayer != null;
    }

    //Clear the current session
    public static void logout()
    {
        loggedInPlayer = null;
    }
}