package commonInfo;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Complete history of a patient: personal data, symptom reports and recordings.
 * It is not a table of the database: the server builds it by joining data from
 * several tables to answer GET_PATIENT_HISTORY
 */
public class PatientHistory implements Serializable {
    private static final long serialVersionUID = 1L;

    private Patient patient; // Patient the history belongs to
    private ArrayList<SymptomReport> reports; // Symptom reports of the patient
    private ArrayList<Recording> recordings; // Recordings of the patient

    /**
     * Creates an empty history, with no patient and empty lists
     */
    public PatientHistory() {
        this.reports = new ArrayList<>();
        this.recordings = new ArrayList<>();
    }

    /**
     * Creates the history of a patient with no reports and no recordings yet
     * @param patient patient the history belongs to
     */
    public PatientHistory(Patient patient) {
        this.patient = patient;
        this.reports = new ArrayList<>();
        this.recordings = new ArrayList<>();
    }

    /**
     * Creates the history of a patient with the given reports and recordings
     * @param patient patient the history belongs to
     * @param reports symptom reports of the patient
     * @param recordings recordings of the patient
     */
    public PatientHistory(Patient patient, ArrayList<SymptomReport> reports,
                          ArrayList<Recording> recordings) {
        this.patient = patient;
        this.reports = reports;
        this.recordings = recordings;
    }

    /**
     * Returns the patient the history belongs to
     * @return patient
     */
    public Patient getPatient() {
        return patient;
    }

    /**
     * Sets the patient the history belongs to
     * @param patient patient
     */
    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    /**
     * Returns the symptom reports of the patient
     * @return list of reports
     */
    public ArrayList<SymptomReport> getReports() {
        return reports;
    }

    /**
     * Replaces the symptom reports of the patient
     * @param reports list of reports
     */
    public void setReports(ArrayList<SymptomReport> reports) {
        this.reports = reports;
    }

    /**
     * Returns the recordings of the patient
     * @return list of recordings
     */
    public ArrayList<Recording> getRecordings() {
        return recordings;
    }

    /**
     * Replaces the recordings of the patient
     * @param recordings list of recordings
     */
    public void setRecordings(ArrayList<Recording> recordings) {
        this.recordings = recordings;
    }

    /**
     * Adds one symptom report to the history
     * @param report report to add
     */
    public void addReport(SymptomReport report) {
        reports.add(report);
    }

    /**
     * Adds one recording to the history
     * @param recording recording to add
     */
    public void addRecording(Recording recording) {
        recordings.add(recording);
    }

    /**
     * Text with the patient and how many reports and recordings the history has
     * @return description of the history
     */
    @Override
    public String toString() {
        return "PatientHistory of " + patient
                + " (" + reports.size() + " reports, "
                + recordings.size() + " recordings)";
    }
}
