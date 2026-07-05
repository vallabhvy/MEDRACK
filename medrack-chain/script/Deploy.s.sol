// SPDX-License-Identifier: MIT
pragma solidity ^0.8.20;

import "forge-std/Script.sol";
import "../src/MedicalIPFS.sol";

contract Deploy is Script {
    function run() external {
        vm.startBroadcast();

        MedicalIPFS contractInstance = new MedicalIPFS();

        vm.stopBroadcast();
    }
}
