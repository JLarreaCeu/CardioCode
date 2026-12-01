package server.db.jdbc;

import commonInfo.Patient;
import server.db.interfaces.PatientManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of PatientManager with JDBC on the SQLite database.
 * Saves and reads the personal data of the patients in the patients table.
 * The date of birth is stored as text in ISO format ("2001-05-23")
 */
public class JDBCPatientManager implements PatientManager {

    // Start of every SELECT of patients; each method adds its WHERE
    private static final String SELECT_PATIENTS =
            "SELECT id, user_id, name, surname, birth_date, sex, phone, doctor_id FROM patients ";

    @Override
    public void addPatient(Patient patient) {
        validate(patient);
        if (patient.getUserId() == null) {
            throw new IllegalArgumentException("The patient needs a user account");
        }
        String sql = "INSERT INTO patients (user_id, name, surname, birth_date, sex, phone, doctor_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = JDBCManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, patient.getUserId());
            setPersonalData(ps, patient, 2);   // fills parameters 2 to 7
            ps.executeUpdate();
            patient.setId(lastInsertedId(c));
        } catch (SQLException e) {
            throw new IllegalStateException("Could not save patient " + patient.getName(), e);
        }
    }

    @Override
    public Patient getPatientById(Integer id) {
        if (id == null) {
            return null;
        }
        return firstOrNull(queryPatients(SELECT_PATIENTS + "WHERE id = ?", id));
    }

    @Override
    public Patient getPatientByUserId(Integer userId) {
        if (userId == null) {
            return null;
        }
        return firstOrNull(queryPatients(SELECT_PATIENTS + "WHERE user_id = ?", userId));
    }


    @Override
    public List<Patient> getPatientsByDoctor(Integer doctorId) {
        if (doctorId == null) {
            return new ArrayList<>();
        }
        return queryPatients(SELECT_PATIENTS + "WHERE doctor_id = ?", doctorId);
    }

    @Override
    public void updatePatient(Patient patient) {
        validate(patient);
        if (patient.getId() == null) {
            throw new IllegalArgumentException("The patient is not saved yet");
        }
        String sql = "UPDATE patients SET name = ?, surname = ?, birth_date = ?, sex = ?, "
                + "phone = ?, doctor_id = ? WHERE id = ?";
        try (Connection c = JDBCManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            setPersonalData(ps, patient, 1);   // fills parameters 1 to 6
            ps.setInt(7, patient.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not update patient " + patient.getId(), e);
        }
    }

    /**
     * Checks the required data before saving: the patient, the name and the surname
     * @param patient patient to check
     * @throws IllegalArgumentException if any required data is missing
     */
    private void validate(Patient patient) {
        if (patient == null) {
            throw new IllegalArgumentException("Patient is required");
        }
        if (patient.getName() == null || patient.getName().isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (patient.getSurname() == null || patient.getSurname().isBlank()) {
            throw new IllegalArgumentException("Surname is required");
        }
    }

    /**
     * Fills name, surname, birth_date, sex, phone and doctor_id (6 parameters in a row)
     * starting at position first. Used by addPatient and updatePatient
     * @param ps statement to fill
     * @param patient patient with the data
     * @param first position of the first parameter (name)
     * @throws SQLException if a parameter cannot be set
     */
    private void setPersonalData(PreparedStatement ps, Patient patient, int first) throws SQLException {
        ps.setString(first, patient.getName());
        ps.setString(first + 1, patient.getSurname());
        if (patient.getBirthDate() == null) {
            ps.setNull(first + 2, Types.VARCHAR);
        } else {
            ps.setString(first + 2, patient.getBirthDate().toString());   // stores "2001-05-23"
        }
        ps.setString(first + 3, patient.getSex());
        ps.setString(first + 4, patient.getPhone());
        if (patient.getDoctorId() == null) {
            ps.setNull(first + 5, Types.INTEGER);
        } else {
            ps.setInt(first + 5, patient.getDoctorId());
        }
    }

    /**
     * Runs a SELECT of patients with 0 or 1 parameter and turns each row into a Patient.
     * If the query fails, the error is printed and an empty list is returned
     * @param sql query to run
     * @param param value of the parameter, or null if the query has none
     * @return list of patients found
     */
    private List<Patient> queryPatients(String sql, Object param) {
        List<Patient> patients = new ArrayList<>();
        try (Connection c = JDBCManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (param != null) {
                ps.setObject(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    patients.add(readPatient(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return patients;
    }

    /**
     * Turns the current row of the result into a Patient
     * @param rs result positioned on a row
     * @return patient with the data of the row
     * @throws SQLException if a column cannot be read
     */
    private Patient readPatient(ResultSet rs) throws SQLException {
        Patient patient = new Patient();
        patient.setId(rs.getInt("id"));
        patient.setUserId(rs.getInt("user_id"));
        patient.setName(rs.getString("name"));
        patient.setSurname(rs.getString("surname"));

        String birthDate = rs.getString("birth_date");
        if (birthDate != null) {
            patient.setBirthDate(LocalDate.parse(birthDate));   // turns "2001-05-23" into a LocalDate
        }

        patient.setSex(rs.getString("sex"));
        patient.setPhone(rs.getString("phone"));

        int doctorId = rs.getInt("doctor_id");
        if (!rs.wasNull()) {   // getInt returns 0 if the column is NULL; wasNull tells them apart
            patient.setDoctorId(doctorId);
        }
        return patient;
    }

    /**
     * Returns the first element of the list
     * @param patients list returned by a query
     * @return the first Patient, or {null} if the list is empty
     */
    private Patient firstOrNull(List<Patient> patients) {
        if (patients.isEmpty()) {
            return null;
        }
        return patients.get(0);
    }

    /**
     * Returns the id that SQLite assigned to the last row inserted with this connection
     * @param c connection used for the INSERT
     * @return id of the new row, or -1 if it cannot be read
     * @throws SQLException if the query fails
     */
    private int lastInsertedId(Connection c) throws SQLException {
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT last_insert_rowid()")) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return -1;
        }
    }
}