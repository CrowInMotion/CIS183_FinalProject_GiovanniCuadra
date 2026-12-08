//==========================================================
//Author: Giovanni Cuadra
//Date  : 12-05-2026
//Desc  : Final Project - Shut the Box
//==========================================================

package com.example.cis183_finalproject_giovannicuadra;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;

public class ScoreListAdapter extends BaseAdapter
{
    Context context;
    ArrayList<Game> listOfGames;

    public ScoreListAdapter(Context context, ArrayList<Game> listOfGames)
    {
        this.context = context;
        this.listOfGames = listOfGames;
    }

    @Override
    public int getCount()
    {
        return listOfGames.size();
    }

    @Override
    public Object getItem(int position)
    {
        return listOfGames.get(position);
    }

    @Override
    public long getItemId(int position)
    {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent)
    {
        //Inflate the custom ListView cell
        if (convertView == null)
        {
            convertView = LayoutInflater.from(context).inflate(R.layout.scorelistviewcell, parent, false);
        }

        //Initialize GUI elements
        TextView tv_j_rank = convertView.findViewById(R.id.tv_v_cell_rank);
        TextView tv_j_name = convertView.findViewById(R.id.tv_v_cell_name);
        TextView tv_j_score = convertView.findViewById(R.id.tv_v_cell_score);

        //Retrieve the current game
        Game g = listOfGames.get(position);

        //Display the game's rank
        if ((position + 1) < 10)
        {
            tv_j_rank.setText("Rank 0" + (position + 1) + ": ");
        }

        else
        {
            tv_j_rank.setText("Rank " + (position + 1) + ": ");
        }

        //Display the player's full name
        tv_j_name.setText(g.getPlayer().getFullName());

        //Display the game's score
        tv_j_score.setText("Score: " + g.getScore());

        return convertView;
    }

    public void updateList(ArrayList<Game> updatedList)
    {
        listOfGames = updatedList;

        notifyDataSetChanged();
    }
}
