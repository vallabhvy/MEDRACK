//package org.example.blockchain;
//
//import org.web3j.tx.gas.ContractGasProvider;
//
//import java.math.BigInteger;
//
//public class CustomGasProvider implements ContractGasProvider {
//
//    private final BigInteger gasLimit;
//    private final BigInteger maxFeePerGas;
//    private final BigInteger maxPriorityFeePerGas;
//
//    public CustomGasProvider(BigInteger maxPriorityFeePerGas, BigInteger maxFeePerGas, BigInteger gasLimit) {
//        this.maxPriorityFeePerGas = maxPriorityFeePerGas;
//        this.maxFeePerGas = maxFeePerGas;
//        this.gasLimit = gasLimit;
//    }
//
//    @Override
//    public BigInteger getGasPrice(String contractFunc) {
//        // Legacy GAS PRICE not used. Return maxFeePerGas for compatibility.
//        return maxFeePerGas;
//    }
//
//    @Override
//    public BigInteger getGasPrice() {
//        return maxFeePerGas;
//    }
//
//    @Override
//    public BigInteger getGasLimit(String contractFunc) {
//        return gasLimit;
//    }
//
//    @Override
//    public BigInteger getGasLimit() {
//        return gasLimit;
//    }
//}
