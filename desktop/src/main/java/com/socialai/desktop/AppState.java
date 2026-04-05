package com.socialai.desktop;

public class AppState {

    private static final AppState INSTANCE = new AppState();

    private String token;
    private String username;

    private AppState() {}

    public static AppState getInstance() { return INSTANCE; }

    public String getToken()            { return token; }
    public void   setToken(String t)    { this.token = t; }
    public String getUsername()         { return username; }
    public void   setUsername(String u) { this.username = u; }

    public boolean isLoggedIn() { return token != null && !token.isBlank(); }

    public void logout() { token = null; username = null; }
}
