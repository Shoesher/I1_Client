package com.ice1.client.utilities;

public class UIManager {
    private static UIManager ui = null;


    public static UIManager getInstance(){
        if(ui == null){
            ui = new UIManager();
        }
        return ui;
    }
}
