pragma solidity ^0.4.25;

contract Landlord {
    mapping(address => bool) landlords;
    
    constructor(address account) public {
        add(account);
    }
    
    modifier onlyLandlord(address sender) {
        require(has(sender), "ProducerRole: caller does not have the Producer role");
        _;
    }
    
    function add(address account) internal {
        require(!has(account), "Roles: account already has role");
        //查看这个地址是否在档案管理员数组里，若已存在，则直接回滚
        landlords[account] = true;
    }

    function remove(address account) internal {
        require(has(account), "Roles: account does not have role");
        //查看这个地址是否在档案管理员数组里，若不存在，则直接回滚
        landlords[account] = false;
    }

    function has(address account) internal view returns (bool) {
        require(account != address(0), "Roles: account is the zero address");
        //查看传入的地址是否在管理员档案，若是则返回true
        return landlords[account];
    }
}