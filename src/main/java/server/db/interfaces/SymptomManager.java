package server.db.interfaces;

import commonInfo.SymptomReport;

import java.util.List;

/**
 * Operations on the symptom reports (table symptom_reports)
 */
public interface SymptomManager {

    /**
     * Saves the report sent by the patient (SEND_SYMPTOMS) and assigns its id
     * (it is set in the given object). If the date is null, the time
     * when it arrives at the server is used
     * @param report report with the patient, the symptoms and the session it belongs to
     * @throws IllegalArgumentException if the report or the patient is missing or the episode minutes are negative
     * @throws IllegalStateException if the database cannot save it
     */
    void addReport(SymptomReport report);

    /**
     * Returns all the reports of a patient, from the newest to the oldest
     * @param patientId id of the patient
     * @return list of reports (empty if there are none or the id is null)
     */
    List<SymptomReport> getReportsByPatient(Integer patientId);

    /**
     * Saves the comment of the doctor in a report, together with the current time
     * @param reportId id of the report
     * @param comment text written by the doctor
     * @throws IllegalArgumentException if an argument is missing or the report does not exist
     * @throws IllegalStateException if the database cannot update it
     */
    void addDoctorComment(Integer reportId, String comment);
}
