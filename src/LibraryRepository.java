import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LibraryRepository {

    // =========================
    // BOOK METHODS
    // =========================

    public List<Book> getBooks(String keyword) throws SQLException {
        List<Book> books = new ArrayList<>();

        String sql = """
                SELECT book_id, title, author, category, availability_status
                FROM books
                WHERE title LIKE ?
                   OR author LIKE ?
                    OR category LIKE ?
                   OR availability_status LIKE ?
                   OR CAST(book_id AS TEXT) LIKE ?
                ORDER BY book_id
                
                """;

        String search = "%" + keyword + "%";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, search);
            stmt.setString(2, search);
            stmt.setString(3, search);
            stmt.setString(4, search);
            stmt.setString(5, search);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    books.add(new Book(
                            rs.getInt("book_id"),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getString("category"),
                            rs.getString("availability_status")
                    ));
                }
            }
        }

        return books;
    }

    public void addBook(Book book) throws SQLException {
        validateBook(book);

        String sql = """
                INSERT INTO books (title, author, category, availability_status)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, book.getTitle());
            stmt.setString(2, book.getAuthor());
            stmt.setString(3, book.getCategory());
            stmt.setString(4, book.getAvailabilityStatus());
            stmt.executeUpdate();
        }
    }

    public void updateBook(Book book) throws SQLException {
        validateBook(book);

        String sql = """
                UPDATE books
                SET title = ?, author = ?, category = ?, availability_status = ?
                WHERE book_id = ?
                """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, book.getTitle());
            stmt.setString(2, book.getAuthor());
            stmt.setString(3, book.getCategory());
            stmt.setString(4, book.getAvailabilityStatus());
            stmt.setInt(5, book.getBookId());

            int rows = stmt.executeUpdate();

            if (rows == 0) {
                throw new SQLException("Book not found.");
            }
        }
    }

    public void deleteBook(int bookId) throws SQLException {
        String sql = "DELETE FROM books WHERE book_id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookId);

            int rows = stmt.executeUpdate();

            if (rows == 0) {
                throw new SQLException("Book not found.");
            }
        }
    }

    // =========================
    // MEMBER METHODS
    // =========================

    public List<Member> getMembers(String keyword) throws SQLException {
        List<Member> members = new ArrayList<>();

        String sql = """
                SELECT member_id, member_name, email, membership_type
                FROM members
                WHERE member_name LIKE ?
                   OR email LIKE ?
                   OR membership_type LIKE ?
                   OR CAST(member_id AS TEXT) LIKE ?
                ORDER BY member_id
                """;

        String search = "%" + keyword + "%";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, search);
            stmt.setString(2, search);
            stmt.setString(3, search);
            stmt.setString(4, search);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    members.add(new Member(
                            rs.getInt("member_id"),
                            rs.getString("member_name"),
                            rs.getString("email"),
                            rs.getString("membership_type")
                    ));
                }
            }
        }

        return members;
    }

    public void addMember(Member member) throws SQLException {
        validateMember(member);

        String sql = """
                INSERT INTO members (member_name, email, membership_type)
                VALUES (?, ?, ?)
                """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, member.getMemberName());
            stmt.setString(2, member.getEmail());
            stmt.setString(3, member.getMembershipType());
            stmt.executeUpdate();
        }
    }

    public void updateMember(Member member) throws SQLException {
        validateMember(member);

        String sql = """
                UPDATE members
                SET member_name = ?, email = ?, membership_type = ?
                WHERE member_id = ?
                """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, member.getMemberName());
            stmt.setString(2, member.getEmail());
            stmt.setString(3, member.getMembershipType());
            stmt.setInt(4, member.getMemberId());

            int rows = stmt.executeUpdate();

            if (rows == 0) {
                throw new SQLException("Member not found.");
            }
        }
    }

    public void deleteMember(int memberId) throws SQLException {
        String sql = "DELETE FROM members WHERE member_id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, memberId);

            int rows = stmt.executeUpdate();

            if (rows == 0) {
                throw new SQLException("Member not found.");
            }
        }
    }

    // =========================
    // BORROW METHODS
    // =========================

    public List<BorrowRecord> getBorrowRecords(
            String keyword,
            String fromDate,
            String toDate,
            boolean overdueOnly
    ) throws SQLException {

        List<BorrowRecord> records = new ArrayList<>();

        StringBuilder sql = new StringBuilder("""
                SELECT record_id, book_id, member_id, borrow_date, due_date, return_status
                FROM borrow_records
                WHERE 1 = 1
                """);

        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("""
                    AND (
                        CAST(record_id AS TEXT) LIKE ?
                        OR CAST(book_id AS TEXT) LIKE ?
                        OR CAST(member_id AS TEXT) LIKE ?
                        OR return_status LIKE ?
                    )
                    """);

            String search = "%" + keyword.trim() + "%";
            params.add(search);
            params.add(search);
            params.add(search);
            params.add(search);
        }

        if (fromDate != null && !fromDate.trim().isEmpty()) {
            sql.append(" AND borrow_date >= ? ");
            params.add(fromDate.trim());
        }

        if (toDate != null && !toDate.trim().isEmpty()) {
            sql.append(" AND due_date <= ? ");
            params.add(toDate.trim());
        }

        if (overdueOnly) {
            sql.append(" AND return_status = 'Overdue' ");
        }

        sql.append(" ORDER BY record_id ");

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    records.add(new BorrowRecord(
                            rs.getInt("record_id"),
                            rs.getInt("book_id"),
                            rs.getInt("member_id"),
                            rs.getString("borrow_date"),
                            rs.getString("due_date"),
                            rs.getString("return_status")
                    ));
                }
            }
        }

        return records;
    }

    public void addBorrowRecord(BorrowRecord record) throws SQLException {
        validateBorrow(record);

        String checkBookSql = "SELECT availability_status FROM books WHERE book_id = ?";
        String insertSql = """
                INSERT INTO borrow_records (book_id, member_id, borrow_date, due_date, return_status)
                VALUES (?, ?, ?, ?, ?)
                """;
        String updateBookSql = """
                UPDATE books
                SET availability_status = 'Borrowed'
                WHERE book_id = ?
                """;

        try (Connection conn = DatabaseManager.getConnection()) {
            conn.setAutoCommit(false);

            try {
                try (PreparedStatement checkStmt = conn.prepareStatement(checkBookSql)) {
                    checkStmt.setInt(1, record.getBookId());

                    try (ResultSet rs = checkStmt.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Book ID not found.");
                        }

                        String status = rs.getString("availability_status");

                        if ("Borrowed".equalsIgnoreCase(status)) {
                            throw new SQLException("This book is already borrowed.");
                        }
                    }
                }

                try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                    insertStmt.setInt(1, record.getBookId());
                    insertStmt.setInt(2, record.getMemberId());
                    insertStmt.setString(3, record.getBorrowDate());
                    insertStmt.setString(4, record.getDueDate());
                    insertStmt.setString(5, record.getReturnStatus());
                    insertStmt.executeUpdate();
                }

                try (PreparedStatement updateStmt = conn.prepareStatement(updateBookSql)) {
                    updateStmt.setInt(1, record.getBookId());
                    updateStmt.executeUpdate();
                }

                conn.commit();

            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void updateBorrowRecord(BorrowRecord record) throws SQLException {
        validateBorrow(record);

        String sql = """
                UPDATE borrow_records
                SET book_id = ?, member_id = ?, borrow_date = ?, due_date = ?, return_status = ?
                WHERE record_id = ?
                """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, record.getBookId());
            stmt.setInt(2, record.getMemberId());
            stmt.setString(3, record.getBorrowDate());
            stmt.setString(4, record.getDueDate());
            stmt.setString(5, record.getReturnStatus());
            stmt.setInt(6, record.getRecordId());

            int rows = stmt.executeUpdate();

            if (rows == 0) {
                throw new SQLException("Borrow record not found.");
            }
        }
    }

    public void deleteBorrowRecord(int recordId) throws SQLException {
        String sql = "DELETE FROM borrow_records WHERE record_id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, recordId);

            int rows = stmt.executeUpdate();

            if (rows == 0) {
                throw new SQLException("Borrow record not found.");
            }
        }
    }

    public void returnBook(int recordId) throws SQLException {
        String getBookSql = """
                SELECT book_id
                FROM borrow_records
                WHERE record_id = ?
                """;

        String updateRecordSql = """
                UPDATE borrow_records
                SET return_status = 'Returned'
                WHERE record_id = ?
                """;

        String updateBookSql = """
                UPDATE books
                SET availability_status = 'Available'
                WHERE book_id = ?
                """;

        try (Connection conn = DatabaseManager.getConnection()) {
            conn.setAutoCommit(false);

            try {
                int bookId;

                try (PreparedStatement getBookStmt = conn.prepareStatement(getBookSql)) {
                    getBookStmt.setInt(1, recordId);

                    try (ResultSet rs = getBookStmt.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Borrow record not found.");
                        }

                        bookId = rs.getInt("book_id");
                    }
                }

                try (PreparedStatement updateRecordStmt = conn.prepareStatement(updateRecordSql)) {
                    updateRecordStmt.setInt(1, recordId);
                    updateRecordStmt.executeUpdate();
                }

                try (PreparedStatement updateBookStmt = conn.prepareStatement(updateBookSql)) {
                    updateBookStmt.setInt(1, bookId);
                    updateBookStmt.executeUpdate();
                }

                conn.commit();

            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void markAutomaticOverdue() throws SQLException {
        String sql = """
                UPDATE borrow_records
                SET return_status = 'Overdue'
                WHERE return_status = 'Borrowed'
                  AND due_date < date('now')
                """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.executeUpdate();
        }
    }

    // =========================
    // DASHBOARD COUNT
    // =========================

    public int count(String tableName) throws SQLException {
        if (!tableName.equals("books")
                && !tableName.equals("members")
                && !tableName.equals("borrow_records")) {
            throw new SQLException("Invalid table name.");
        }

        String sql = "SELECT COUNT(*) FROM " + tableName;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // =========================
    // VALIDATION
    // =========================

    private void validateBook(Book book) {
        ValidationUtils.requireNotBlank(book.getTitle(), "Title");
        ValidationUtils.requireNotBlank(book.getAuthor(), "Author");
        ValidationUtils.requireNotBlank(book.getCategory(), "Category");
        ValidationUtils.requireNotBlank(book.getAvailabilityStatus(), "Availability status");
    }

    private void validateMember(Member member) {
        ValidationUtils.requireNotBlank(member.getMemberName(), "Member name");
        ValidationUtils.validateEmail(member.getEmail());
        ValidationUtils.requireNotBlank(member.getMembershipType(), "Membership type");
    }

    private void validateBorrow(BorrowRecord record) {
        if (record.getBookId() <= 0) {
            throw new IllegalArgumentException("Book ID must be numeric.");
        }

        if (record.getMemberId() <= 0) {
            throw new IllegalArgumentException("Member ID must be numeric.");
        }

        ValidationUtils.requireNotBlank(record.getBorrowDate(), "Borrow date");
        ValidationUtils.requireNotBlank(record.getDueDate(), "Due date");
        ValidationUtils.requireNotBlank(record.getReturnStatus(), "Return status");
    }
}