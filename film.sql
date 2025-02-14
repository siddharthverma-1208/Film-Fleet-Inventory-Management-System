/*
SQLyog Ultimate v8.82 
MySQL - 5.1.45-community : Database - film_fleet
*********************************************************************
*/

/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
CREATE DATABASE /*!32312 IF NOT EXISTS*/`film_fleet` /*!40100 DEFAULT CHARACTER SET latin1 */;

USE `film_fleet`;

/*Table structure for table `album_mstr` */

DROP TABLE IF EXISTS `album_mstr`;

CREATE TABLE `album_mstr` (
  `album_id` int(11) NOT NULL AUTO_INCREMENT,
  `type` varchar(10) DEFAULT NULL,
  `title` varchar(100) DEFAULT NULL,
  `singer` varchar(100) DEFAULT NULL,
  `director` varchar(100) DEFAULT NULL,
  `producer` varchar(100) DEFAULT NULL,
  `genre` varchar(50) DEFAULT NULL,
  `language` varchar(50) DEFAULT NULL,
  `release_year` int(11) DEFAULT NULL,
  `duration` varchar(20) DEFAULT NULL,
  `price` decimal(10,2) DEFAULT NULL,
  `stock` int(11) DEFAULT NULL,
  `description` text,
  PRIMARY KEY (`album_id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=latin1;

/*Data for the table `album_mstr` */

/*Table structure for table `customer_mstr` */

DROP TABLE IF EXISTS `customer_mstr`;

CREATE TABLE `customer_mstr` (
  `cust_id` int(11) NOT NULL AUTO_INCREMENT,
  `cust_name` varchar(100) DEFAULT NULL,
  `mobile` varchar(15) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`cust_id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=latin1;

/*Data for the table `customer_mstr` */

/*Table structure for table `invoice_mstr` */

DROP TABLE IF EXISTS `invoice_mstr`;

CREATE TABLE `invoice_mstr` (
  `invoice_id` int(11) NOT NULL AUTO_INCREMENT,
  `invoice_date` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `cust_id` int(11) DEFAULT NULL,
  `total_amount` decimal(10,2) NOT NULL,
  `created_by` int(11) NOT NULL,
  PRIMARY KEY (`invoice_id`),
  KEY `cust_id` (`cust_id`),
  KEY `created_by` (`created_by`),
  CONSTRAINT `invoice_mstr_ibfk_1` FOREIGN KEY (`cust_id`) REFERENCES `customer_mstr` (`cust_id`),
  CONSTRAINT `invoice_mstr_ibfk_2` FOREIGN KEY (`created_by`) REFERENCES `login` (`eid`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=latin1;

/*Data for the table `invoice_mstr` */

/*Table structure for table `login` */

DROP TABLE IF EXISTS `login`;

CREATE TABLE `login` (
  `eid` int(4) NOT NULL AUTO_INCREMENT,
  `user` varchar(30) NOT NULL,
  `pswd` varchar(40) NOT NULL,
  `utype` varchar(20) NOT NULL,
  PRIMARY KEY (`eid`)
) ENGINE=InnoDB AUTO_INCREMENT=109 DEFAULT CHARSET=latin1;

/*Data for the table `login` */

/*Table structure for table `sales_details` */

DROP TABLE IF EXISTS `sales_details`;

CREATE TABLE `sales_details` (
  `detail_id` int(11) NOT NULL AUTO_INCREMENT,
  `invoice_id` int(11) DEFAULT NULL,
  `album_id` int(11) DEFAULT NULL,
  `quantity` int(11) DEFAULT NULL,
  `price` decimal(10,2) DEFAULT NULL,
  `total` decimal(10,2) DEFAULT NULL,
  PRIMARY KEY (`detail_id`),
  KEY `fk_sales_inv` (`invoice_id`),
  CONSTRAINT `fk_sales_inv` FOREIGN KEY (`invoice_id`) REFERENCES `invoice_mstr` (`invoice_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=latin1;

/*Data for the table `sales_details` */

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
