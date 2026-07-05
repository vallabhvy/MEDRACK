package org.example.service;

import org.web3j.abi.datatypes.DynamicStruct;
import org.web3j.abi.datatypes.Utf8String;
import org.web3j.abi.datatypes.generated.Uint256;

public  class RecordStruct extends DynamicStruct {
    public Utf8String cid;
    public Uint256 timestamp;

    public RecordStruct(Utf8String cid, Uint256 timestamp) {
        super(cid, timestamp);
        this.cid = cid;
        this.timestamp = timestamp;
    }
}
