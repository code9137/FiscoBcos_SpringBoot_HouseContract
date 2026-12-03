package org.example.demo.pojo;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class HouseContract {
    String hash;        //合同的哈希码
    String _area;       //地区
    String _building;       //几栋
    String _num;            //几号
    Date time;            //收款日期信息
}
