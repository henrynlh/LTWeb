package murach.data;

import jakarta.persistence.*;
import java.sql.SQLException;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;
import murach.business.User;

public class UserDB {
    public static int insert(User user) {
        return write(em -> {
            em.persist(user);
            return 1;
        });
    }

    public static int update(String email, Consumer<User> changes) {
        return write(em -> {
            User user = selectUser(em, email, LockModeType.PESSIMISTIC_WRITE);
            if (user == null) return 0;
            changes.accept(user);
            em.merge(user);
            return 1;
        });
    }

    public static int delete(String email) {
        return write(em -> {
            User user = selectUser(em, email, LockModeType.PESSIMISTIC_WRITE);
            if (user == null) return 0;
            em.remove(user);
            return 1;
        });
    }

    public static List<User> selectUsers() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.createQuery("SELECT u FROM User u ORDER BY u.userId", User.class)
                    .setMaxResults(100).getResultList();
        } finally {
            em.close();
        }
    }

    public static User selectUser(String email) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return selectUser(em, email, LockModeType.NONE);
        } finally {
            em.close();
        }
    }

    private static User selectUser(EntityManager em, String email, LockModeType lock) {
        TypedQuery<User> query = em.createQuery("SELECT u FROM User u WHERE u.email = :email", User.class);
        query.setParameter("email", email);
        query.setLockMode(lock);
        try {
            return query.getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    private static int write(ToIntFunction<EntityManager> operation) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            int count = operation.applyAsInt(em);
            transaction.commit();
            return count;
        } catch (RuntimeException e) {
            if (transaction.isActive()) transaction.rollback();
            if (isDuplicate(e)) return 0;
            throw e;
        } finally {
            em.close();
        }
    }

    private static boolean isDuplicate(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sql && "23505".equals(sql.getSQLState())) return true;
        }
        return false;
    }
}
