//==========================================================
//Author: Giovanni Cuadra
//Date  : 12-05-2026
//Desc  : Final Project - Shut the Box
//==========================================================

package com.example.cis183_finalproject_giovannicuadra;

public class Game
{
    private Integer id;
    private Player player;
    private Integer score;

    //Default constructor
    public Game()
    {
    }

    //Overloaded constructor
    public Game (Integer id, Player player, Integer score)
    {
        this.id = id;
        this.player = player;
        this.score = score;
    }

    //Constructor for newly completed games
    public Game(Player player, Integer score)
    {
        this.player = player;
        this.score = score;
    }

    //Getters
    public Integer getId()
    {
        return id;
    }

    public Player getPlayer()
    {
        return player;
    }

    public Integer getScore()
    {
        return score;
    }

    //Setters
    public void setId(Integer id)
    {
        this.id = id;
    }

    public void setPlayer(Player player)
    {
        this.player = player;
    }

    public void setScore(Integer score)
    {
        this.score = score;
    }
}