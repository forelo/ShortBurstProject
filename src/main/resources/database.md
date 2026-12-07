## Create database
```
CREATE TABLE `shortburst`.`snmp_result` (`id` INT NOT NULL AUTO_INCREMENT , `date` DATETIME NOT NULL , `device` VARCHAR(50) NOT NULL , `oid` VARCHAR(250) NOT NULL , `value` VARCHAR(250) NOT NULL , PRIMARY KEY (`id`)) ENGINE = InnoDB; 
```
