//==========================================================
//Author: Giovanni Cuadra
//Date  : 12-05-2026
//Desc  : Final Project - Shut the Box
//==========================================================

package com.example.cis183_finalproject_giovannicuadra;

import java.util.ArrayList;
import java.util.Random;

public class GameManager
{
    private ArrayList<Integer> availableNumbers;
    private ArrayList<Integer> selectedNumbers;

    private ArrayList<ArrayList<Integer>> validCombinations;

    private Random random;

    private int dice1;
    private int dice2;
    private int rollTotal;

    private boolean diceRolled;
    private boolean gameOver;

    public GameManager()
    {
        availableNumbers = new ArrayList<>();
        selectedNumbers = new ArrayList<>();
        validCombinations = new ArrayList<>();

        random = new Random();

        startNewGame();
    }

    public void startNewGame()
    {
        //Clear all previous game data
        availableNumbers.clear();
        selectedNumbers.clear();
        validCombinations.clear();

        //Populate the available numbers
        for (int i = 1; i <= 9; i++)
        {
            availableNumbers.add(i);
        }

        //Reset the dice
        dice1 = 0;
        dice2 = 0;
        rollTotal = 0;

        //Reset the game state
        diceRolled = false;
        gameOver = false;
    }

    public void rollDice()
    {
        //Prevent rolling after game over
        if (gameOver)
        {
            return;
        }

        //Check if the player is completing an existing roll
        if (diceRolled)
        {
            //Prevent rolling with an incomplete combination
            if (!canSubmit())
            {
                return;
            }

            //Permanently shut the selected numbers
            submitSelectedNumbers();

            //Do not roll again if all numbers have been shut
            if (gameOver)
            {
                return;
            }
        }

        //Roll two six-sided dice
        dice1 = random.nextInt(6) + 1;
        dice2 = random.nextInt(6) + 1;

        rollTotal = dice1 + dice2;

        //Clear previous selections and combinations
        selectedNumbers.clear();
        validCombinations.clear();

        //Find all valid combinations for the current roll
        findValidCombinations(0, rollTotal, new ArrayList<Integer>());

        diceRolled = true;

        //Check if the player has any valid moves
        checkGameOver();
    }

    private void findValidCombinations(
            int startIndex,
            int remainingTotal,
            ArrayList<Integer> currentCombination)
    {
        //A valid combination has been found
        if (remainingTotal == 0)
        {
            validCombinations.add(new ArrayList<>(currentCombination));

            return;
        }

        //Check each remaining available number
        for (int i = startIndex; i < availableNumbers.size(); i++)
        {
            int number = availableNumbers.get(i);

            //Only consider numbers that fit the remaining total
            if (number <= remainingTotal)
            {
                //Add the number to the current combination
                currentCombination.add(number);

                //Find additional numbers for the combination
                findValidCombinations(i + 1, remainingTotal - number, currentCombination);

                //Remove the number before trying another combination
                currentCombination.remove(currentCombination.size() - 1);
            }
        }
    }

    public boolean isNumberAvailable(int number)
    {
        return availableNumbers.contains(number);
    }

    public boolean isNumberSelected(int number)
    {
        return selectedNumbers.contains(number);
    }

    public boolean isNumberSelectable(int number)
    {
        //Numbers cannot be selected before rolling or after game over
        if (!diceRolled || gameOver)
        {
            return false;
        }

        //Permanently shut numbers cannot be selected
        if (!availableNumbers.contains(number))
        {
            return false;
        }

        //Allow selected numbers to be deselected
        if (selectedNumbers.contains(number))
        {
            return true;
        }

        //Check all valid combinations
        for (ArrayList<Integer> combination : validCombinations)
        {
            //Check whether the combination contains all selected numbers
            if (combination.containsAll(selectedNumbers))
            {
                //Check whether this number belongs to the combination
                if (combination.contains(number))
                {
                    return true;
                }
            }
        }

        return false;
    }

    public void selectNumber(int number)
    {
        //Verify that the number can be selected
        if (!isNumberSelectable(number))
        {
            return;
        }

        //Deselect the number if it is already selected
        if (selectedNumbers.contains(number))
        {
            deselectNumber(number);
            return;
        }

        //Add the number to the selected numbers
        selectedNumbers.add(number);
    }

    public void deselectNumber(int number)
    {
        //Prevent deselection outside of an active roll
        if (!diceRolled || gameOver)
        {
            return;
        }

        selectedNumbers.remove(Integer.valueOf(number));
    }

    public int calculateSelectedTotal()
    {
        int total = 0;

        //Add together all selected numbers
        for (int number : selectedNumbers)
        {
            total += number;
        }

        return total;
    }

    public int getRemainingTotal()
    {
        //Calculate how much more is needed to match the roll
        return rollTotal - calculateSelectedTotal();
    }

    public boolean canSubmit()
    {
        //Check whether the selected numbers match the roll
        return diceRolled && !gameOver && !selectedNumbers.isEmpty() && calculateSelectedTotal() == rollTotal;
    }

    public boolean canRollDice()
    {
        //Prevent rolling after game over
        if (gameOver)
        {
            return false;
        }

        //Allow the initial roll or a completed combination
        return !diceRolled || canSubmit();
    }

    public boolean willShutBox()
    {
        //Check whether submitting will shut all remaining numbers
        return canSubmit() && selectedNumbers.size() == availableNumbers.size();
    }

    public void submitSelectedNumbers()
    {
        //Only shut the numbers if the combination is valid
        if (canSubmit())
        {
            shutSelectedNumbers();
        }
    }

    private void shutSelectedNumbers()
    {
        //Remove selected numbers from the available numbers
        availableNumbers.removeAll(selectedNumbers);

        //Clear the current selections and combinations
        selectedNumbers.clear();
        validCombinations.clear();

        //Allow the player to roll again
        diceRolled = false;

        //Check whether all numbers have been shut
        checkGameOver();
    }

    private void checkGameOver()
    {
        //Check if the player has shut the entire box
        if (availableNumbers.isEmpty())
        {
            gameOver = true;
            diceRolled = false;
        }

        //Check if the current roll has no valid combinations
        else if (diceRolled && validCombinations.isEmpty())
        {
            gameOver = true;
            diceRolled = false;
        }
    }

    public int calculateScore()
    {
        int score = 0;

        //Add together all remaining available numbers
        for (int number : availableNumbers)
        {
            score += number;
        }

        return score;
    }

    public int getDice1()
    {
        return dice1;
    }

    public int getDice2()
    {
        return dice2;
    }

    public int getRollTotal()
    {
        return rollTotal;
    }

    public boolean isDiceRolled()
    {
        return diceRolled;
    }

    public boolean isGameOver()
    {
        return gameOver;
    }
}
