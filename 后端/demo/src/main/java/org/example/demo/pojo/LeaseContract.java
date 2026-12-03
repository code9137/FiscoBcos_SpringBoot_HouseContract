package org.example.demo.pojo;

import lombok.*;

@Data
@NoArgsConstructor      //无参
@AllArgsConstructor     //全参
@Getter
@Setter
public class LeaseContract {
    //实体类
    String landlord;    //房东的账户地址
    String tenant;      //租客的账户地址
    String landlord_name;   //房东的名字
    String tenant_name;     //租客的名字
    int monthly_rent;    //每月租金金额
    int deposit_amount;  //押金金额
    int rent_due_date;    //租金到期时间
    int lease_start_date; //租赁开始日期
    int lease_end_date;  //租赁结束日期

    String hash;        //合同的哈希码
}
