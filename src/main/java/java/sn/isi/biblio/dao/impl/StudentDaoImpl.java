package java.sn.isi.biblio.dao.impl;

import java.sn.isi.biblio.config.DatabaseConnection;
import java.sn.isi.biblio.dao.StudentDao;
import java.sn.isi.biblio.exceptions.DaoException;
import java.sn.isi.biblio.models.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentDaoImpl implements StudentDao {

    private static final String SELECT_BASE =
            "SELECT id, student_number, last_name, first_name, email, program, level FROM student";

    @Override
    public Student save(Student student) {
        String sql = """
                INSERT INTO student (student_number, last_name, first_name, email, program, level)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, student);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    student.setId(keys.getInt(1));
                }
            }
            return student;
        } catch (SQLException ex) {
            throw new DaoException("Impossible d'ajouter l'étudiant", ex);
        }
    }

    @Override
    public Optional<Student> findById(Integer id) {
        return query(" WHERE id = ?", id).stream().findFirst();
    }

    @Override
    public List<Student> findAll() {
        return query("");
    }

    @Override
    public Optional<Student> findByStudentNumber(String studentNumber) {
        return query(" WHERE student_number = ?", studentNumber).stream().findFirst();
    }

    @Override
    public Optional<Student> findByEmail(String email) {
        return query(" WHERE LOWER(email) = LOWER(?)", email).stream().findFirst();
    }

    @Override
    public List<Student> searchByStudentNumber(String keyword) {
        return query(" WHERE LOWER(student_number) LIKE LOWER(?)", like(keyword));
    }

    @Override
    public List<Student> searchByName(String keyword) {
        return query(" WHERE LOWER(last_name) LIKE LOWER(?) OR LOWER(first_name) LIKE LOWER(?)",
                like(keyword), like(keyword));
    }

    @Override
    public boolean update(Student student) {
        String sql = """
                UPDATE student
                SET student_number = ?, last_name = ?, first_name = ?, email = ?, program = ?, level = ?
                WHERE id = ?
                """;
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            bind(ps, student);
            ps.setInt(7, student.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DaoException("Impossible de modifier l'étudiant", ex);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM student WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DaoException("Impossible de supprimer l'étudiant", ex);
        }
    }

    @Override
    public int countLoans(int studentId) {
        String sql = "SELECT COUNT(*) FROM loan WHERE student_id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DaoException("Impossible de compter les emprunts de l'étudiant", ex);
        }
    }

    // ---------- Méthodes privées ----------

    private List<Student> query(String whereClause, Object... params) {
        String sql = SELECT_BASE + whereClause + " ORDER BY last_name, first_name";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Student> students = new ArrayList<>();
                while (rs.next()) {
                    students.add(mapRow(rs));
                }
                return students;
            }
        } catch (SQLException ex) {
            throw new DaoException("Impossible de rechercher les étudiants", ex);
        }
    }

    private void bind(PreparedStatement ps, Student s) throws SQLException {
        ps.setString(1, s.getStudentNumber());
        ps.setString(2, s.getLastName());
        ps.setString(3, s.getFirstName());
        ps.setString(4, s.getEmail());
        ps.setString(5, s.getProgram());
        ps.setString(6, s.getLevel());
    }

    private String like(String keyword) {
        return "%" + keyword.trim() + "%";
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("id"),
                rs.getString("student_number"),
                rs.getString("last_name"),
                rs.getString("first_name"),
                rs.getString("email"),
                rs.getString("program"),
                rs.getString("level"));
    }
}