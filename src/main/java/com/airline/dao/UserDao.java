package com.airline.dao;

import com.airline.dto.User;

public interface UserDao {
    public boolean insertUser(User u);

    public boolean updateUser(User u);

    public User getUser(long phone, String password);
}
