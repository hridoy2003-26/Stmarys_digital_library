import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DatabaseManager {
    private static final Logger LOGGER = Logger.getLogger(DatabaseManager.class.getName());
    private static final String DB_URL = "jdbc:sqlite:library.db";

    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException ex) {
            LOGGER.log(Level.WARNING, "SQLite JDBC driver was not found. Add sqlite-jdbc.jar to the lib folder.", ex);
        }
    }

    public static Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(DB_URL);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }

    public static void initialiseDatabase() {
        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE IF NOT EXISTS books (" +
                    "book_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "title TEXT NOT NULL," +
                    "author TEXT NOT NULL," +
                    "category TEXT NOT NULL," +
                    "availability_status TEXT NOT NULL)");

            statement.execute("CREATE TABLE IF NOT EXISTS members (" +
                    "member_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "member_name TEXT NOT NULL," +
                    "email TEXT NOT NULL UNIQUE," +
                    "membership_type TEXT NOT NULL)");

            statement.execute("CREATE TABLE IF NOT EXISTS borrow_records (" +
                    "record_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "book_id INTEGER NOT NULL," +
                    "member_id INTEGER NOT NULL," +
                    "borrow_date DATE NOT NULL," +
                    "due_date DATE NOT NULL," +
                    "return_status TEXT NOT NULL," +
                    "FOREIGN KEY(book_id) REFERENCES books(book_id) ON DELETE CASCADE," +
                    "FOREIGN KEY(member_id) REFERENCES members(member_id) ON DELETE CASCADE)");

            seedIfEmpty(connection);
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Database initialisation failed", ex);
            throw new RuntimeException("Database initialisation failed: " + ex.getMessage(), ex);
        }
    }

    private static void seedIfEmpty(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("SELECT COUNT(*) FROM books")) {
            if (rs.next() && rs.getInt(1) > 0) return;
        }

        connection.setAutoCommit(false);
        try {
            try (PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO books (title, author, category, availability_status) VALUES (?, ?, ?, ?)")) {
                insertBook(ps, "Introduction to Java", "John Smith", "Programming", "Available");
                insertBook(ps, "Database Systems", "Maria Garcia", "Computer Science", "Borrowed");
                insertBook(ps, "Software Engineering Principles", "Alan Brown", "Engineering", "Available");
            }
            try (PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO members (member_name, email, membership_type) VALUES (?, ?, ?)")) {
                insertMember(ps, "Alice Johnson", "alice.johnson@stmarys.ac.uk", "Student");
                insertMember(ps, "Michael Lee", "michael.lee@stmarys.ac.uk", "Staff");
                insertMember(ps, "Sara Ahmed", "sara.ahmed@stmarys.ac.uk", "Student");
            }
            try (PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO borrow_records (book_id, member_id, borrow_date, due_date, return_status) VALUES (?, ?, ?, ?, ?)")) {
                insertBorrow(ps, 2, 1, "2025-03-01", "2025-03-15", "Borrowed");
                insertBorrow(ps, 1, 2, "2025-03-02", "2025-03-16", "Returned");
                insertBorrow(ps, 3, 3, "2025-03-05", "2025-03-19", "Borrowed");
            }
            connection.commit();
        } catch (SQLException ex) {
            connection.rollback();
            throw ex;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    private static void insertBook(PreparedStatement ps, String title, String author, String category, String status) throws SQLException {
        ps.setString(1, title); ps.setString(2, author); ps.setString(3, category); ps.setString(4, status); ps.executeUpdate();
    }

    private static void insertMember(PreparedStatement ps, String name, String email, String type) throws SQLException {
        ps.setString(1, name); ps.setString(2, email); ps.setString(3, type); ps.executeUpdate();
    }

    private static void insertBorrow(PreparedStatement ps, int bookId, int memberId, String borrow, String due, String status) throws SQLException {
        ps.setInt(1, bookId); ps.setInt(2, memberId); ps.setString(3, borrow); ps.setString(4, due); ps.setString(5, status); ps.executeUpdate();
    }
}
