## Create database
```
CREATE TABLE `shortburst`.`snmp_result` (`id` INT NOT NULL AUTO_INCREMENT , `device` VARCHAR(50) NOT NULL , `date` DATE NOT NULL , `value` INT NOT NULL , PRIMARY KEY (`id`)) ENGINE = InnoDB;
```

## Add OID table column
```
ALTER TABLE `snmp_result` ADD `oid` VARCHAR(255) NOT NULL AFTER `device`;
```
