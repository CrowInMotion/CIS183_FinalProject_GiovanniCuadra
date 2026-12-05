
//==========================================================
//Author: Giovanni Cuadra
//Date  : 12-05-2026
//Desc  : Final Project - Shut the Box
//==========================================================

package com.example.cis183_finalproject_giovannicuadra;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteStatement;

import java.util.ArrayList;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper
{
    private static final String databaseName = "ShutTheBox.db";
    private static final int databaseVersion = 1;

    private static final String playersTableName = "Players";
    private static final String gamesTableName = "Games";

    public DatabaseHelper(Context context)
    {
        super(context, databaseName, null, databaseVersion);
    }

    //======================================================
    //Database Initialization
    //======================================================
    @Override
    public void onConfigure(SQLiteDatabase db)
    {
        super.onConfigure(db);

        //Enable foreign key constraints
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db)
    {
        //Create the Players table
        db.execSQL("CREATE TABLE " + playersTableName + " (" + "email VARCHAR(100) PRIMARY KEY NOT NULL COLLATE NOCASE, " + "fname VARCHAR(50) NOT NULL, " + "lname VARCHAR(50) NOT NULL, " + "password TEXT NOT NULL)");

        //Create the Games table
        db.execSQL("CREATE TABLE " + gamesTableName + " (" + "id INTEGER PRIMARY KEY AUTOINCREMENT, " + "playerEmail VARCHAR(100) NOT NULL, " + "score INTEGER NOT NULL CHECK(score BETWEEN 0 AND 45), " + "FOREIGN KEY (playerEmail) REFERENCES " + playersTableName + "(email) " + "ON UPDATE CASCADE ON DELETE CASCADE)");

        //Insert dummy data when the database is created
        insertDummyData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion)
    {
        db.execSQL("DROP TABLE IF EXISTS " + gamesTableName);
        db.execSQL("DROP TABLE IF EXISTS " + playersTableName);

        onCreate(db);
    }

    //======================================================
    //Player Database Functions
    //======================================================
    public boolean emailExists(String email)
    {
        SQLiteDatabase db = getReadableDatabase();

        String query = "SELECT COUNT(*) FROM " + playersTableName + " WHERE email = ?";

        try (Cursor cursor = db.rawQuery(
                query, new String[]{email.trim()}))
        {
            if (cursor.moveToFirst())
            {
                return cursor.getInt(0) > 0;
            }

            return false;
        }
    }

    public void addPlayerToDB(Player p)
    {
        SQLiteDatabase db = getWritableDatabase();

        String query = "INSERT INTO " + playersTableName + " (email, fname, lname, password) " + "VALUES (?, ?, ?, ?)";


        db.execSQL(query, new Object[]
                {
                        p.getEmail().trim().toLowerCase(Locale.ROOT),
                        p.getFirstName(),
                        p.getLastName(),
                        p.getPassword()
                });
    }

    public Player getPlayerGivenEmail(String email)
    {
        SQLiteDatabase db = getReadableDatabase();

        String query = "SELECT email, fname, lname, password " + "FROM " + playersTableName + " WHERE email = ?";

        try (Cursor cursor = db.rawQuery(query, new String[]{email.trim()}))
        {
            if (cursor.moveToFirst())
            {
                Player p = new Player();

                p.setEmail(cursor.getString(0));
                p.setFirstName(cursor.getString(1));
                p.setLastName(cursor.getString(2));
                p.setPassword(cursor.getString(3));

                return p;
            }

            return null;
        }
    }

    public Player validateLogin(String email, String password)
    {
        //Retrieve the player associated with the email
        Player p = getPlayerGivenEmail(email);

        //Check that the player exists and the password matches
        if (p != null && p.getPassword().equals(password))
        {
            return p;
        }

        return null;
    }

    public boolean updatePlayer(Player p, String originalEmail)
    {
        SQLiteDatabase db = getWritableDatabase();

        String query = "UPDATE " + playersTableName + " SET email = ?, fname = ?, lname = ?, " + "password = ? WHERE email = ?";

        SQLiteStatement statement = db.compileStatement(query);

        try
        {
            statement.bindString(1, p.getEmail().trim().toLowerCase(Locale.ROOT));

            statement.bindString(2, p.getFirstName());
            statement.bindString(3, p.getLastName());
            statement.bindString(4, p.getPassword());
            statement.bindString(5, originalEmail);

            return statement.executeUpdateDelete() > 0;
        }
        finally
        {
            statement.close();
        }
    }

    public boolean deletePlayer(String email)
    {
        SQLiteDatabase db = getWritableDatabase();

        //Associated games are automatically deleted
        //because of ON DELETE CASCADE
        int deletedRows = db.delete(playersTableName, "email = ?", new String[]{email});

        return deletedRows > 0;
    }

    //======================================================
    //Game Database Functions
    //======================================================
    public void addGameToDB(Game g)
    {
        SQLiteDatabase db = getWritableDatabase();

        String query = "INSERT INTO " + gamesTableName + " (playerEmail, score) VALUES (?, ?)";

        db.execSQL(query, new Object[]
                {
                        g.getPlayer().getEmail(),
                        g.getScore()
                });
    }

    public ArrayList<Game> getAllGames()
    {
        SQLiteDatabase db = getReadableDatabase();

        String query = getGameSelectQuery() + " ORDER BY g.score ASC, g.id ASC";

        return retrieveGames(db, query, new String[]{});
    }

    public ArrayList<Game> getGamesGivenPlayer(String email)
    {
        SQLiteDatabase db = getReadableDatabase();

        String query = getGameSelectQuery() + " WHERE p.email = ?" + " ORDER BY g.score ASC, g.id ASC";

        return retrieveGames(db, query, new String[]{email});
    }

    private String getGameSelectQuery()
    {
        //Join the Games and Players tables
        return "SELECT g.id, g.score, p.email, " + "p.fname, p.lname " + "FROM " + gamesTableName + " g " + "INNER JOIN " + playersTableName + " p " + "ON p.email = g.playerEmail";
    }

    private ArrayList<Game> retrieveGames(SQLiteDatabase db, String query, String[] arguments)
    {
        ArrayList<Game> listOfGames = new ArrayList<>();

        try (Cursor cursor = db.rawQuery(query, arguments))
        {
            while (cursor.moveToNext())
            {
                //Create the player associated with the game
                Player p = new Player();

                p.setEmail(cursor.getString(2));
                p.setFirstName(cursor.getString(3));
                p.setLastName(cursor.getString(4));

                //Create the game object
                Game g = new Game();

                g.setId(cursor.getInt(0));
                g.setScore(cursor.getInt(1));
                g.setPlayer(p);

                listOfGames.add(g);
            }
        }

        return listOfGames;
    }

    //======================================================
    //Player Statistics
    //======================================================
    public int getGamesPlayed(String email)
    {
        SQLiteDatabase db = getReadableDatabase();

        String query = "SELECT COUNT(*) FROM " + gamesTableName + " WHERE playerEmail COLLATE NOCASE = ?";

        try (Cursor cursor = db.rawQuery(query, new String[]{email}))
        {
            if (cursor.moveToFirst())
            {
                return cursor.getInt(0);
            }

            return 0;
        }
    }

    public int getBestScore(String email)
    {
        SQLiteDatabase db = getReadableDatabase();

        String query = "SELECT MIN(score) FROM " + gamesTableName + " WHERE playerEmail COLLATE NOCASE = ?";

        try (Cursor cursor = db.rawQuery(
                query, new String[]{email}))
        {
            if (cursor.moveToFirst() && !cursor.isNull(0))
            {
                return cursor.getInt(0);
            }

            //Return -1 if the player has not played any games
            return -1;
        }
    }

    //======================================================
    //Score Filtering
    //======================================================
    public ArrayList<Game> findGamesGivenCriteria(
            String playerName, int minScore, int maxScore)
    {
        SQLiteDatabase db = getReadableDatabase();

        ArrayList<String> arguments = new ArrayList<>();

        StringBuilder query = new StringBuilder(
                getGameSelectQuery());

        query.append(" WHERE 1 = 1");

        //Filter by player name
        if (playerName != null && !playerName.trim().isEmpty())
        {
            query.append(" AND instr(lower(p.fname || ' ' || " +
                    "p.lname), lower(?)) > 0");

            arguments.add(playerName.trim());
        }

        //Filter by minimum score
        query.append(" AND g.score >= ?");
        arguments.add(String.valueOf(minScore));

        //Filter by maximum score
        query.append(" AND g.score <= ?");
        arguments.add(String.valueOf(maxScore));

        //Sort scores from lowest to highest
        query.append(" ORDER BY g.score ASC, g.id ASC");

        return retrieveGames(db, query.toString(), arguments.toArray(new String[0]));
    }

    //======================================================
    //Dummy Data
    //======================================================

    private void insertDummyData(SQLiteDatabase db)
    {
        //Insert four unique players
        insertDummyPlayer(db, "Philip", "Philipson", "philip@example.com", "Password123");

        insertDummyPlayer(db, "Frederick", "Frederickson", "frederick@example.com", "Password123");

        insertDummyPlayer(db, "Robert", "Robertson", "robert@example.com", "Password123");

        insertDummyPlayer(db, "Peter", "Peterson", "peter@example.com", "Password123");

        //Insert Philip's games
        insertDummyGame(db, "philip@example.com", 12);
        insertDummyGame(db, "philip@example.com", 5);
        insertDummyGame(db, "philip@example.com", 23);
        insertDummyGame(db, "philip@example.com", 8);

        //Insert Frederick's games
        insertDummyGame(db, "frederick@example.com", 0);
        insertDummyGame(db, "frederick@example.com", 15);
        insertDummyGame(db, "frederick@example.com", 9);
        insertDummyGame(db, "frederick@example.com", 21);

        //Insert Robert's games
        insertDummyGame(db, "robert@example.com", 7);
        insertDummyGame(db, "robert@example.com", 18);
        insertDummyGame(db, "robert@example.com", 3);
        insertDummyGame(db, "robert@example.com", 25);

        //Insert Peter's games
        insertDummyGame(db, "peter@example.com", 32);
        insertDummyGame(db, "peter@example.com", 14);
        insertDummyGame(db, "peter@example.com", 6);
        insertDummyGame(db, "peter@example.com", 11);
    }

    private void insertDummyPlayer(SQLiteDatabase db, String firstName, String lastName, String email, String password)
    {
        String query = "INSERT INTO " + playersTableName + " (email, fname, lname, password) " + "VALUES (?, ?, ?, ?)";

        db.execSQL(query, new Object[]{email, firstName, lastName, password});
    }

    private void insertDummyGame(SQLiteDatabase db,
                                 String email, int score)
    {
        String query = "INSERT INTO " + gamesTableName + " (playerEmail, score) VALUES (?, ?)";

        db.execSQL(query, new Object[]{email, score});
    }
}