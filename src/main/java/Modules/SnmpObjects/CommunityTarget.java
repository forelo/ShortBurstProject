package Modules.SnmpObjects;

import Modules.Interfaces.SnmpTargetInterface;

public class CommunityTarget implements SnmpTargetInterface {
    @Override
    public String getIp() {
        return "";
    }

    @Override
    public SnmpTargetInterface getCommunity() {
        return null;
    }

    @Override
    public String getOid() {
        return "";
    }
}
