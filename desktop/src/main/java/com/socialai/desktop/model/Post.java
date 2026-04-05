package com.socialai.desktop.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Post {
    private String id;
    private String type;   // "image" | "video"
    private String url;
    private String message;
    private String user;

    public String getId()      { return id; }
    public String getType()    { return type; }
    public String getUrl()     { return url; }
    public String getMessage() { return message; }
    public String getUser()    { return user; }

    public void setId(String id)           { this.id = id; }
    public void setType(String type)       { this.type = type; }
    public void setUrl(String url)         { this.url = url; }
    public void setMessage(String message) { this.message = message; }
    public void setUser(String user)       { this.user = user; }
}
