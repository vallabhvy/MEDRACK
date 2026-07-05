// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

contract MedicalIPFS {

    struct Record {
        string cid;
        uint256 timestamp;
    }

    mapping(address => Record[]) public records;

    function storeCID(string memory _cid) public {
        records[msg.sender].push(
            Record(_cid, block.timestamp)
        );
    }

    function getCIDs(address user) public view returns (Record[] memory) {
        return records[user];
    }
}
