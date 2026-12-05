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
    private final String device;

    @Basic(optional = false)
    private final LocalDateTime date;

    @Basic(optional = false)
    private final String value;

    public SnmpResultObject(String device, LocalDateTime date, String value) {
        this.device = device;
        this.date = date;
        this.value = value;
    }

    public String getDevice() {
        return device;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public String getValue() {
        return value;
    }
}
