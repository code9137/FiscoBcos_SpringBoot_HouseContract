package org.example.demo;

import org.example.demo.mapper.HouseMapper;
import org.example.demo.mapper.LeaseMapper;
import org.example.demo.pojo.HouseContract;
import org.example.demo.pojo.LeaseContract;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

@SpringBootTest
class DemoApplicationTests {

    @Test
    void contextLoads() {
    }


    @Autowired
    LeaseMapper leaseMapper;
    @Test
    void addMpp(){
        leaseMapper.add("0x1231","0x423", "叮咚鸡","大狗叫",123L,321L,3,123L,321L,"56567");
    }

    @Test
    void show(){    //获取指定租客账户的合同哈希
        List<LeaseContract> show = leaseMapper.show("0x423");
        Iterator<LeaseContract> iterator = show.iterator();
        while(iterator.hasNext()){
            LeaseContract next = iterator.next();
            System.out.println(next.getHash());
        }

    }


    @Test
    void aa(){
        Date date = new Date();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        System.out.println(simpleDateFormat.format(date));
        System.out.println(date);
    }

    @Autowired
    HouseMapper houseMapper;
    @Test
    void addd(){
        HouseContract show = houseMapper.show("56567");
        if(show == null) System.out.println("this is null");
        else
            System.out.println(show.getHash());
    }

}
