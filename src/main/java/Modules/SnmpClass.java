package Modules;

/* Info:
   https://agentpp.com/doc/snmp4j/org.snmp4j/org/snmp4j/package-summary.html#example-for-sending-a-synchronous-message-heading
*/

import Objects.SnmpObject;
import org.snmp4j.Snmp;
import org.snmp4j.transport.DefaultUdpTransportMapping;

import java.net.SocketException;

public class SnmpClass {
    private final Snmp snmp;

    public SnmpClass() {
        try {
            this.snmp = new Snmp(new DefaultUdpTransportMapping());
        } catch (SocketException e) {
            throw new RuntimeException(e);
        }
    }

    /*
     * SNMP call
     */

    public void callSnmpHost(SnmpObject object) {

        // Create a PDU

        // Set target

        // Sending SNMP call and wait for a response

    }
}
