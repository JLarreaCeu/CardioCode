package server.db.jdbc;

import commonInfo.Doctor;
import server.db.interfaces.DoctorManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of DoctorManager with JDBC on the SQLite database.
 * Saves and reads the personal data of the doctors in the doctors table
 */
public class JDBCDoctorManager implements DoctorManager {

    // Start of every SELECT of doctors; each method adds its WHERE or ORDER BY
    private static final String SELECT_DOCTORS =
            "SELECT id, user_id, name, surname FROM doctors ";

    @Override
    public void addDoctor(Doctor doctor) {
        validate(doctor);
        if (doctor.getUserId() == null) {
            throw new IllegalArgumentException("The doctor needs a user account");
        }
        String sql = "INSERT INTO doctors (user_id, name, surname) VALUES (?, ?, ?)";
        try (Connection c = JDBCManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, doctor.getUserId());
            ps.setString(2, doctor.getName());
            ps.setString(3, doctor.getSurname());
            ps.executeUpdate();
            doctor.setId(lastInsertedId(c));
        } catch (SQLException e) {
            throw new IllegalStateException("Could not save doctor " + doctor.getName(), e);
        }
    }

    @Override
    public Doctor getDoctorById(Integer id) {
        if (id == null) {
            return null;
        }
        return firstOrNull(queryDoctors(SELECT_DOCTORS + "WHERE id = ?", id));
    }

    @Override
    public Doctor getDoctorByUserId(Integer userId) {
        if (userId == null) {
            return null;
        }
        return firstOrNull(queryDoctors(SELECT_DOCTORS + "WHERE user_id = ?", userId));
    }

    @Override
    public List<Doctor> getDoctors() {
        return queryDoctors(SELECT_DOCTORS + "ORDER BY surname, name", null);
    }



    /**
     * Checks the required data before saving: the doctor, the name and the surname
     * @param doctor doctor to check
     * @throws IllegalArgumentException if any required data is missing
     */
    private void validate(Doctor doctor) {
        if (doctor == null) {
            throw new IllegalArgumentException("Doctor is required");
        }
        if (doctor.getName() == null || doctor.getName().isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (doctor.getSurname() == null || doctor.getSurname().isBlank()) {
            throw new IllegalArgumentException("Surname is required");
        }
    }

    /**
     * Runs a SELECT of doctors with 0 or 1 parameter and turns each row into a Doctor.
     * If the query fails, the error is printed and an empty list is returned
     * @param sql query to run
     * @param param value of the parameter, or null if the query has none
     * @return list of doctors found
     */
    private List<Doctor> queryDoctors(String sql, Object param) {
        List<Doctor> doctors = new ArrayList<>();
        try (Connection c = JDBCManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (param != null) {
                ps.setObject(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    doctors.add(readDoctor(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return doctors;
    }

    /**
     * Turns the current row of the result into a Doctor
     * @param rs result positioned on a row
     * @return doctor with the data of the row
     * @throws SQLException if a column cannot be read
     */
    private Doctor readDoctor(ResultSet rs) throws SQLException {
        Doctor doctor = new Doctor();
        doctor.setId(rs.getInt("id"));
        doctor.setUserId(rs.getInt("user_id"));
        doctor.setName(rs.getString("name"));
        doctor.setSurname(rs.getString("surname"));
        return doctor;
    }

    /**
     * Returns the first element of the list
     * @param doctors list returned by a query
     * @return the first Doctor, or {null} if the list is empty
     */
    private Doctor firstOrNull(List<Doctor> doctors) {
        if (doctors.isEmpty()) {
            return null;
        }
        return doctors.get(0);
    }

    /**
     * Returns the id that SQLite assigned to the last row inserted with this connection.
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