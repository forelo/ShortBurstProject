package Modules.DatabaseObjects;

import Config.ConfigLoader;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.cfg.Environment;

public class DatabaseConfigBuilder {

    public EntityManagerFactory getDatabaseConfigBuilder() {

        // Info: https://docs.hibernate.org/orm/7.4/userguide/html_single/#bootstrap-native-simple
        Configuration hib = new Configuration();

        // Connection settings
        hib.setProperty(Environment.JAKARTA_JDBC_URL, ConfigLoader.getProperty("db.url"));
        hib.setProperty(Environment.JAKARTA_JDBC_USER, ConfigLoader.getProperty("db.user"));
        hib.setProperty(Environment.JAKARTA_JDBC_PASSWORD, ConfigLoader.getProperty("db.password"));
        hib.setProperty(Environment.JAKARTA_JDBC_DRIVER, "com.mysql.cj.jdbc.Driver");
        hib.setProperty(Environment.DIALECT, "org.hibernate.dialect.MySQLDialect");
        // Do not alter database itself
        hib.setProperty(Environment.HBM2DDL_AUTO, "none");
        // Hide SQL output
        // Info: https://docs.hibernate.org/orm/7.4/userguide/html_single/#settings-hibernate.show_sql
        hib.setProperty(Environment.SHOW_SQL, "false");

        // Register application entities (database table objects)
        hib.addAnnotatedClass(SnmpResultObject.class);

        // Return configuration
        return hib.buildSessionFactory();
    }
}
