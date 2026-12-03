pragma solidity ^0.4.25;
contract Rental {
    uint256 public gracePeriod;//宽限期
    uint256 public terminationFee;//终止合同费用
    bool public contractActive;//合约是否有效
    bool public landlordTerminated;//房东是否终止合同
    bool public tenantTerminated;//租客是否终止合同
    bool public tenantDefaulted;//租客是否违约
    bool public securityReturned;//押金是否已退还
    
    constructor (uint256 _gracePeriod,uint256 _terminationFee) {
        gracePeriod=_gracePeriod;
        terminationFee=_terminationFee;
        contractActive=true;
        landlordTerminated=false;
        tenantTerminated=false;
        tenantDefaulted=false;
        securityReturned=false;
    }
    
    function SetcontractActive(bool _status) public {
        contractActive=_status;
    }
    
    function SetlandlordTerminated(bool _status) public {
        landlordTerminated = _status;
    }
    
    function SettenantTerminated(bool _status) public {
        tenantTerminated = _status;
    }
    
    function SetsecurityReturned(bool _status) public {
        securityReturned = _status;
    }
}