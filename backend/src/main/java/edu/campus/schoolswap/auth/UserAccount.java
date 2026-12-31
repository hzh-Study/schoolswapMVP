package edu.campus.schoolswap.auth;

public record UserAccount(long id, String userId, String username, String passwordHash,
                          String displayName, String phone, int role, int accountStatus) {
    public boolean isAdmin() { return role == 1; }
    public boolean isActive() { return accountStatus == 0; }
}
