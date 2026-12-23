import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    public void insert(Student s) throws SQLException {
        change("INSERT INTO students (nim, name, major) VALUES (?, ?, ?)",
                "INSERT " + s.nim(), s.nim(), s.name(), s.major());
    }

    public List<Student> findAll() throws SQLException {
        String sql = "SELECT nim, name, major FROM students ORDER BY nim";
        List<Student> students = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                students.add(new Student(rs.getString("nim"),
                        rs.getString("name"), rs.getString("major")));
            }
        }
        return students;
    }

    public void update(Student s) throws SQLException {
        change("UPDATE students SET name = ?, major = ? WHERE nim = ?",
                "UPDATE " + s.nim(), s.name(), s.major(), s.nim());
    }

    public void delete(String nim) throws SQLException {
        change("DELETE FROM students WHERE nim = ?", "DELETE " + nim, nim);
    }

    private void change(String sql, String action, String... params) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql);
                 PreparedStatement log = con.prepareStatement(
                         "INSERT INTO activity_log (action) VALUES (?)")) {
                for (int i = 0; i < params.length; i++) {
                    ps.setString(i + 1, params[i]);
                }
                if (ps.executeUpdate() == 0) {
                    throw new SQLException("Student not found");
                }
                log.setString(1, action);
                log.executeUpdate();
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }
}
