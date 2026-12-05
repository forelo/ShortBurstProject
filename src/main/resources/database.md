## Create database
```
CREATE TABLE `shortburst`.`snmp_result` (`id` INT NOT NULL AUTO_INCREMENT , `device` VARCHAR(50) NOT NULL , `date` DATE NOT NULL , `value` INT NOT NULL , PRIMARY KEY (`id`)) ENGINE = InnoDB;
```
