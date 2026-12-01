package commonInfo;

/**
 * Type of account of a User. It decides which part of the application
 * the user can use after logging in
 */
public enum Role {
    PATIENT, // records with the BITalino and sends symptom reports
    DOCTOR // sees their patients, their history and comments on the reports
}
