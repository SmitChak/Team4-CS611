package models;

/**
 * Represents an instructor and handles authentication
 * by validating the provided username and password.
 */

public class Instructor {

    private String userName = "admin";
    private String password = "admin";

    public boolean authenticateUser(String user_name, String pwd)
    {
        if(user_name.equals(userName) && pwd.equals(password))
            return true;

        return false;
    }
}
