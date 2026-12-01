package commonInfo;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Personal data of a patient (table patients).
 * It is linked to the login account (User) through userId
 * and to the doctor in charge (Doctor) through doctorId
 */
public class Patient implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer id; // Id in the database; null until the database assigns one
    private Integer userId; // Id of the User account (email, password and role)
    private String name; // Name of the person
    private String surname; // Surname of the person
    private LocalDate birthDate; // Date of birth
    private String sex; // Sex of the patient
    private String phone; // Phone number
    private Integer doctorId; // Id of the doctor in charge of the patient

    /**
     * Creates an empty patient. Used when the object is filled from the database
     */
    public Patient() {
    }

    /**
     * Creates a new patient that is not saved in the database yet (its id is null)
     * @param userId id of the login account of the patient
     * @param name name of the patient
     * @param surname surname of the patient
     * @param birthDate date of birth
     * @param sex sex of the patient
     * @param phone phone number
     * @param doctorId id of the doctor in charge of the patient
     */
    public Patient(Integer userId, String name, String surname, LocalDate birthDate,
                   String sex, String phone, Integer doctorId) {
        this.userId = userId;
        this.name = name;
        this.surname = surname;
        this.birthDate = birthDate;
        this.sex = sex;
        this.phone = phone;
        this.doctorId = doctorId;
    }

    /**
     * Returns the id of the patient in the database
     * @return id of the patient, or null if it has not been saved yet
     */
    public Integer getId() {
        return id;
    }

    /**
     * Sets the id of the patient. It is assigned by the database when the patient is saved
     * @param id id of the patient
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * Returns the id of the login account of the patient
     * @return id of the User
     */
    public Integer getUserId() {
        return userId;
    }

    /**
     * Sets the id of the login account of the patient
     * @param userId id of the User
     */
    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    /**
     * Returns the name of the patient
     * @return name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the patient
     * @param name name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the surname of the patient
     * @return surname
     */
    public String getSurname() {
        return surname;
    }

    /**
     * Sets the surname of the patient
     * @param surname surname
     */
    public void setSurname(String surname) {
        this.surname = surname;
    }

    /**
     * Returns the date of birth of the patient
     * @return date of birth, or null if it is not known
     */
    public LocalDate getBirthDate() {
        return birthDate;
    }

    /**
     * Sets the date of birth of the patient
     * @param birthDate date of birth
     */
    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    /**
     * Returns the sex of the patient
     * @return sex
     */
    public String getSex() {
        return sex;
    }

    /**
     * Sets the sex of the patient
     * @param sex sex
     */
    public void setSex(String sex) {
        this.sex = sex;
    }

    /**
     * Returns the phone number of the patient
     * @return phone number
     */
    public String getPhone() {
        return phone;
    }

    /**
     * Sets the phone number of the patient
     * @param phone phone number
     */
    public void setPhone(String phone) {
        this.phone = phone;
    }

    /**
     * Returns the id of the doctor in charge of the patient
     * @return id of the Doctor, or null if no doctor is assigned
     */
    public Integer getDoctorId() {
        return doctorId;
    }

    /**
     * Sets the doctor in charge of the patient
     * @param doctorId id of the Doctor
     */
    public void setDoctorId(Integer doctorId) {
        this.doctorId = doctorId;
    }

    /**
     * Two patients are equal if they have the same id and the same user account
     * @param obj object to compare with
     * @return true if both patients have the same id and userId
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Patient other = (Patient) obj;
        return Objects.equals(id, other.id) && Objects.equals(userId, other.userId);
    }

    /**
     * Hash code based on the id and the userId, consistent with #equals(Object)
     * @return hash code of the patient
     */
    @Override
    public int hashCode() {
        return Objects.hash(id, userId);
    }

    /**
     * Text with the id, name and surname of the patient
     * @return description of the patient
     */
    @Override
    public String toString() {
        return "Patient " + id + ": " + name + " " + surname;
    }
}
