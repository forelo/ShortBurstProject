package Modules;

import Modules.DatabaseObjects.DatabaseConfigBuilder;
import Modules.DatabaseObjects.SnmpResultObject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DatabaseClass implements AutoCloseable {
    private final EntityManagerFactory emf;

    public DatabaseClass() {
        // Custom config builder
        DatabaseConfigBuilder db = new DatabaseConfigBuilder();
        // Get database config
        emf = db.getDatabaseConfigBuilder();
    }

    public void save(SnmpResultObject result) {
        // Create entity manager
        EntityManager em = emf.createEntityManager();
        // Create entity transaction
        EntityTransaction transaction = em.getTransaction();

        try {
            // Start transaction
            transaction.begin();
            // Create INSERT query based on object
            em.persist(result);
            // Execute transaction
            transaction.commit();
        } catch (RuntimeException exception) {
            if (transaction.isActive())
                transaction.rollback();
            // Print error
            System.out.println(exception.getMessage());
        } finally {
            em.close();
        }
    }

    public List<SnmpResultObject> getRange(LocalDateTime from, LocalDateTime to) {
        List<SnmpResultObject> list = new ArrayList<>();

        EntityManager em = emf.createEntityManager();

        // Create query and get list of objects back
        list = em.createQuery(
                        """
                                SELECT s FROM snmp_result s
                                WHERE s.date BETWEEN :from AND :to
                                ORDER BY s.date
                                """,
                        SnmpResultObject.class
                )
                .setParameter("from", from)
                .setParameter("to", to)
                .getResultList();

        return list;
    }

    @Override
    public void close() throws Exception {
        emf.close();
    }
}
