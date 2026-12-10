# SNMP monitor

## What it does

This application gets SNMP information from a network device and stores its values into a database.

The application shows a graph with the two snmp OID values, read from the database every few seconds.

## Configuration file

* config.properties

| Parameter                                  | Value |
|--------------------------------------------|-------|
| snmp.communityString=                | Device community string, mostly "public"      |
| snmp.deviceName=                           | Device name string      |
| snmp.serverIp=                             | Device IP address      |
| snmp.OID.WAN.IN=1.3.6.1.2.1.31.1.1.1.6.2   | OID value for WAN IN traffic (64 bit)      |
| snmp.OID.WAN.OUT=1.3.6.1.2.1.31.1.1.1.10.2 | OID value for WAN OUT traffic (64 bit)      |
| db.url=                                    | Database URL: jdbc:mysql://localhost:3306/\<database name\>     |
| db.user=                                   | Database username      |
| db.password=                               | Database password      |

## Libraries used

* org.snmp4j
* org.knowm.xchart
* org.hibernate.orm

### snmp4j

Website:
* https://www.snmp4j.org/

Technical documentation:
* https://agentpp.com/doc/snmp4j/org.snmp4j/org/snmp4j/package-summary.html

FAQ:
* https://doc.snmp.app/snmp4j/snmp4j-faq/usage-faq

Maven link:
* https://central.sonatype.com/artifact/org.snmp4j/snmp4j


### XChart

Website:
* https://knowm.org/open-source/xchart/
* https://github.com/knowm/XChart

Technical documentation:
* https://knowm.org/javadocs/xchart/org/knowm/xchart/package-summary.html

Example code:
* https://knowm.org/open-source/xchart/xchart-example-code/

Maven link:
* https://central.sonatype.com/artifact/org.knowm.xchart/xchart

### Hibernate ORM

Website:
* https://hibernate.org/orm/

Technical documentation:
* https://docs.hibernate.org/orm/7.4/javadocs/

Manual:
* https://docs.hibernate.org/orm/7.4/userguide/html_single/

Maven link:
* https://central.sonatype.com/artifact/org.hibernate.orm/hibernate-platform/7.4.17.Final

## Development

Developed by Michaël Hosdez
