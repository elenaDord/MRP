package org.example.models.entity;

import java.sql.Timestamp;

public class AuthToken {
    private String token;
    private String userid;
    private Timestamp timestamp;

    public AuthToken(String userid, String token, Timestamp timestamp) {
        this.userid = userid;
        this.token = token;
        this.timestamp = timestamp;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getToken() {
        return token;
    }

    public String getUserid() {
        return userid;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    /* public static void main(String[] args) {
        HttpServer server = HttpServer.create(new InetSocketAddress(8000), 0);
    }*/

    public void setUserid(String userid) {
        this.userid = userid;
    }

    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }

    public  AuthToken() {
    }
}


