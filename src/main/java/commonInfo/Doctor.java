package commonInfo;

import java.io.Serializable;
import java.util.Objects;

/**
 * Personal data of a doctor (table doctors).
 * It is linked to the login account (User) through userId.
 * Patients point to their doctor through Patient.getDoctorId()
 */
public class Doctor implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer id; // id in the database; null until the database assigns one
    private Integer userId; // id of the User account (email, password and role)
    private String name; // Name of the person
    private String surname; // surname of the person

    /**
     * Creates an empty doctor. Used when the object is filled from the database
     */
    public Doctor() {
    }

    /**
     * Creates a new doctor that is not saved in the database yet (its id is null)
     * @param userId id of the login account of the doctor
     * @param name name of the doctor
     * @param surname surname of the doctor
     */
    public Doctor(Integer userId, String name, String surname) {
        this.userId = userId;
        this.name = name;
        this.surname = surname;
    }

    /**
     * Returns the id of the doctor in the database.
     * @return id of the doctor, or null if it has not been saved yet
     */
    public Integer getId() {
        return id;
    }

    /**
     * Sets the id of the doctor. It is assigned by the database when the doctor is saved
     * @param id id of the doctor
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * Returns the id of the login account of the doctor
     * @return id of the User
     */
    public Integer getUserId() {
        return userId;
    }

    /**
     * Sets the id of the login account of the doctor
     * @param userId id of the User
     */
    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    /**
     * Returns the name of the doctor
     * @return name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the doctor
     * @param name name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the surname of the doctor
     * @return surname
     */
    public String getSurname() {
        return surname;
    }

    /**
     * Sets the surname of the doctor
     * @param surname surname
     */
    public void setSurname(String surname) {
        this.surname = surname;
    }


    /**
     * Two doctors are equal if they have the same id and the same user account
     * @param obj object to compare with
     * @return true if both doctors have the same id and userId
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Doctor other = (Doctor) obj;
        return Objects.equals(id, other.id) && Objects.equals(userId, other.userId);
    }

    /**
     * Hash code based on the id and the userId, consistent with #equals(Object)
     * @return hash code of the doctor
     */
    @Override
    public int hashCode() {
        return Objects.hash(id, userId);
    }

    /**
     * Text shown in the GUI, for example in the list where the patient chooses a doctor
     * @return "Dr. " followed by the name and surname
     */
    @Override
    public String toString() {
        return "Dr. " + name + " " + surname;
    }
}
