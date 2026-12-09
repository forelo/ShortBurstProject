package Modules;

import Modules.DatabaseObjects.DatabaseConfigBuilder;
import Modules.DatabaseObjects.SnmpResultObject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class DatabaseClass implements AutoCloseable {
    private final EntityManagerFactory emf;

    public DatabaseClass() {
        // Custom config builder
        DatabaseConfigBuilder db = new DatabaseConfigBuilder();
        // Get database config
        emf = db.getDatabaseConfigBuilder();
    }

    public void save(SnmpResultObject result) {
        // Create entity manager / Session object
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
        List<SnmpResultObject> list;

        // Session object
        EntityManager em = emf.createEntityManager();

        // Create query and get list of objects back
        list = em.createQuery(
                        // Typed query
                        """
                                SELECT s FROM snmp_result s
                                WHERE s.date BETWEEN :from AND :to
                                ORDER BY s.date DESC
                                LIMIT 250
                                """,
                        // Object
                        SnmpResultObject.class
                )
                .setParameter("from", from)
                .setParameter("to", to)
                .getResultList()
                .reversed();

        return calculateKBps(list);
    }

    @Override
    public void close() {
        emf.close();
    }

    private List<SnmpResultObject> calculateKBps(List<SnmpResultObject> dataFromDatabase) {
        // Result list
        List<SnmpResultObject> result = new ArrayList<>();

        // return empty list when no data is found
        if (dataFromDatabase.isEmpty())
            return result;

        // Filter records by oid and sort by date
        dataFromDatabase.stream()
                // Collect by oid
                .collect(Collectors.groupingBy(SnmpResultObject::getOid))
                // Get only the objects, not the OID string
                .values()
                // Conversion
                .forEach((objects) -> {

                    // Convert to Kbps
                    for (int j = 1; j < objects.size(); j++) {
                        SnmpResultObject current = objects.get(j);
                        SnmpResultObject previous = objects.get(j - 1);
                        SnmpResultObject newObject = new SnmpResultObject(
                                current.getDevice(),
                                current.getDate(),
                                current.getOid(),
                                // kbps
                                String.valueOf(rawValueToKbps(previous, current))
                        );

                        result.add(newObject);
                    }
                });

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
        // Time period difference
        double seconds = Duration.between(firstMeasure.getDate(), secondMeasure.getDate()).toMillis() / 1000.0;

        // Return Kb/s
        //return delta * 8 / seconds / 1_000.0;

        double octets = octetsPerSecond(
                new BigDecimal(firstMeasure.getValue()).longValue(),
                new BigDecimal(secondMeasure.getValue()).longValue(),
                seconds
        );

        // Octets per second = Bytes per second
        // kbps = (octets/sec x 8) / 1000
        return (octets * 8) / 1_000.0;
    }

    private double octetsPerSecond(long prevOctets, long currOctets, double elapsedSeconds) {
        return octetsPerSecond(prevOctets, currOctets, elapsedSeconds, 64);
    }

    /**
     * Computes octets per second between two counter readings.
     *
     * @param prevOctets     previous counter value
     * @param currOctets     current counter value
     * @param elapsedSeconds elapsed time in seconds (must be > 0)
     * @param bits           counter width for wrap detection (32 or 64), or null
     * @return octets per second
     * @throws IllegalArgumentException if elapsedSeconds <= 0, or the counter
     *                                  decreased without a valid bits argument
     */
    private double octetsPerSecond(long prevOctets, long currOctets, double elapsedSeconds, Integer bits) {
        if (elapsedSeconds <= 0) {
            return 0;
            //throw new IllegalArgumentException("elapsed_seconds must be greater than 0");
        }

        long delta;
        if (currOctets >= prevOctets) {
            delta = currOctets - prevOctets;
        } else if (bits != null && (bits == 32 || bits == 64)) {
            long modulus = 1L << bits;
            delta = (modulus - prevOctets) + currOctets;
        } else {
            throw new IllegalArgumentException(
                    "Counter decreased; specify bits=32 or bits=64 for wrap, or check for reset");
        }

        return delta / elapsedSeconds;
    }
}
