package dao;

import entity.Loan;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateUtil;

import java.util.List;

public class LoanDao {

    public void save(Loan loan) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(loan);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null)
                transaction.rollback();
            e.printStackTrace();
        }
    }

    public void update(Loan loan) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.merge(loan);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null)
                transaction.rollback();
            e.printStackTrace();
        }
    }

    public void delete(Long id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Loan loan = session.get(Loan.class, id);
            if (loan != null) {
                session.remove(loan);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null)
                transaction.rollback();
            e.printStackTrace();
        }
    }

    public Loan getById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Loan.class, id);
        }
    }

    public List<Loan> getAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // Join fetch to avoid lazy loading issues in simple console app if needed,
            // but standard lazy load works as long as we access properties inside session
            // or use join fetch.
            // For simple listing, simple query is fine.
            return session.createQuery("from Loan l join fetch l.book join fetch l.student", Loan.class).list();
        }
    }

    // Helper to find active loan for a book
    public Loan findActiveLoanByBookId(Long bookId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // Assuming active loan has returnDate = null
            return session.createQuery("from Loan l where l.book.id = :bid and l.returnDate is null", Loan.class)
                    .setParameter("bid", bookId)
                    .uniqueResult();
        }
    }
}
