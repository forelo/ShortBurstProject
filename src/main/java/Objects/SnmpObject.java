package Objects;

import Modules.Interfaces.SnmpTargetInterface;

public class SnmpObject {
    private final SnmpTargetInterface target;
    private final String oid;

    public SnmpObject(SnmpTargetInterface target, String oid) {
        this.target = target;
        this.oid = oid;
    }

    public SnmpTargetInterface getTarget() {
        return target;
    }

    public String getOid() {
        return oid;
    }
}
