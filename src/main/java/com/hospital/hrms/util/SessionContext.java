package com.hospital.hrms.util;

import com.hospital.hrms.model.User;

public final class SessionContext {
    private static final SessionContext INSTANCE = new SessionContext();

    private User currentUser;

    private SessionContext() {
    }

    public static SessionContext getInstance() {
        return INSTANCE;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }

    public void clear() {
        this.currentUser = null;
    }
}
