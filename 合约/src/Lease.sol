pragma solidity >=0.4.22 <0.7.0;
pragma experimental ABIEncoderV2;
import "./Agreement.sol";
import "./Landlord.sol";
import "./Rental.sol";

contract Lease is Landlord{
    //存放多个合同的键值对，合同信息的哈希作为索引
    mapping(bytes32 => address) public agreements;
    
    //记录每个合同状态的键值对，合同信息的哈希作为索引
    mapping(bytes32 => address) public agreementStatus;
    
    //记录每个合同租客缴纳的押金数额
    mapping(bytes32 => uint256) public deposits;
    
    //查询押金缴纳的返回值
    struct SearchResult {
        uint256 target;
        uint256 current;
        address landlord;
        address tenant;
    }
    
    constructor (address landlord) public Landlord(landlord) {}
    
    //房东签合同(房东地址，租客地址，租金，押金，宽限期，违约金)
    function agreementSign(address _tenant,uint _rentAmount,uint256 _depositAmount,uint256 _gracePeriod,uint256 _terminationFee) public onlyLandlord(msg.sender) returns(bytes32) {
        require(_tenant != address(0), "Invalid tenant address");
        require(_tenant != msg.sender, "Landlord cannot be tenant");
        require(_rentAmount > 0, "Rent amount must be positive");
        require(_depositAmount > 0, "Deposit amount must be positive");
        require(_gracePeriod > 0,"gracePeriod can not less than 0");
        
        //计算合同哈希
        bytes32 agreementHash = keccak256(abi.encodePacked(msg.sender,_tenant,_rentAmount,_depositAmount,block.timestamp));
        
        // 检查合同是否已存在
        require(agreements[agreementHash] == address(0), "Agreement already exists");
        
        //创建合同
        Agreement tempAgreement =new Agreement(msg.sender,_tenant,_rentAmount,_depositAmount);
        agreements[agreementHash] = address(tempAgreement);
        
        //创建合同状态
        Rental tempRental = new Rental(_gracePeriod,_terminationFee);
        agreementStatus[agreementHash] = address(tempRental);
        
        //返回交易的哈希
        return agreementHash;
    }
    
    //房东补充合同信息(地址，时间)
    function agreementReplanish(bytes32 agreementHash,string memory _area,string memory _building,string memory _num,uint256 _leaseStartDate,uint256 _leaseEndDate) public onlyLandlord(msg.sender) returns(bool) {
        require(_leaseStartDate < _leaseEndDate, "Invalid lease dates");
        address addr=agreements[agreementHash];
        require(addr != address(0),"This agreement os not exist !");
        Agreement agreement = Agreement(addr);
        
        // 计算租赁期限（日）
        uint256 _leaseDuration = (_leaseEndDate - _leaseStartDate) / 1 days;
        
        //补充位置信息
        agreement.Set_position(_area,_building,_num);
        //补充时间信息
        agreement.Set_Time(_leaseStartDate,_leaseEndDate,_leaseDuration);
        return true;
    } 
    
    //租客缴押金
    function depositPay(bytes32 agreementHash,uint256 account) public returns(bool) {
        address addr = agreements[agreementHash];
        Agreement agreement = Agreement(addr);
        require(agreement.tenant() == msg.sender,"only tenant can pay the deposit!");
        require(deposits[agreementHash] < agreement.depositAmount(),"The deposit had been submitted!");
        deposits[agreementHash] += account;
        if(deposits[agreementHash] < agreement.depositAmount()){
            return false;
        }else{
            return true;
        }
    }
    
    //房东终止合约
    function landlordTerminate(bytes32 agreementHash) public onlyLandlord(msg.sender) {
        address addr = agreementStatus[agreementHash];
        require(addr != address(0),"This agreement is not exist!");
        Rental status = Rental(addr);
        require(!status.tenantTerminated(),"This agreement is invalid!");
        status.SetcontractActive(false);
        //不涉及实际eth转账，只执行状态转变
        status.SetlandlordTerminated(true);
        status.SetsecurityReturned(true);
    }
    
    //租客终止合约
    function tenantTerminate(bytes32 agreementHash) public {
        address addr = agreementStatus[agreementHash];
        require(addr != address(0),"This agreement is not exist!");
        require(Agreement(agreements[agreementHash]).tenant() == msg.sender,"only tenant can use this function!");
        Rental status = Rental(addr);
        require(!status.landlordTerminated(),"This agreement is invalid!");
        status.SetcontractActive(false);
        //不涉及实际eth转账，只执行状态转变
        status.SettenantTerminated(true);
        status.SetsecurityReturned(true);
    }
    
    //房东/租客查询缴纳押金情况
    function landlordSearchdeposit(bytes32 agreementHash) public view returns(SearchResult memory) {
        address addr = agreements[agreementHash];
        require(addr != address(0),"This agreement is not exist !");
        Agreement agreement = Agreement(addr);
        
        // 获取值
        uint256 targetDeposit = agreement.depositAmount();
        uint256 currentDeposit = deposits[agreementHash];
        address landlordAddr = agreement.landlord();
        address tenantAddr = agreement.tenant();
    
        // 创建并返回结构体
        SearchResult memory result = SearchResult({
            target: targetDeposit,
            current: currentDeposit,
            landlord: landlordAddr,
            tenant: tenantAddr
        });
    
        return result;
    }
    
    //获取合同租赁房屋信息
    function get_HousePosition(bytes32 agreementHash) public view  returns(string[3] memory  position) {
        address addr = agreements[agreementHash];
        require(addr != address(0),"This agreement is not exist !");
        Agreement agreement = Agreement(addr);

        position[0] = agreement.lease_area();
        position[1] = agreement.lease_building();
        position[2] = agreement.lease_number();
        
        return position;
    }
    
    //获取合同租金押金信息
    function get_AgreementAmount(bytes32 agreementHash) public view returns(uint256[2] memory amount) {
        address addr = agreements[agreementHash];
        require(addr != address(0),"This agreement is not exist !");
        Agreement agreement = Agreement(addr);

        amount[0] = agreement.rentAmount();
        amount[1] = agreement.depositAmount();
        
        return amount;
    }
}