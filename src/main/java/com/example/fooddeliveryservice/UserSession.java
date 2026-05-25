package com.example.fooddeliveryservice;

public class UserSession {
    

    private static UserSession instance;
    private User currentUser;
    private boolean isLoggedIn = false;

    public String getCurrentUserCity() {
        return currentUser != null ? currentUser.getCity() : null;
    }

    private UserSession() {}

    public static UserSession getInstance() {
        if (instance == null) {
            synchronized (UserSession.class) {
                if (instance == null) {
                    instance = new UserSession();
                }
            }
        }
        return instance;
    }

//    public void setUser(User user) {
//        this.currentUser = user;
//        System.out.println("UserSession: User set - " + user.getUname());
//        System.out.println("UserSession: Profile path - " + user.getProfilePicturePath());
//    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        this.isLoggedIn = (user != null);
        System.out.println("✅ UserSession: User set - " + (user != null ? user.getUname() : "null"));
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return isLoggedIn && currentUser != null;
    }

    public void clearSession() {
        currentUser = null;
        isLoggedIn = false;
        System.out.println("👋 UserSession cleared");
    }

    public int getUserId() {
        return currentUser != null ? currentUser.getUid() : -1;
    }

    public String getUserName() {
        return currentUser != null ? currentUser.getUname() : "Guest";
    }



    public String getUserEmail() {
        return currentUser != null ? currentUser.getUemail() : "";
    }

    public String getUserPhone() {
        return currentUser != null ? currentUser.getUphone() : "";
    }
}
