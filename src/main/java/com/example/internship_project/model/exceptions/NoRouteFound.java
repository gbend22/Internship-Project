package com.example.internship_project.model.exceptions;

public class NoRouteFound extends RuntimeException{
    public NoRouteFound(String source, String destination){
        super("No route found from " + source + " to " + destination);
    }
}
