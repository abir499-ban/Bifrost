package com.bifrost.dto;

import java.util.List;

public class Request {
    public final Command command;
    public final List<String> args;
    
    public Request(Command command, List<String> args){
        this.command = command;
        this.args = args;
    }

    public static boolean isValidRequest(Request req){
        if(req == null || req.command == null || req.args == null){
            return false;
        }
        return true;
    }
}
