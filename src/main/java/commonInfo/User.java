package commonInfo;

import java.io.Serializable;
import java.util.Objects;

/**
 * Login account of the system: email, password and type of account (role).
 * The password only travels from the client to the server when the user logs in
 * or registers. The server stores only its hash (see server.PasswordHasher)
 * and never sends it back: before a User is sent to the client, the
 * password is set to null.
 * The personal data of the person is not stored here but in Patient or.
 * Doctor, which point to this account through their userId
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer id; // Id in the database; null until the database assigns one
    private String email; // Email used to log in (stored in lower case)
    private String password; // Plain password typed by the user, only from client to server
    private Role role; // Type of account

    /**
     * Creates an empty user. Used when the object is filled from the database
     */
    public User() {
    }

    /**
     * Creates a new user that is not saved in the database yet (its id is null)
     * @param email email used to log in
     * @param password plain password typed by the user
     * @param role type of account (Role#PATIENT or Role#DOCTOR)
     */
    public User(String email, String password, Role role) {
        this.email = email;
        this.password = password;
        this.role = role;
    }

    /**
     * Returns the id of the user in the database
     * @return id of the user, or null if it has not been saved yet
     */
    public Integer getId() {
        return id;
    }

    /**
     * Sets the id of the user. It is assigned by the database when the user is saved
     * @param id id of the user
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * Returns the email used to log in
     * @return email of the user
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the email used to log in
     * @param email email of the user
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Returns the plain password typed by the user.
     * It is null in every User sent by the server
     * @return plain password, or null
     */
    public String getPassword() {
        return password;
    }

    /**
     * Sets the plain password typed by the user
     * @param password plain password, or null to remove it before sending the user
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Returns the type of account
     * @return role of the user
     */
    public Role getRole() {
        return role;
    }

    /**
     * Sets the type of account
     * @param role role of the user
     */
    public void setRole(Role role) {
        this.role = role;
    }

    /**
     * Two users are equal if they have the same id and the same email
     * @param obj object to compare with
     * @return true if both users have the same id and email
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        User other = (User) obj;
        return Objects.equals(id, other.id) && Objects.equals(email, other.email);
    }

    /**
     * Hash code based on the id and the email, consistent with #equals(Object)
     * @return hash code of the user
     */
    @Override
    public int hashCode() {
        return Objects.hash(id, email);
    }

    /**
     * Text with the email and the role. The password is never included, not even the hash
     * @return description of the user
     */
    @Override
    public String toString() {
        // The password is never printed, not even the hash
        return "User " + email + " (" + role + ")";
    }
}
