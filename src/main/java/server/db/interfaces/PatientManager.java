package server.db.interfaces;

import commonInfo.Patient;

import java.util.List;

/**
 * Operations on the personal data of the patients (table patients).
 * The login account of each patient is managed by UserManager
 */
public interface PatientManager {

    /**
     * Saves a new patient and assigns its id (it is set in the given object).
     * The patient needs the userId of their account
     * @param patient patient to save, with name, surname and userId
     * @throws IllegalArgumentException if the patient, the name, the surname or the userId is missing
     * @throws IllegalStateException if the database cannot save it
     */
    void addPatient(Patient patient);

    /**
     * Looks for a patient by its id
     * @param id id of the patient
     * @return the patient, or null if it does not exist or the id is null
     */
    Patient getPatientById(Integer id);

    /**
     * Looks for the patient that owns a login account.
     * Used to know which patient has just logged in.
     * @param userId id of the User account
     * @return the patient, or null if no patient has that account
     */
    Patient getPatientByUserId(Integer userId);

    /**
     * Returns the patients assigned to a doctor (GET_PATIENTS)
     * @param doctorId id of the doctor
     * @return list of patients (empty if there are none or the id is null)
     */
    List<Patient> getPatientsByDoctor(Integer doctorId);

    /**
     * Changes the personal data of a patient (UPDATE_PATIENT):
     * name, surname, date of birth, sex, phone and doctor.
     * It does not change the account of the patient (userId)
     * @param patient patient with its id and the new data
     * @throws IllegalArgumentException if the patient is not saved yet or the name or surname is missing
     * @throws IllegalStateException if the database cannot update it
     */
    void updatePatient(Patient patient);
}
