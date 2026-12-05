package Modules.SnmpObjects;

import Modules.Interfaces.SnmpTargetInterface;

public class CommunityTarget implements SnmpTargetInterface {
    private final String ip;
    private final int version;

    public CommunityTarget(String ip, int version) {
        this.ip = ip;
        this.version = version;
    }

    @Override
    public String getIp() {
        return ip;
    }

    @Override
    public int getVersion() {
        return version;
    }

}
