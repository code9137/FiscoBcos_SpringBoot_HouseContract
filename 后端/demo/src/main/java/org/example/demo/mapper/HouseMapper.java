package org.example.demo.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.demo.pojo.HouseContract;

import java.util.Date;

@Mapper
public interface HouseMapper {
    //添加
    @Insert("insert into house_contract (hash, _area, _building, _num, time) values (#{hash},#{_area},#{_building},#{_num},#{time});")
    void add(
            @Param("hash")String hash,
            @Param("_area")String _area,
            @Param("_building")String _building,
            @Param("_num")String _num,
            @Param("time") Date time
    );

    //查询指定的合同
    @Select("select * from house_contract where hash = #{hash};")
    HouseContract show(
            @Param("hash")String hash
    );
}
