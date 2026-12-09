package Modules;

/* Info:
   https://agentpp.com/doc/snmp4j/org.snmp4j/org/snmp4j/package-summary.html#example-for-sending-a-synchronous-message-heading
*/

import Config.ConfigLoader;
import Objects.SnmpObject;
import org.snmp4j.*;
import org.snmp4j.event.ResponseEvent;
import org.snmp4j.smi.*;
import org.snmp4j.transport.DefaultUdpTransportMapping;

import java.io.IOException;

public class SnmpClass {
    private final Snmp snmp;

    public SnmpClass() {
        try {
            TransportMapping<?> transport = new DefaultUdpTransportMapping();
            this.snmp = new Snmp(transport);
            transport.listen();

            // Shutdown hook, keep the connection open while running
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try {
                    snmp.close();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }));

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /*
     * SNMP call
     */

    public Variable callSnmpHost(SnmpObject object) {

        // Create a PDU
        PDU pdu = new PDU();
        pdu.setType(PDU.GET);
        pdu.add(new VariableBinding(new OID(object.getOid())));

        // Create address
        UdpAddress address = new UdpAddress(object.getTarget().getIp() + "/161");

        // Create target
        CommunityTarget<UdpAddress> target = new CommunityTarget<>();
        target.setCommunity(new OctetString(ConfigLoader.getProperty("snmp.communityString")));

        // Community and user target
        target.setVersion(object.getTarget().getVersion());
        target.setAddress(address);

        // User target
        if (object.getTarget() instanceof Modules.SnmpObjects.UserTarget) {
            target.setSecurityLevel(((Modules.SnmpObjects.UserTarget) object.getTarget()).getSecurityLevel());
            target.setSecurityName(new OctetString(((Modules.SnmpObjects.UserTarget) object.getTarget()).getSecurityName()));
        }

        // Global target properties
        target.setTimeout(1000);
        target.setRetries(1);

        // Sending SNMP call and wait for a response
        try {
            ResponseEvent<UdpAddress> response = snmp.send(pdu, target);

            if (response.getResponse() == null) return null;
            return response.getResponse().getVariable(new OID(object.getOid()));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
