package Modules.SnmpObjects;

import Modules.Interfaces.SnmpTargetInterface;

public class UserTarget implements SnmpTargetInterface {
    private final String ip;
    private final int version;
    private final int SecurityLevel;
    private final String SecurityName;

    public UserTarget(String ip, int version, int securityLevel, String securityName) {
        this.ip = ip;
        this.version = version;
        SecurityLevel = securityLevel;
        SecurityName = securityName;
    }

    @Override
    public String getIp() {
        return ip;
    }

    @Override
    public int getVersion() {
        return version;
    }

    public int getSecurityLevel() {
        return SecurityLevel;
    }

    public String getSecurityName() {
        return SecurityName;
    }
}
