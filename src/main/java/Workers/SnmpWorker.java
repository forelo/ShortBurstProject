package Workers;

import Objects.SnmpObject;

import java.util.ArrayList;
import java.util.List;

public class SnmpWorker {
    private final List<SnmpObject> snmpList = new ArrayList<>();

    /*
     * SNMP worker
     */



    /*
     * Object list
     */

    public void addSnmpObject(SnmpObject object) {
        snmpList.add(object);
    }

    public void removeSnmpObject(SnmpObject object) {
        snmpList.remove(object);
    }
}
