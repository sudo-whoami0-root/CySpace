package com.example.app.ui;

import android.widget.TextView;

public class NavController {

    private TextView title;

    public NavController(TextView title){
        this.title = title;
    }

    public void setPage(String page){

        switch(page){
            case "hangout":
                title.setText("Cy's Hangout");
                break;

            case "home":
                title.setText("CySpace");
                break;

            case "events":
                title.setText("Events.");
                break;
        }
    }
}
