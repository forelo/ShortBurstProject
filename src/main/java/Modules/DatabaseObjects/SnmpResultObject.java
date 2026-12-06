package Modules.DatabaseObjects;

/* Info:
 *  https://docs.hibernate.org/orm/7.4/userguide/html_single/#mapping-types
 */

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity(name = "snmp_result")
public class SnmpResultObject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Basic(optional = false)
    private String device;

    @Basic(optional = false)
    private LocalDateTime date;

    @Basic(optional = false)
    private String oid;

    @Basic(optional = false)
    private String value;

    // Required by Hibernate to create objects
    // Info: https://docs.hibernate.org/orm/7.4/userguide/html_single/#embeddable-instantiator
    protected SnmpResultObject() {
    }

    public SnmpResultObject(String device, LocalDateTime date, String oid, String value) {
        this.device = device;
        this.date = date;
        this.oid = oid;
        this.value = value;
    }

    public String getDevice() {
        return device;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public String getOid() {
        return oid;
    }

    public String getValue() {
        return value;
    }

    /*
     * SET
     */

    public void setValue(String val) {
        this.value = val;
    }
}
