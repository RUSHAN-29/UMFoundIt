// Author: Dhanesh Varmman Peragas (26005500)
public class User {
    private String matricNo;
    private String name;
    private String password;
    private String role; // "STUDENT" or "ADMIN"

    public User(String matricNo, String name, String password, String role) {
        this.matricNo = matricNo;
        this.name = name;
        this.password = password;
        this.role = role;
    }

    public String toFileFormat() {
        return matricNo + "|" + name + "|" + password + "|" + role;
    }

    public String getMatricNo() {
        return matricNo;
    }

    public String getName() {
        return name;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }
}