package com.example.dingcan.manager;

import com.example.dingcan.db.UserDao;
import com.example.dingcan.model.UserProfile;

/**
 * 用户状态管理器（单例）
 * 维护当前登录用户信息
 */
public class UserManager {

    private static UserManager instance;
    private UserProfile currentUser;
    private UserDao userDao;

    private UserManager() {
        userDao = new UserDao();
        currentUser = userDao.getCurrentUser();
    }

    public static UserManager getInstance() {
        if (instance == null) {
            instance = new UserManager();
        }
        return instance;
    }

    public UserProfile getCurrentUser() {
        if (currentUser == null) {
            currentUser = userDao.getCurrentUser();
        }
        return currentUser;
    }

    public void updateProfile(UserProfile user) {
        this.currentUser = user;
        userDao.update(user);
    }
}
