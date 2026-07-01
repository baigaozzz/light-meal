package com.itheima.utils;

public class CurrentHolder {

    private static final ThreadLocal<Integer> CURRENT_LOCAL = new ThreadLocal<>();
    private static final ThreadLocal<Integer> CURRENT_ROLE = new ThreadLocal<>();

    public static void setCurrentId(Integer employeeId) {
        CURRENT_LOCAL.set(employeeId);
    }

    public static Integer getCurrentId() {
        return CURRENT_LOCAL.get();
    }

    public static void setCurrentRole(Integer role) {
        CURRENT_ROLE.set(role);
    }

    public static Integer getCurrentRole() {
        return CURRENT_ROLE.get();
    }

    public static void remove() {
        CURRENT_LOCAL.remove();
        CURRENT_ROLE.remove();
    }
}
