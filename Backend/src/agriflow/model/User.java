
package agriflow.model;

import agriflow.auth.PasswordUtil;

public abstract class User {

    private long id;
    private String nama;
    private String email;
    private String passwordHash;
    private byte[] passwordSalt;
    private Role role;

    public User(
        long id,
        String nama,
        String email,
        String passwordHash,
        Role role
    ) {
        this(id, nama, email, passwordHash, null, role);
    }

    public User(
        long id,
        String nama,
        String email,
        String passwordHash,
        byte[] passwordSalt,
        Role role
    ) {
        this.id = id;
        this.nama = nama;
        this.email = email;
        this.passwordHash = passwordHash;
        this.passwordSalt = passwordSalt == null
            ? null : passwordSalt.clone();
        this.role = role;
    }

    public boolean login(String email, String password) {
        return this.email != null
            && this.email.equalsIgnoreCase(email)
            && passwordSalt != null
            && PasswordUtil.verifyPassword(
                password,
                passwordSalt,
                passwordHash
            );
    }

    public void logout() {
        System.out.println(nama + " berhasil logout.");
    }

    public void updateProfil(String nama, String email) {
        this.nama = nama;
        this.email = email;
    }

    public Role getPeran() {
        return role;
    }

    public long getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public byte[] getPasswordSalt() {
        return passwordSalt == null
            ? null : passwordSalt.clone();
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setPasswordSalt(byte[] passwordSalt) {
        this.passwordSalt = passwordSalt == null
            ? null : passwordSalt.clone();
    }
}
