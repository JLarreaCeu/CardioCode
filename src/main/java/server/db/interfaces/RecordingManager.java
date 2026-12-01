package server.db.interfaces;

import commonInfo.Recording;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Operations on the recording sessions (table recordings).
 * The samples of the signal are not stored here: they are in the file of filePath
 */
public interface RecordingManager {

    /**
     * Saves a recording when it starts (START_RECORDING) and assigns its id,
     * which is also the id of the session (it is set in the given object).
     * If the start time is null, the current time is used
     * @param recording recording with patient, sampling rate, channel and units
     * @throws IllegalArgumentException if the patient, channel or units are missing or the sampling rate is not positive
     * @throws IllegalStateException if the database cannot save it
     */
    void addRecording(Recording recording);

    /**
     * Saves the path of the file with the samples.
     * It is called after addRecording, because the file name
     * includes the id of the session
     * @param recordingId id of the recording
     * @param filePath path of the file
     * @throws IllegalArgumentException if an argument is missing or the recording does not exist
     * @throws IllegalStateException if the database cannot update it
     */
    void setFilePath(Integer recordingId, String filePath);

    /**
     * Saves the time when the recording ends (STOP_RECORDING).
     * If the end time is null, the current time is used
     * @param recordingId id of the recording
     * @param endTime end date and time
     * @throws IllegalArgumentException if the id is missing or the recording does not exist
     * @throws IllegalStateException if the database cannot update it
     */
    void setEndTime(Integer recordingId, LocalDateTime endTime);

    /**
     * Looks for a recording by its id
     * @param id id of the recording (id of the session)
     * @return the recording, or null if it does not exist or the id is null
     */
    Recording getRecordingById(Integer id);

    /**
     * Returns all the recordings of a patient, from the newest to the oldest
     * @param patientId id of the patient
     * @return list of recordings (empty if there are none or the id is null)
     */
    List<Recording> getRecordingsByPatient(Integer patientId);
}
