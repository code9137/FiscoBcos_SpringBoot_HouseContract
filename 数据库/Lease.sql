CREATE DATABASE lease;

USE Lease;
CREATE TABLE `house_leasing_contract` (
  `hash` CHAR(66) NOT NULL COMMENT '合同哈希值（区块链哈希，0x开头+64位十六进制字符）',
  `landlord` CHAR(42) NOT NULL COMMENT '房东账户地址（Solidity的address类型，0x开头+40位十六进制字符）',
  `tenant` CHAR(42) NOT NULL COMMENT '租客账户地址（Solidity的address类型，0x开头+40位十六进制字符）',
  `landlord_name` CHAR(42) NOT NULL COMMENT '房东名字',
  `tenant_name` CHAR(42) NOT NULL COMMENT '租客名字',
  `monthly_rent` BIGINT NOT NULL COMMENT '每月租金金额（整型，无小数点）',
  `deposit_amount` BIGINT NOT NULL COMMENT '押金金额（整型，无小数点）',
  `rent_due_date` INT NOT NULL COMMENT '租金到期日（天数，如每月5号则存5）',
  `lease_start_date` BIGINT NOT NULL COMMENT '租赁开始日期（时间戳，秒级，对应Solidity的uint256）',
  `lease_end_date` BIGINT NOT NULL COMMENT '租赁结束日期（时间戳，秒级，对应Solidity的uint256）',

  PRIMARY KEY (`hash`) COMMENT '以合同哈希作为主键，保证唯一性',
  INDEX `idx_landlord` (`landlord`) COMMENT '房东地址索引，加速按房东查询',
  INDEX `idx_tenant` (`tenant`) COMMENT '租客地址索引，加速按租客查询'
) ENGINE=INNODB DEFAULT CHARSET=utf8mb4 COMMENT='房屋租赁合约表（适配区块链Solidity类型）';







-- 创建合同表
CREATE TABLE IF NOT EXISTS house_contract (
    -- 合同的哈希码(主键)，使用 CHAR(64) 因为哈希通常是 64 个十六进制字符
    HASH CHAR(66) NOT NULL PRIMARY KEY COMMENT '合同哈希码（主键）',
    
    -- 地区信息
    _area VARCHAR(100) NOT NULL COMMENT '地区',
    
    -- 楼栋信息
    _building VARCHAR(50) NOT NULL COMMENT '楼栋',
    
    -- 房号信息
    _num VARCHAR(50) NOT NULL COMMENT '房号',
    
    -- 收款日期信息，使用 DATE 或 DATETIME 类型
    TIME DATETIME NOT NULL COMMENT '收款日期',
    
    -- 索引
    INDEX idx_area (_area),
    INDEX idx_building (_building),
    INDEX idx_num (_num),
    INDEX idx_time (TIME)
)ENGINE=INNODB DEFAULT CHARSET=utf8mb4 COMMENT='房屋押金表';


