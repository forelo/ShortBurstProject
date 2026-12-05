package Modules;

import Modules.DatabaseObjects.DatabaseConfigBuilder;
import Modules.DatabaseObjects.SnmpResultObject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;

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

    @Override
    public void close() throws Exception {
        emf.close();
    }
}
