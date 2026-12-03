package org.example.demo.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.demo.pojo.LeaseContract;

import java.util.List;

//这是合约数据库的增删查改

@Mapper
public interface LeaseMapper {
    //查看所有的哈希码
    @Select("select hash from house_leasing_contract")
    List<LeaseContract> show_hash();

    //指定的哈希码
    @Select("select * from house_leasing_contract where tenant = #{tenant}")
    List<LeaseContract> show(
            @Param("tenant")String tenant
    );
    
    //添加参数
    @Insert("INSERT INTO house_leasing_contract " +
            "(landlord, tenant, landlord_name, tenant_name, monthly_rent, deposit_amount, rent_due_date, lease_start_date, lease_end_date, hash) " +
            "VALUES " +
            "(#{landlord}, #{tenant}, #{_landlord_name}, #{_tenant_name}, #{monthly_rent}, #{deposit_amount}, #{rent_due_date}, #{lease_start_date}, #{lease_end_date}, #{hash});")
    void add(
            @Param("landlord") String landlord,          // 房东地址（字符串，42位）
            @Param("tenant") String tenant,              // 租客地址（字符串，42位）
            @Param("_landlord_name")String _landlord_name,
            @Param("_tenant_name")String _tenant_name,

            @Param("monthly_rent") Long monthly_rent,    // 每月租金（BIGINT，适配区块链大额）
            @Param("deposit_amount") Long deposit_amount,// 押金金额（BIGINT）
            @Param("rent_due_date") Integer rent_due_date,// 租金到期日（天数，INT）
            @Param("lease_start_date") Long lease_start_date, // 开始时间戳（BIGINT）
            @Param("lease_end_date") Long lease_end_date,     // 结束时间戳（BIGINT）
            @Param("hash") String hash                   // 合同哈希（字符串，66位）
    );

    //找到指定hash的字段
    @Select("select * from house_leasing_contract where hash = #{hash};")
    LeaseContract show_one(
            @Param("hash")String hash
    );

    //所有的数据
    @Select("select * from house_leasing_contract;")
    List<LeaseContract> show_all();
}
