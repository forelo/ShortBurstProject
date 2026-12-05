package Objects;

import Modules.Interfaces.SnmpTargetInterface;

public class SnmpObject {
    private final String ip;
    private final SnmpTargetInterface target;
    private final String oid;

    public SnmpObject(String ip, SnmpTargetInterface target, String oid) {
        this.ip = ip;
        this.target = target;
        this.oid = oid;
    }

    public String getIp() {
        return ip;
    }

    public SnmpTargetInterface getTarget() {
        return target;
    }

    public String getOid() {
        return oid;
    }
}
