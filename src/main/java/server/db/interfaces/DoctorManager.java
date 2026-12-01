package server.db.interfaces;

import commonInfo.Doctor;

import java.util.List;

/**
 * Operations on the personal data of the doctors (table doctors).
 * The login account of each doctor is managed by UserManager
 */
public interface DoctorManager {

    /**
     * Saves a new doctor and assigns its id (it is set in the given object).
     * The doctor needs the userId of their account
     * @param doctor doctor to save, with name, surname and userId
     * @throws IllegalArgumentException if the doctor, the name, the surname or the userId is missing
     * @throws IllegalStateException if the database cannot save it
     */
    void addDoctor(Doctor doctor);

    /**
     * Looks for a doctor by its id
     * @param id id of the doctor
     * @return the doctor, or null if it does not exist or the id is null
     */
    Doctor getDoctorById(Integer id);

    /**
     * Looks for the doctor that owns a login account.
     * Used to know which doctor has just logged in
     * @param userId id of the User account
     * @return the doctor, or null if no doctor has that account
     */
    Doctor getDoctorByUserId(Integer userId);

    /**
     * Returns all the doctors, ordered by surname and name.
     * Used so the patient can choose a doctor when registering
     * @return list of doctors (empty if there are none)
     */
    List<Doctor> getDoctors();

}
