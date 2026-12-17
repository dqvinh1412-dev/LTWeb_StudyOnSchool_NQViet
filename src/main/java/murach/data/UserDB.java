package murach.data;

import murach.business.User;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import java.util.List;
import java.util.function.Function;

public final class UserDB {
    private UserDB() {
    }

    public static void insert(User user) {
        inTransaction(entityManager -> {
            entityManager.persist(user);
            return null;
        });
    }

    public static boolean update(long id, User changes) {
        return inTransaction(entityManager -> {
            User user = entityManager.find(User.class, id);
            if (user == null) {
                return false;
            }
            user.setFirstName(changes.getFirstName());
            user.setLastName(changes.getLastName());
            user.setEmail(changes.getEmail());
            return true;
        });
    }

    public static boolean delete(long id) {
        return inTransaction(entityManager -> {
            User user = entityManager.find(User.class, id);
            if (user == null) {
                return false;
            }
            entityManager.remove(user);
            return true;
        });
    }

    public static User selectUser(String email) {
        EntityManager entityManager = createEntityManager();
        try {
            List<User> users = entityManager.createQuery(
                            "SELECT u FROM User u WHERE u.email = :email", User.class)
                    .setParameter("email", email)
                    .setMaxResults(1)
                    .getResultList();
            return users.isEmpty() ? null : users.get(0);
        } finally {
            entityManager.close();
        }
    }

    public static List<User> selectUsers() {
        EntityManager entityManager = createEntityManager();
        try {
            return entityManager.createQuery(
                            "SELECT u FROM User u ORDER BY u.userId", User.class)
                    .getResultList();
        } finally {
            entityManager.close();
        }
    }

    private static <T> T inTransaction(Function<EntityManager, T> work) {
        EntityManager entityManager = createEntityManager();
        try {
            EntityTransaction transaction = entityManager.getTransaction();
            try {
                transaction.begin();
                T result = work.apply(entityManager);
                transaction.commit();
                return result;
            } catch (RuntimeException failure) {
                if (transaction.isActive()) {
                    try {
                        transaction.rollback();
                    } catch (RuntimeException rollbackFailure) {
                        failure.addSuppressed(rollbackFailure);
                    }
                }
                throw failure;
            }
        } finally {
            entityManager.close();
        }
    }

    private static EntityManager createEntityManager() {
        return JpaUtil.getEntityManagerFactory().createEntityManager();
    }
}
