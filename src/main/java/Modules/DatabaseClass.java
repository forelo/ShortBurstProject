package Modules;

import Modules.DatabaseObjects.DatabaseConfigBuilder;
import Modules.DatabaseObjects.SnmpResultObject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;

import java.time.Duration;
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

        return calculateKBps(list);
    }

    @Override
    public void close() throws Exception {
        emf.close();
    }

    private List<SnmpResultObject> calculateKBps(List<SnmpResultObject> dataFromDatabase) {
        // Result list
        List<SnmpResultObject> result = new ArrayList<>();

        // return empty list when no data is found
        if (dataFromDatabase.isEmpty())
            return result;


        // Get starting point, create new object > prevent overwriting
        SnmpResultObject first = new SnmpResultObject(
                dataFromDatabase.getFirst().getDevice(),
                dataFromDatabase.getFirst().getDate(),
                dataFromDatabase.getFirst().getOid(),
                dataFromDatabase.getFirst().getValue()
        );

        for (SnmpResultObject object : dataFromDatabase) {
            object.setValue(
                    String.valueOf(rawValueToKbps(first, object))
            );
            result.add(object);
        }

        // Drop first because it's zero KBps
        result.removeFirst();

        return result;
    }

    /**
     * ifHCInOctets to KBytes converter
     * Based on two timestamps
     *
     * @param firstMeasure  {@link SnmpResultObject}
     * @param secondMeasure {@link SnmpResultObject}
     * @return double
     */
    private double rawValueToKbps(SnmpResultObject firstMeasure, SnmpResultObject secondMeasure) {
        // Get value difference
        long delta = Long.parseLong(secondMeasure.getValue()) - Long.parseLong(firstMeasure.getValue());

        // Time period difference is fixed at 5 seconds for now
        double seconds = Duration.between(firstMeasure.getDate(), secondMeasure.getDate()).toMillis() / 1000.0;

        // Return Kb/s
        return delta * 8 / seconds / 1_000.0;
    }
}
