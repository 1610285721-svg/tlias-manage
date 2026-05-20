package org.example.utils;

public class UserContext {
    private static final ThreadLocal<Integer> currentUserId = new ThreadLocal<>();
    private static final ThreadLocal<String> currentUserName = new ThreadLocal<>();

    public static void set(Integer userId, String userName) {
        currentUserId.set(userId);
        currentUserName.set(userName);
    }

    public static Integer getUserId() {
        return currentUserId.get();
    }

    public static String getUserName() {
        return currentUserName.get();
    }

    public static void remove() {
        currentUserId.remove();
        currentUserName.remove();
    }
}
