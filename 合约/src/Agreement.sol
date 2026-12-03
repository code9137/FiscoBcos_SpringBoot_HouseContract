pragma solidity ^0.4.25;
contract Agreement {
    address public landlord;//房东地址
    address public tenant;//租客地址
    uint256 public rentAmount=3000;//每月租金金额(默认3000)
    uint256 public depositAmount=3000;//押金金额（默认3000）
    uint8 public rentDueDate=16;//租金到期日
    uint256 public leaseStartDate;//租赁开始时间
    uint256 public leaseEndDate;//租赁结束时间
    uint256 public leaseDuration;//租赁期限
    string public lease_area;//租赁区域
    string public lease_building;//租赁楼栋
    string public lease_number;//租赁房号
    
    constructor(address _landlord,address _tenant,uint _rentAmount,uint256 _depositAmount) {
        landlord=_landlord;
        tenant=_tenant;
        rentAmount=_rentAmount;
        depositAmount=_depositAmount;
    }
    
    function Set_position(string memory _area,string memory _building,string memory _num) public {
        lease_area = _area;
        lease_building = _building;
        lease_number = _num;
    }
    
    function Set_Time(uint256 _leaseStartDate,uint256 _leaseEndDate,uint256 _leaseDuration) public {
        leaseStartDate = _leaseStartDate;
        leaseEndDate = _leaseEndDate;
        leaseDuration = _leaseDuration;
    }
    
}