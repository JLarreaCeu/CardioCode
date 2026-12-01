package commonInfo;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Data of one monitoring session with the BITalino (table recordings).
 * The samples of the signal are NOT stored here: they are saved in a text file
 * (server.RecordingFileWriter) and this object keeps the path in filePath.
 * The id of the recording is also used as the identifier of the session
 */
public class Recording implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer id; // Id in the database; null until the database assigns one
    private Integer patientId; // Patient who records
    private LocalDateTime startTime; // Start of the session
    private LocalDateTime endTime; // End of the session (null while it is in progress)
    private int samplingRate; // Sampling rate, in Hz
    private String channel; // BITalino channel(s), for example "EMG:A1,ECG:A2"
    private String units; // Units of the signal, for example "ADC,ADC"
    private String filePath; // Path of the file with the samples (set by the server)

    /**
     * Creates an empty recording. Used when the object is filled from the database
     */
    public Recording() {
    }

    /**
     * Creates a recording to start a session (START_RECORDING)
     * endTime and filePath are filled later: endTime when the
     * session stops and filePath when the server creates the file
     * @param patientId id of the patient who records
     * @param startTime start of the session
     * @param samplingRate sampling rate, in Hz
     * @param channel BITalino channel(s) recorded
     * @param units units of the signal
     */
    public Recording(Integer patientId, LocalDateTime startTime,
                     int samplingRate, String channel, String units) {
        this.patientId = patientId;
        this.startTime = startTime;
        this.samplingRate = samplingRate;
        this.channel = channel;
        this.units = units;
    }

    /**
     * Returns the id of the recording, which is also the id of the session
     * @return id of the recording, or null if it has not been saved yet
     */
    public Integer getId() {
        return id;
    }

    /**
     * Sets the id of the recording. It is assigned by the database when the recording is saved
     * @param id id of the recording
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * Returns the id of the patient who made the recording
     * @return id of the Patient
     */
    public Integer getPatientId() {
        return patientId;
    }

    /**
     * Sets the patient who made the recording
     * @param patientId id of the Patient
     */
    public void setPatientId(Integer patientId) {
        this.patientId = patientId;
    }

    /**
     * Returns the start of the session. The time of every sample is counted from here
     * @return start date and time
     */
    public LocalDateTime getStartTime() {
        return startTime;
    }

    /**
     * Sets the start of the session
     * @param startTime start date and time
     */
    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    /**
     * Returns the end of the session
     * @return end date and time, or null while the session is in progress or if it was interrupted
     */
    public LocalDateTime getEndTime() {
        return endTime;
    }

    /**
     * Sets the end of the session
     * @param endTime end date and time
     */
    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    /**
     * Returns the sampling rate of the recording
     * @return sampling rate, in Hz
     */
    public int getSamplingRate() {
        return samplingRate;
    }

    /**
     * Sets the sampling rate of the recording
     * @param samplingRate sampling rate, in Hz
     */
    public void setSamplingRate(int samplingRate) {
        this.samplingRate = samplingRate;
    }

    /**
     * Returns the BITalino channel(s) recorded
     * @return channel(s), for example "EMG:A1,ECG:A2"
     */
    public String getChannel() {
        return channel;
    }

    /**
     * Sets the BITalino channel(s) recorded
     * @param channel channel(s)
     */
    public void setChannel(String channel) {
        this.channel = channel;
    }

    /**
     * Returns the units of the signal
     * @return units, for example "ADC,ADC"
     */
    public String getUnits() {
        return units;
    }

    /**
     * Sets the units of the signal
     * @param units units
     */
    public void setUnits(String units) {
        this.units = units;
    }

    /**
     * Returns the path of the file that contains the samples
     * @return path of the file, or null if it has not been created yet
     */
    public String getFilePath() {
        return filePath;
    }

    /**
     * Sets the path of the file that contains the samples
     * @param filePath path of the file
     */
    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    /**
     * Two recordings are equal if they have the same id, patient and start time
     * @param obj object to compare with
     * @return true if both recordings have the same id, patientId and startTime
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Recording other = (Recording) obj;
        return Objects.equals(id, other.id)
                && Objects.equals(patientId, other.patientId)
                && Objects.equals(startTime, other.startTime);
    }

    /**
     * Hash code based on the id, patient and start time, consistent with #equals(Object)
     * @return hash code of the recording
     */
    @Override
    public int hashCode() {
        return Objects.hash(id, patientId, startTime);
    }

    /**
     * Text with the id, the patient and the start and end times
     * @return description of the recording
     */
    @Override
    public String toString() {
        return "Recording " + id + " (patient " + patientId + ", " + startTime + " - " + endTime + ")";
    }
}
