package com.ice1.tools;

public class TeamManager {
    private static TeamManager team = null;

    //constructor with objects

    public static TeamManager getInstance(){
        if(team == null){
            team = new TeamManager();
        }
        return team;
    }
}
