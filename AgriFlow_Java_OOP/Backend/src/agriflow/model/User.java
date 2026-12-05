package agriflow.model;

public abstract class User {
    private long id;
    private String nama;
    private String email;
    private String password;
    private Role role;

    public User(long id, String nama, String email, String password, Role role) {
        this.id = id; this.nama = nama; this.email = email;
        this.password = password; this.role = role;
    }
    public boolean login(String email, String password) {
        return this.email.equals(email) && this.password.equals(password);
    }
    public void logout() { System.out.println(nama + " berhasil logout."); }
    public void updateProfil(String nama, String email) {
        this.nama = nama; this.email = email;
    }
    public Role getPeran() { return role; }
    public long getId() { return id; }
    public String getNama() { return nama; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
