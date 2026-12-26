package com.airline.connect;

import java.sql.Connection;

public class TestConnection {

    public static void main(String[] args) {

        try (Connection con = Connect.getConnect()) {

            if (con != null) {
                System.out.println("Database connected successfully!");
            } else {
                System.out.println("Database connection failed!");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}