package dao;

import database.DatabaseConnection;
import models.Course;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for Course entities.
 * Handles all database operations for courses.
 */
public class CourseDAO {

    /**
     * Add a new course to the database.
     * @param course Course object to add
     * @return true if successful, false otherwise
     */
    public boolean addCourse(Course course) {
        String query = "INSERT INTO courses (course_id, course_name, credits) VALUES (?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, course.getCourseId());
            pstmt.setString(2, course.getCourseName());
            pstmt.setInt(3, course.getCredits());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error adding course: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Update an existing course record.
     * @param course Course object with updated information
     * @return true if successful, false otherwise
     */
    public boolean updateCourse(Course course) {
        String query = "UPDATE courses SET course_name = ?, credits = ? WHERE course_id = ?";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, course.getCourseName());
            pstmt.setInt(2, course.getCredits());
            pstmt.setString(3, course.getCourseId());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating course: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Delete a course record by course_id.
     * @param courseId Course ID to delete
     * @return true if successful, false otherwise
     */
    public boolean deleteCourse(String courseId) {
        String query = "DELETE FROM courses WHERE course_id = ?";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, courseId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting course: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Get a course by course_id.
     * @param courseId Course ID to search
     * @return Course object if found, null otherwise
     */
    public Course getCourseByCourseId(String courseId) {
        String query = "SELECT * FROM courses WHERE course_id = ?";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, courseId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToCourse(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("Error retrieving course: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Get all courses from the database.
     * @return List of all courses
     */
    public List<Course> getAllCourses() {
        List<Course> courses = new ArrayList<>();
        String query = "SELECT * FROM courses ORDER BY course_id";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                courses.add(mapResultSetToCourse(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error retrieving all courses: " + e.getMessage());
            e.printStackTrace();
        }
        return courses;
    }

    /**
     * Search courses by course name (partial match).
     * @param courseName Course name or partial name to search
     * @return List of matching courses
     */
    public List<Course> searchCoursesByName(String courseName) {
        List<Course> courses = new ArrayList<>();
        String query = "SELECT * FROM courses WHERE course_name LIKE ? ORDER BY course_name";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, "%" + courseName + "%");
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                courses.add(mapResultSetToCourse(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error searching courses: " + e.getMessage());
            e.printStackTrace();
        }
        return courses;
    }

    /**
     * Check if a course ID already exists.
     * @param courseId Course ID to check
     * @return true if exists, false otherwise
     */
    public boolean courseIdExists(String courseId) {
        String query = "SELECT COUNT(*) FROM courses WHERE course_id = ?";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, courseId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("Error checking course ID: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Map ResultSet row to Course object.
     * @param rs ResultSet containing course data
     * @return Course object
     * @throws SQLException if extraction fails
     */
    private Course mapResultSetToCourse(ResultSet rs) throws SQLException {
        String courseId = rs.getString("course_id");
        String courseName = rs.getString("course_name");
        int credits = rs.getInt("credits");
        
        return new Course(courseId, courseName, credits);
    }
}
