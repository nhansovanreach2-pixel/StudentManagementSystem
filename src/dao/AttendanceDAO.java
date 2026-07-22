package dao;

import database.DatabaseConnection;
import models.Attendance;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for Attendance entities.
 * Handles all database operations for attendance records.
 */
public class AttendanceDAO {

    /**
     * Add a new attendance record to the database.
     * @param attendance Attendance object to add
     * @return true if successful, false otherwise
     */
    public boolean addAttendance(Attendance attendance) {
        String query = "INSERT INTO attendance (student_id, course_id, attendance_date, status, remarks) " +
                       "VALUES (?, ?, ?, ?, ?) " +
                       "ON DUPLICATE KEY UPDATE status = VALUES(status), remarks = VALUES(remarks)";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, attendance.getStudentId());
            pstmt.setString(2, attendance.getCourseId());
            pstmt.setDate(3, Date.valueOf(attendance.getAttendanceDate()));
            pstmt.setString(4, attendance.getStatus());
            pstmt.setString(5, attendance.getRemarks());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error adding attendance: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Update an existing attendance record.
     * @param attendance Attendance object with updated information
     * @return true if successful, false otherwise
     */
    public boolean updateAttendance(Attendance attendance) {
        String query = "UPDATE attendance SET status = ?, remarks = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, attendance.getStatus());
            pstmt.setString(2, attendance.getRemarks());
            pstmt.setInt(3, attendance.getId());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating attendance: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Delete an attendance record.
     * @param attendanceId Attendance ID to delete
     * @return true if successful, false otherwise
     */
    public boolean deleteAttendance(int attendanceId) {
        String query = "DELETE FROM attendance WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, attendanceId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting attendance: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Get attendance records for a student in a course.
     * @param studentId Student ID
     * @param courseId Course ID
     * @return List of attendance records
     */
    public List<Attendance> getAttendanceByStudentAndCourse(String studentId, String courseId) {
        List<Attendance> attendanceList = new ArrayList<>();
        String query = "SELECT * FROM attendance WHERE student_id = ? AND course_id = ? ORDER BY attendance_date DESC";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, studentId);
            pstmt.setString(2, courseId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                attendanceList.add(mapResultSetToAttendance(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error retrieving attendance: " + e.getMessage());
            e.printStackTrace();
        }
        return attendanceList;
    }

    /**
     * Get attendance records for a specific date and course.
     * @param courseId Course ID
     * @param date Attendance date
     * @return List of attendance records
     */
    public List<Attendance> getAttendanceByDateAndCourse(String courseId, LocalDate date) {
        List<Attendance> attendanceList = new ArrayList<>();
        String query = "SELECT * FROM attendance WHERE course_id = ? AND attendance_date = ? ORDER BY student_id";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, courseId);
            pstmt.setDate(2, Date.valueOf(date));
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                attendanceList.add(mapResultSetToAttendance(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error retrieving attendance by date: " + e.getMessage());
            e.printStackTrace();
        }
        return attendanceList;
    }

    /**
     * Get all attendance records for a course.
     * @param courseId Course ID
     * @return List of all attendance records for the course
     */
    public List<Attendance> getAttendanceByCourse(String courseId) {
        List<Attendance> attendanceList = new ArrayList<>();
        String query = "SELECT * FROM attendance WHERE course_id = ? ORDER BY attendance_date DESC, student_id";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, courseId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                attendanceList.add(mapResultSetToAttendance(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error retrieving course attendance: " + e.getMessage());
            e.printStackTrace();
        }
        return attendanceList;
    }

    /**
     * Get attendance statistics for a student in a course.
     * @param studentId Student ID
     * @param courseId Course ID
     * @return Array [presentCount, absentCount, lateCount]
     */
    public int[] getAttendanceStats(String studentId, String courseId) {
        int[] stats = new int[3]; // [Present, Absent, Late]
        String query = "SELECT status, COUNT(*) as count FROM attendance " +
                       "WHERE student_id = ? AND course_id = ? GROUP BY status";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, studentId);
            pstmt.setString(2, courseId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                String status = rs.getString("status");
                int count = rs.getInt("count");
                
                if ("Present".equals(status)) stats[0] = count;
                else if ("Absent".equals(status)) stats[1] = count;
                else if ("Late".equals(status)) stats[2] = count;
            }
            
        } catch (SQLException e) {
            System.err.println("Error retrieving attendance stats: " + e.getMessage());
            e.printStackTrace();
        }
        return stats;
    }

    /**
     * Map ResultSet row to Attendance object.
     * @param rs ResultSet containing attendance data
     * @return Attendance object
     * @throws SQLException if extraction fails
     */
    private Attendance mapResultSetToAttendance(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String studentId = rs.getString("student_id");
        String courseId = rs.getString("course_id");
        Date attendanceDateDb = rs.getDate("attendance_date");
        LocalDate attendanceDate = attendanceDateDb != null ? attendanceDateDb.toLocalDate() : null;
        String status = rs.getString("status");
        String remarks = rs.getString("remarks");
        
        return new Attendance(id, studentId, courseId, attendanceDate, status, remarks);
    }
}
