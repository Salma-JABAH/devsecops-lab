package ma.enset.tasks.entity;
import jakarta.persistence.*;
@Entity
public class Profile {
    @Id private String username;
    private String fullName = "", email = "", phone = "", city = "";
    protected Profile() {}
    public Profile(String username) { this.username = username; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getCity() { return city; }
    public void update(String fullName, String email, String phone, String city) {
        this.fullName = fullName; this.email = email; this.phone = phone; this.city = city;
    }
}
