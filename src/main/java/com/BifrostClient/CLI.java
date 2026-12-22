package com.bifrostclient;

import java.io.IOException;
import java.util.Scanner;

public class CLI {
    private final Scanner sc;
    private boolean isRunning;
    private final RequestClient client;
    private final String cliPrefix = CLIConfig.getServerName();
    public CLI(RequestClient client){
        this.sc = new Scanner(System.in);
        this.client = client;
    }

    public void start() throws IOException {
        isRunning = true;

        while(isRunning){
            System.out.print(cliPrefix+"> ");
            System.out.flush();
            if(!sc.hasNextLine()){
                isRunning = false;
                break;
            }
            String text = sc.nextLine();
            if(text.strip().equalsIgnoreCase("EXIT")){
                isRunning = false;
                System.out.println("Closing Bifrost CLI...");
                break;
            }
            String resp = this.client.sendRequest(text);
            System.out.println(resp);
        }
    }

    public boolean getIsRunning(){return this.isRunning;}
    public void setIsRunning(boolean val){ this.isRunning = val; }


}
