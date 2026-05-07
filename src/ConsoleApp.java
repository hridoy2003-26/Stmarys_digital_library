import java.util.List;
import java.util.Scanner;

public class ConsoleApp {
    private final Scanner scanner = new Scanner(System.in);
    private final LibraryRepository repository = new LibraryRepository();

    public void start() {
        while (true) {
            System.out.println("\n=== St Mary's Digital Library System ===");
            System.out.println("1. Manage Books");
            System.out.println("2. Manage Members");
            System.out.println("3. Manage Borrowing Records");
            System.out.println("4. Search Records");
            System.out.println("0. Exit System");
            String choice = input("Choose option: ");
            try {
                switch (choice) {
                    case "1" -> booksMenu();
                    case "2" -> membersMenu();
                    case "3" -> borrowMenu();
                    case "4" -> searchMenu();
                    case "0" -> { System.out.println("Goodbye."); return; }
                    default -> System.out.println("Invalid option.");
                }
            } catch (Exception ex) {
                System.out.println("ERROR: " + ex.getMessage());
            }
        }
    }

    private void booksMenu() throws Exception {
        System.out.println("\n1. Add Book  2. View Books  3. Update Book  4. Delete Book");
        switch (input("Choose: ")) {
            case "1" -> { repository.addBook(new Book(0, input("Title: "), input("Author: "), input("Category: "), input("Status Available/Borrowed: "))); System.out.println("Book added successfully."); }
            case "2" -> printBooks(repository.getBooks(""));
            case "3" -> { repository.updateBook(new Book(id("Book ID: "), input("Title: "), input("Author: "), input("Category: "), input("Status Available/Borrowed: "))); System.out.println("Book updated successfully."); }
            case "4" -> { repository.deleteBook(id("Book ID: ")); System.out.println("Book deleted successfully."); }
            default -> System.out.println("Invalid option.");
        }
    }

    private void membersMenu() throws Exception {
        System.out.println("\n1. Add Member  2. View Members  3. Update Member  4. Delete Member");
        switch (input("Choose: ")) {
            case "1" -> { repository.addMember(new Member(0, input("Name: "), input("Email: "), input("Type Student/Staff: "))); System.out.println("Member added successfully."); }
            case "2" -> printMembers(repository.getMembers(""));
            case "3" -> { repository.updateMember(new Member(id("Member ID: "), input("Name: "), input("Email: "), input("Type Student/Staff: "))); System.out.println("Member updated successfully."); }
            case "4" -> { repository.deleteMember(id("Member ID: ")); System.out.println("Member deleted successfully."); }
            default -> System.out.println("Invalid option.");
        }
    }

    private void borrowMenu() throws Exception {
        System.out.println("\n1. Add Borrow  2. View Borrow Records  3. Update Borrow  4. Delete Borrow  5. Mark Overdue");
        switch (input("Choose: ")) {
            case "1" -> { repository.addBorrowRecord(new BorrowRecord(0, id("Book ID: "), id("Member ID: "), input("Borrow date YYYY-MM-DD: "), input("Due date YYYY-MM-DD: "), input("Status Borrowed/Returned/Overdue: "))); System.out.println("Borrow record added successfully."); }
            case "2" -> printBorrow(repository.getBorrowRecords("", "", "", false));
            case "3" -> { repository.updateBorrowRecord(new BorrowRecord(id("Record ID: "), id("Book ID: "), id("Member ID: "), input("Borrow date YYYY-MM-DD: "), input("Due date YYYY-MM-DD: "), input("Status Borrowed/Returned/Overdue: "))); System.out.println("Borrow record updated successfully."); }
            case "4" -> { repository.deleteBorrowRecord(id("Record ID: ")); System.out.println("Borrow record deleted successfully."); }
            case "5" -> { repository.markAutomaticOverdue(); System.out.println("Overdue records updated."); }
            default -> System.out.println("Invalid option.");
        }
    }

    private void searchMenu() throws Exception {
        String key = input("Search keyword: ");
        printBooks(repository.getBooks(key));
        printMembers(repository.getMembers(key));
        printBorrow(repository.getBorrowRecords(key, "", "", false));
    }

    private void printBooks(List<Book> books) { System.out.println("\nBooks:"); for (Book b : books) System.out.printf("%d | %s | %s | %s | %s%n", b.getBookId(), b.getTitle(), b.getAuthor(), b.getCategory(), b.getAvailabilityStatus()); }
    private void printMembers(List<Member> members) { System.out.println("\nMembers:"); for (Member m : members) System.out.printf("%d | %s | %s | %s%n", m.getMemberId(), m.getMemberName(), m.getEmail(), m.getMembershipType()); }
    private void printBorrow(List<BorrowRecord> records) { System.out.println("\nBorrow Records:"); for (BorrowRecord r : records) System.out.printf("%d | Book %d | Member %d | %s | %s | %s%n", r.getRecordId(), r.getBookId(), r.getMemberId(), r.getBorrowDate(), r.getDueDate(), r.getReturnStatus()); }
    private int id(String label) { return ValidationUtils.parsePositiveInt(input(label), label.replace(":", "")); }
    private String input(String label) { System.out.print(label); return scanner.nextLine(); }
}
