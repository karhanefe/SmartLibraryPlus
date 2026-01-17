package app;

import dao.BookDao;
import dao.LoanDao;
import dao.StudentDao;
import entity.Book;
import entity.BookStatus;
import entity.Loan;
import entity.Student;
import util.HibernateUtil;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final BookDao bookDao = new BookDao();
    private static final StudentDao studentDao = new StudentDao();
    private static final LoanDao loanDao = new LoanDao();

    public static void main(String[] args) {
        // Initialize DB
        HibernateUtil.getSessionFactory();
        System.out.println("=== SmartLibraryPlus Başlatılıyor ===");

        while (true) {
            printMenu();
            int choice = -1;
            try {
                System.out.print("Seçiminiz: ");
                String input = scanner.nextLine();
                if (input.trim().isEmpty())
                    continue;
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Hata: Lütfen geçerli bir sayı giriniz.");
                continue;
            }

            if (choice == 0) {
                System.out.println("Çıkış yapılıyor...");
                HibernateUtil.shutdown();
                break;
            }

            switch (choice) {
                case 1:
                    addBook();
                    break;
                case 2:
                    listBooks();
                    break;
                case 3:
                    addStudent();
                    break;
                case 4:
                    listStudents();
                    break;
                case 5:
                    borrowBook();
                    break;
                case 6:
                    listLoans();
                    break;
                case 7:
                    returnBook();
                    break;
                default:
                    System.out.println("Geçersiz seçim!");
            }
            System.out.println();
        }
    }

    private static void printMenu() {
        System.out.println("\n--- ANA MENÜ ---");
        System.out.println("1 - Kitap Ekle");
        System.out.println("2 - Kitapları Listele");
        System.out.println("3 - Öğrenci Ekle");
        System.out.println("4 - Öğrencileri Listele");
        System.out.println("5 - Kitap Ödünç Ver");
        System.out.println("6 - Ödünç Listesini Görüntüle");
        System.out.println("7 - Kitap Geri Teslim Al");
        System.out.println("0 - Çıkış");
    }

    private static void addBook() {
        System.out.println("\n[Kitap Ekle]");
        System.out.print("Başlık: ");
        String title = scanner.nextLine();
        System.out.print("Yazar: ");
        String author = scanner.nextLine();
        int year = 0;
        try {
            System.out.print("Yıl: ");
            year = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Hata: Yıl sayı olmalı.");
            return;
        }

        Book book = new Book(title, author, year);
        bookDao.save(book);
        System.out.println("Kitap kaydedildi: " + book.getTitle());
    }

    private static void listBooks() {
        System.out.println("\n[Kitap Listesi]");
        List<Book> books = bookDao.getAll();
        if (books.isEmpty()) {
            System.out.println("Kayıtlı kitap yok.");
        } else {
            System.out.printf("%-5s %-30s %-20s %-6s %-10s%n", "ID", "BAŞLIK", "YAZAR", "YIL", "DURUM");
            System.out.println("-----------------------------------------------------------------------------");
            for (Book b : books) {
                System.out.printf("%-5d %-30s %-20s %-6d %-10s%n",
                        b.getId(),
                        truncate(b.getTitle(), 30),
                        truncate(b.getAuthor(), 20),
                        b.getYear(),
                        b.getStatus());
            }
        }
    }

    private static void addStudent() {
        System.out.println("\n[Öğrenci Ekle]");
        System.out.print("İsim: ");
        String name = scanner.nextLine();
        System.out.print("Departman: ");
        String dept = scanner.nextLine();

        Student student = new Student(name, dept);
        studentDao.save(student);
        System.out.println("Öğrenci kaydedildi: " + student.getName());
    }

    private static void listStudents() {
        System.out.println("\n[Öğrenci Listesi]");
        List<Student> students = studentDao.getAll();
        if (students.isEmpty()) {
            System.out.println("Kayıtlı öğrenci yok.");
        } else {
            System.out.printf("%-5s %-30s %-20s%n", "ID", "İSİM", "DEPARTMAN");
            System.out.println("-----------------------------------------------------------");
            for (Student s : students) {
                System.out.printf("%-5d %-30s %-20s%n",
                        s.getId(),
                        truncate(s.getName(), 30),
                        truncate(s.getDepartment(), 20));
            }
        }
    }

    private static void borrowBook() {
        System.out.println("\n[Kitap Ödünç Ver]");

        System.out.print("Öğrenci ID: ");
        Long studentId = parseLongInput();
        if (studentId == null)
            return;

        Student student = studentDao.getById(studentId);
        if (student == null) {
            System.out.println("Hata: Öğrenci bulunamadı.");
            return;
        }

        System.out.print("Kitap ID: ");
        Long bookId = parseLongInput();
        if (bookId == null)
            return;

        Book book = bookDao.getById(bookId);
        if (book == null) {
            System.out.println("Hata: Kitap bulunamadı.");
            return;
        }

        if (book.getStatus() == BookStatus.BORROWED) {
            System.out.println("Hata: Bu kitap zaten ödünç verilmiş (Status: BORROWED).");
            return;
        }

        System.out.print("Ödünç Tarihi (YYYY-MM-DD) [Boş geçilirse bugün]: ");
        String dateStr = scanner.nextLine();
        LocalDate borrowDate = LocalDate.now();
        if (!dateStr.trim().isEmpty()) {
            try {
                borrowDate = LocalDate.parse(dateStr);
            } catch (DateTimeParseException e) {
                System.out.println("Hata: Geçersiz tarih formatı.");
                return;
            }
        }

        Loan loan = new Loan(student, book, borrowDate);
        book.setStatus(BookStatus.BORROWED);

        try {
            loanDao.save(loan);
            bookDao.update(book);
            System.out.println("Kitap ödünç verildi.");
        } catch (Exception e) {
            System.out.println("Hata: Ödünç verilemedi. (Veritabanı kısıtlaması veya hata)");
        }
    }

    private static void listLoans() {
        System.out.println("\n[Ödünç Listesi (Aktif/Tüm)]");
        List<Loan> loans = loanDao.getAll();
        if (loans.isEmpty()) {
            System.out.println("Kayıt yok.");
        } else {
            System.out.printf("%-20s %-30s %-15s %-15s%n", "ÖĞRENCİ", "KİTAP", "ALIŞ", "İADE");
            System.out.println("-----------------------------------------------------------------------------------");
            for (Loan l : loans) {
                String rDate = (l.getReturnDate() == null) ? "-" : l.getReturnDate().toString();
                System.out.printf("%-20s %-30s %-15s %-15s%n",
                        truncate(l.getStudent().getName(), 20),
                        truncate(l.getBook().getTitle(), 30),
                        l.getBorrowDate(),
                        rDate);
            }
        }
    }

    private static void returnBook() {
        System.out.println("\n[Kitap Geri Teslim Al]");
        System.out.print("Kitap ID: ");
        Long bookId = parseLongInput();
        if (bookId == null)
            return;

        Loan loan = loanDao.findActiveLoanByBookId(bookId);
        if (loan == null) {
            System.out.println("Hata: Bu kitaba ait aktif bir ödünç kaydı bulunamadı.");
            return;
        }

        System.out.print("İade Tarihi (YYYY-MM-DD) [Bugün]: ");
        String dateStr = scanner.nextLine();
        LocalDate returnDate = LocalDate.now();
        if (!dateStr.trim().isEmpty()) {
            try {
                returnDate = LocalDate.parse(dateStr);
            } catch (DateTimeParseException e) {
                System.out.println("Hata: Geçersiz tarih.");
                return;
            }
        }

        loan.setReturnDate(returnDate);
        loan.getBook().setStatus(BookStatus.AVAILABLE);

        loanDao.update(loan);
        bookDao.update(loan.getBook());
        System.out.println("Kitap iade alındı.");
    }

    private static Long parseLongInput() {
        try {
            return Long.parseLong(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Hata: Geçersiz ID.");
            return null;
        }
    }

    private static String truncate(String s, int len) {
        if (s == null)
            return "";
        if (s.length() > len)
            return s.substring(0, len - 3) + "...";
        return s;
    }
}
