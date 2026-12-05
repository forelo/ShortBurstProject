package Modules.Interfaces;

public interface SnmpTargetInterface {
    String getIp();

    SnmpTargetInterface getCommunity();

    String getOid();
}
