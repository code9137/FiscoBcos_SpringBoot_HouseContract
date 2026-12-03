package org.example.demo;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.apache.ibatis.annotations.Param;
import org.example.demo.mapper.HouseMapper;
import org.example.demo.mapper.LeaseMapper;
import org.example.demo.pojo.HouseContract;
import org.example.demo.pojo.LeaseContract;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.DynamicArray;
import org.web3j.abi.datatypes.Type;
import org.web3j.abi.datatypes.Utf8String;

import java.io.*;
import java.math.BigInteger;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import org.web3j.abi.FunctionReturnDecoder;

@RestController
public class Controller {
    @Autowired
    HouseMapper houseMapper;

    @Autowired
    LeaseMapper leaseMapper;



    static String url;                  //WeBASE的地址
    static String user_address;         //租客地址
    static String house_user_address;   //房东地址

    //合约地址与合约名未赋值
    static String CONTRACT_NAME;        //合约名
    static String CONTRACT_ADDRESS ;
    //这是合约ABI
    static  String CONTRACT_ABI;

    static{
        try {
            Properties properties = new Properties();
            File file = new File("./conf.properties");
            InputStreamReader reader = new InputStreamReader(new FileInputStream(file));
            properties.load(reader);

            //获取参数
            user_address = properties.getProperty("user_address");
            house_user_address = properties.getProperty("house_user_address");
            url = properties.getProperty("WeBase");

            //获取合约参数
            CONTRACT_NAME = properties.getProperty("CONTRACT_NAME");
            CONTRACT_ADDRESS = properties.getProperty("CONTRACT_ADDRESS");
            CONTRACT_ABI = properties.getProperty("CONTRACT_ABI");


        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     *  输出所有的已租聘的合同信息
     *
     * */
    @GetMapping("/show_all")
    public String show_all(){
        List<LeaseContract> leaseContracts = leaseMapper.show_all();
        String jsonStr = JSON.toJSONString(leaseContracts);
        return jsonStr;
    }
    
    /** ok
     *  房东与租客签合同
     *  @param
     *  json: 前端返回的:
     *          _tenant: 租客的账户地址,
     *
     *          _tenant_name: 租客的姓名,
     *          _landlord_name: 房东的姓名,
     *
     *          _rentAmount: 每月租金金额,
     *          _depositAmount: 押金,
     *          _leaseStartDate: 租聘开始时间(时间戳),
     *          _leaseEndDate: 租聘结束时间(时间戳),
     *          _gracePeriod: 宽限天数
     *          _terminationFee: 违约金
     *
     *          _area: 地区
     *          _building: 几栋
     *          _num: 几号
     *
     * @return 如果返回的是字符串"Success",为成功
     *                              "Warring"为失败
     *
     * 注意: 前端发送的时间应该为时间戳(秒级),因为 Solidity合约中时间戳为uint256类型
     * */
    @PostMapping("/AgreementSign")
    public String AgreementSign(
            @RequestBody JSONObject json
    ){


        //获取前端返回的参数
        String tenant = json.getString("_tenant");                  //租客地址
        Long _rentAmount = json.getLong("_rentAmount");          //每月租金金额
        Long _depositAmount = json.getLong("_depositAmount");    //押金
        Integer _gracePeriod = json.getInteger("_gracePeriod");        //宽限期
        Long _terminationFee = json.getLong("_terminationFee");     //违约金

        //房东与租客姓名
        String _landlord_name = json.getString("_landlord_name");       //房东
        String _tenant_name = json.getString("_tenant_name");           //租客

        //判断姓名不能会空
        if (_landlord_name.isEmpty() || _tenant_name.isEmpty())return "Warring";

        //房屋信息
        Long _leaseStartDate = json.getLong("_leaseStartDate");  //出租时间
        Long _leaseEndDate = json.getLong("_leaseEndDate");      //出租结束时间

        String _area = json.getString("_area");                 //地区
        String _building = json.getString("_building");         //几栋
        String _num = json.getString("_num");                   //几号
        //判断地方信息不能为空
        if (_area.isEmpty() || _building.isEmpty() || _num.isEmpty())return "Warring";

        //调用WeBASE中指定的合约
        JSONArray params = JSONArray.parseArray("[\""+tenant+"\","
                                                        +_rentAmount+","
                                                        +_depositAmount+","
                                                        +_gracePeriod+","
                                                        +_terminationFee+"]");
        JSONObject _jsonObj = new JSONObject();
        _jsonObj.put("contractName",CONTRACT_NAME);                         //合约名
        _jsonObj.put("contractAddress",CONTRACT_ADDRESS);                   //合约地址
        _jsonObj.put("contractAbi",JSONArray.parseArray(CONTRACT_ABI));     //指定合约的ABI,并转换为JSON数组格式
        _jsonObj.put("user",house_user_address);                            //应使用房东地址
        _jsonObj.put("funcName","agreementSign");                           //指定合约的方法名
        _jsonObj.put("funcParam",params);                                   //合约方法的参数

        //调用httpPost方法,进行访问WeBASE中的合约
        String responseStr = httpPost(_jsonObj.toJSONString());

        JSONObject responseJsonObj = JSON.parseObject(responseStr);
        String msg = responseJsonObj.getString("message");


        if (msg.equals("Success")){
            //获取签合同返回的哈希值
            String hash = responseJsonObj.getString("output");

            System.out.println("hash is "+hash);

            //交易完成后,将数据添加到数据库中
            leaseMapper.add(house_user_address,tenant,_landlord_name,_tenant_name,_rentAmount,_depositAmount,_gracePeriod,_leaseStartDate,_leaseEndDate,hash);


            //调用: 房东补充合同信息
            agreementReplanish(hash,_area,_building,_num,_leaseStartDate,_leaseEndDate);

            return "Success";
        }else{
            return "Warring";
        }

    }

    /**
     * ok
     *  补充签合同的信息,6个参数
     *
     * */
    public static void agreementReplanish(String agreementHash,String _area,String _building,String _num,Long _leaseStartDate,Long _leaseEndDate){
        //调用WeBASE中指定的合约
        JSONArray params = new JSONArray();
        //添加参数
        params.add(agreementHash);
        params.add(_area);
        params.add(_building);
        params.add(_num);
        params.add(_leaseStartDate);
        params.add(_leaseEndDate);


        JSONObject _jsonObj = new JSONObject();
        _jsonObj.put("contractName",CONTRACT_NAME);                         //合约名
        _jsonObj.put("contractAddress",CONTRACT_ADDRESS);                   //合约地址
        _jsonObj.put("contractAbi",JSONArray.parseArray(CONTRACT_ABI));     //指定合约的ABI,并转换为JSON数组格式
        _jsonObj.put("user",house_user_address);                            //应使用房东地址
        _jsonObj.put("funcName","agreementReplanish");                           //指定合约的方法名
        _jsonObj.put("funcParam",params);                                   //合约方法的参数

        //调用httpPost方法,进行访问WeBASE中的合约
        String responseStr = httpPost(_jsonObj.toJSONString());
        System.out.println("responseStr:" + responseStr);
    }


    /**  ok
     *  租客缴押金
     * @param json:
     *            agreementHash: 合同的哈希值。
     *            account: 金钱
     *
     * @return true: 缴押金成功,并且缴完费
     *         false: 缴押金,但是没有缴完
     *         The deposit had been submitted!: 表示已经交完费,不用再缴费了
     *         Warring: 错误
     * */

    @PostMapping("/depositPay")
    public String depositPay(
            @RequestBody JSONObject json
    ){

        //获取前端返回的参数
        String agreementHash = json.getString("agreementHash");      //签合同返回的参数
        Long account = json.getLong("account");                  //金钱


        //调用WeBASE中指定的合约
        JSONArray params = new JSONArray();
        params.add(agreementHash);
        params.add(account);


        JSONObject _jsonObj = new JSONObject();
        _jsonObj.put("contractName",CONTRACT_NAME);                         //合约名
        _jsonObj.put("contractAddress",CONTRACT_ADDRESS);                   //合约地址
        _jsonObj.put("contractAbi",JSONArray.parseArray(CONTRACT_ABI));     //指定合约的ABI,并转换为JSON数组格式
        _jsonObj.put("user",user_address);                                  //应使用租客地址
        _jsonObj.put("funcName","depositPay");                           //指定合约的方法名
        _jsonObj.put("funcParam",params);                                   //合约方法的参数

        //调用httpPost方法,进行访问WeBASE中的合约
        String responseStr = httpPost(_jsonObj.toJSONString());
        JSONObject responseJsonObj = JSON.parseObject(responseStr);
        String msg = responseJsonObj.getString("message");

        if(msg.equals("Success")){
            System.out.println("Success");
            String hexStr  = responseJsonObj.getString("output");
            //注意: 合约返回的boolean类型实际为 0x000000000000000000000.... 需要我们转换格式
            BigInteger boolValue = new BigInteger(hexStr.substring(2), 16);
            if( boolValue.equals(BigInteger.ONE)){
                //如果为true,应添加一个记录在数据库中()
                String json_arr = getHouse(agreementHash);
                if("Warring".equals(json_arr)){
                    houseMapper.add(agreementHash,"none","none","none",new Date());
                }else{
                    JSONArray arr = JSON.parseArray(json_arr);
                    String area = arr.getString(0);
                    String building = arr.getString(1);
                    String num = arr.getString(2);
                    houseMapper.add(agreementHash,area,building,num,new Date());
                }

                return "true";
            }else return "false";
        } else {
            return responseJsonObj.getString("message");
        }
    }

    /**
     * 房东终止合约(指定的地址必须是房东的)
     *
     * */
    @PostMapping("/landlordTerminate")
    public String landlordTerminate(
            @RequestBody JSONObject json
    ){
        //获取前端返回的参数
        int agreementHash = json.getIntValue("agreementHash");      //签合同返回的参数

        //调用WeBASE中指定的合约
        JSONArray params = JSONArray.parseArray("["+agreementHash+"]");

        JSONObject _jsonObj = new JSONObject();
        _jsonObj.put("contractName",CONTRACT_NAME);                         //合约名
        _jsonObj.put("contractAddress",CONTRACT_ADDRESS);                   //合约地址
        _jsonObj.put("contractAbi",JSONArray.parseArray(CONTRACT_ABI));     //指定合约的ABI,并转换为JSON数组格式
        _jsonObj.put("user",user_address);                                  //应使用房东地址
        _jsonObj.put("funcName","landlordTerminate");                       //指定合约的方法名
        _jsonObj.put("funcParam",params);                                   //合约方法的参数

        //调用httpPost方法,进行访问WeBASE中的合约
        String responseStr = httpPost(_jsonObj.toJSONString());
        JSONObject responseJsonObj = JSON.parseObject(responseStr);
        String msg = responseJsonObj.getString("message");

        if(msg.equals("Success"))
            return "Success";
        else return "Warring";
    }

    /**
     * 租客终止合约
     *  注意: - 房东终止合约 和 租客终止合约 是不能同时进行的
     *       - 因为 Solidity题目原因,所以有两个终止合同方法
     *       - 建议使用 房东终止合约
     * */
    @GetMapping("/tenantTerminate")
    public String tenantTerminate(
            @Param("agreementHash")
            String agreementHash
    ){
        //获取前端返回的参数

        //调用WeBASE中指定的合约
        JSONArray params = JSONArray.parseArray("["+agreementHash+"]");

        JSONObject _jsonObj = new JSONObject();
        _jsonObj.put("contractName",CONTRACT_NAME);                         //合约名
        _jsonObj.put("contractAddress",CONTRACT_ADDRESS);                   //合约地址
        _jsonObj.put("contractAbi",JSONArray.parseArray(CONTRACT_ABI));     //指定合约的ABI,并转换为JSON数组格式
        _jsonObj.put("user",user_address);                                  //应使用房东地址
        _jsonObj.put("funcName","tenantTerminate");                       //指定合约的方法名
        _jsonObj.put("funcParam",params);                                   //合约方法的参数

        //调用httpPost方法,进行访问WeBASE中的合约
        String responseStr = httpPost(_jsonObj.toJSONString());
        JSONObject responseJsonObj = JSON.parseObject(responseStr);
        String msg = responseJsonObj.getString("message");

        if(msg.equals("Success"))
            return "Success";
        else return "Warring";
    }

    /**     ok
     *     房东/租客查询缴纳押金情况
     * @param agreementHash 该合同的哈希值
     * @return
     *          - JSON数组: [应缴费,实际已缴费,合同哈希值,租客的账户地址]
     *          - 如果为 :Error 表示查询失败
     * */
    @GetMapping("/landlordSearchdeposit")
    public String landlordSearchdeposit(
            @Param("agreementHash")
            String agreementHash
    ){

        //调用WeBASE中指定的合约
        JSONArray params = JSONArray.parseArray("[\""+agreementHash+"\"]");

        JSONObject _jsonObj = new JSONObject();
        _jsonObj.put("contractName",CONTRACT_NAME);                         //合约名
        _jsonObj.put("contractAddress",CONTRACT_ADDRESS);                   //合约地址
        _jsonObj.put("contractAbi",JSONArray.parseArray(CONTRACT_ABI));     //指定合约的ABI,并转换为JSON数组格式
        _jsonObj.put("user",user_address);                                  //房东与租客地址
        _jsonObj.put("funcName","landlordSearchdeposit");                       //指定合约的方法名
        _jsonObj.put("funcParam",params);                                   //合约方法的参数

        try {
            //调用httpPost方法,进行访问WeBASE中的合约
            String responseStr = httpPost(_jsonObj.toJSONString());
            JSONArray objects = JSON.parseArray(responseStr);
            String jsonArray = objects.getString(0);

            //输出
            return jsonArray;
        } catch (Exception e) {
            return "Error";
        }
    }






    /**
     * 押金收条查询接口 API,只有押金清缴完后才能使用
     * @param agreementHash 合同的哈希码
     * @return JSON格式: tenant_name租房人、area房屋位置、building楼,num号、depositAmount押金金额、landlord收款人、format收款日期信息
     *         如果返回: "message":"Error" 表示查询失败(不存在该合同/押金没有缴清)
     * */
    @GetMapping("/yajin")
    public String yajin(
        @RequestParam("agreementHash")
            String agreementHash
    ){
        HouseContract show = houseMapper.show(agreementHash);
        LeaseContract leaseContract = leaseMapper.show_one(agreementHash);

        //返回给前端的JSON
        JSONObject json = new JSONObject();


        //判断是否为空
        if(show == null || leaseContract == null) {
            json.put("message","Error");
            return json.toJSONString();
        }



        String tenant_name = leaseContract.getTenant_name();  //租客的名字
        String area = show.get_area();              //位置
        String building = show.get_building();      //几栋
        String num = show.get_num();                // 几号
        int depositAmount = leaseContract.getDeposit_amount();  //押金
        String landlord_name = leaseContract.getLandlord_name()  ;    //收款的名字(房东)

        //获取收款信息,并转换为字符串
        Date time = show.getTime();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy/MM/dd_hh:mm:ss");
        String format = simpleDateFormat.format(time);//收款日期 (格式: 年/月/日_时:分:秒)

        json.put("tenant_name",tenant_name);
        json.put("area",area);
        json.put("building",building);
        json.put("num",num);
        json.put("depositAmount",depositAmount);
        json.put("landlord",landlord_name);
        json.put("time",format);


        return json.toJSONString();
    }


    /**
     * 获取租住房屋的信息
     * @param agreementHash 合同的哈希值
     * @return json数组: [地点,几区,几号]
     * */
    @GetMapping("/get_HousePosition")
    public String get_HousePosition(
            @Param("agreementHash")
            String agreementHash
    ){

        //调用WeBASE中指定的合约
        JSONArray params = JSONArray.parseArray("[\""+agreementHash+"\"]");

        JSONObject _jsonObj = new JSONObject();
        _jsonObj.put("contractName",CONTRACT_NAME);                         //合约名
        _jsonObj.put("contractAddress",CONTRACT_ADDRESS);                   //合约地址
        _jsonObj.put("contractAbi",JSONArray.parseArray(CONTRACT_ABI));     //指定合约的ABI,并转换为JSON数组格式
        _jsonObj.put("user",house_user_address);                                  //房东与租客地址
        _jsonObj.put("funcName","get_HousePosition");                       //指定合约的方法名
        _jsonObj.put("funcParam",params);                                   //合约方法的参数

        //访问WeBase合约的方法
        String responseStr = httpPost(_jsonObj.toJSONString());
        try {
            JSONArray rootObj = JSON.parseArray(responseStr);
            //问题: 返回的值的ABI编码,需要将其解码
            return rootObj.getString(0);
        }catch (Exception e){
//            JSONObject jsonObject = JSONObject.parseObject(responseStr);
//
//            return jsonObject.getString("errorMessage");
            return "Warring";
        }

    }

//静态的获取房屋信息
    public static String getHouse(String agreementHash){

        //调用WeBASE中指定的合约
        JSONArray params = JSONArray.parseArray("[\""+agreementHash+"\"]");

        JSONObject _jsonObj = new JSONObject();
        _jsonObj.put("contractName",CONTRACT_NAME);                         //合约名
        _jsonObj.put("contractAddress",CONTRACT_ADDRESS);                   //合约地址
        _jsonObj.put("contractAbi",JSONArray.parseArray(CONTRACT_ABI));     //指定合约的ABI,并转换为JSON数组格式
        _jsonObj.put("user",house_user_address);                                  //房东与租客地址
        _jsonObj.put("funcName","get_HousePosition");                       //指定合约的方法名
        _jsonObj.put("funcParam",params);                                   //合约方法的参数

        //访问WeBase合约的方法
        String responseStr = httpPost(_jsonObj.toJSONString());
        try {
            JSONArray rootObj = JSON.parseArray(responseStr);
            //问题: 返回的值的ABI编码,需要将其解码
            return rootObj.getString(0);
        }catch (Exception e){
            return "Warring";
        }
    }

/**
 * get_AgreementAmount
 * 获取租金与押金信息
 * @param agreementHash 合同的哈希值
 * @return json数组: [租金,押金金额]
 * */
    @GetMapping("/get_AgreementAmount")
    public String get_AgreementAmount(
            @Param("agreementHash")String agreementHash
    ){

        //调用WeBASE中指定的合约
        JSONArray params = JSONArray.parseArray("[\""+agreementHash+"\"]");

        JSONObject _jsonObj = new JSONObject();
        _jsonObj.put("contractName",CONTRACT_NAME);                         //合约名
        _jsonObj.put("contractAddress",CONTRACT_ADDRESS);                   //合约地址
        _jsonObj.put("contractAbi",JSONArray.parseArray(CONTRACT_ABI));     //指定合约的ABI,并转换为JSON数组格式
        _jsonObj.put("user",house_user_address);                                  //房东与租客地址
        _jsonObj.put("funcName","get_AgreementAmount");                       //指定合约的方法名
        _jsonObj.put("funcParam",params);                                   //合约方法的参数

        //访问WeBase合约的方法
        String responseStr = httpPost(_jsonObj.toJSONString());
        JSONArray rootObj = JSON.parseArray(responseStr);


        return rootObj.toJSONString();
    }







    //MyTest
    @GetMapping("/tt")
    public String tt(){
//
        JSONObject _jsonObj = new JSONObject();
        _jsonObj.put("contractName","arrTest");                         //合约名
        _jsonObj.put("contractAddress","0x5c7fb3561b536c20f71ebfaf87a9fda13b69eb82");                   //合约地址
        _jsonObj.put("contractAbi",JSONArray.parseArray("[{\"constant\":true,\"inputs\":[],\"name\":\"getArr\",\"outputs\":[{\"name\":\"\",\"type\":\"string[3]\"}],\"payable\":false,\"stateMutability\":\"view\",\"type\":\"function\"}]"));     //指定合约的ABI,并转换为JSON数组格式
        _jsonObj.put("user",house_user_address);                                  //房东与租客地址
        _jsonObj.put("funcName","getArr");                       //指定合约的方法名

        String s = httpPost(_jsonObj.toJSONString());
        return s;
    }




    //用于访问WeBASE中的合约
    /**
     *
     * 对区块链发送 post 请求
     * @param jsonStr Form表单json字符串
     * @return 请求结果
     */
    private static String httpPost(String jsonStr) {
        // 创建httpClient
        CloseableHttpClient httpClient = HttpClients.createDefault();
        // 创建post请求方式实例
        HttpPost httpPost = new HttpPost(url);
        // 设置请求头 发送的是json数据格式
        httpPost.setHeader("Content-type", "application/json;charset=utf-8");
        // 设置参数---设置消息实体 也就是携带的数据
        StringEntity entity = new StringEntity(jsonStr, Charset.forName("UTF-8"));
        // 设置编码格式
        entity.setContentEncoding("UTF-8");
        // 发送Json格式的数据请求
        entity.setContentType("application/json");
        // 把请求消息实体塞进去
        httpPost.setEntity(entity);
        // 执行http的post请求
        CloseableHttpResponse httpResponse;
        String result = null;
        try {
            httpResponse = httpClient.execute(httpPost);
            result = EntityUtils.toString(httpResponse.getEntity(), "UTF-8");
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("httpPost Warring!");
        }
        System.out.println(result);
        return result;
    }
}
