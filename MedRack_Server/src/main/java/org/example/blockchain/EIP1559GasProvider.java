//package org.example.blockchain;
//
//import org.web3j.tx.gas.ContractGasProvider;
//import java.math.BigInteger;
//
//public class EIP1559GasProvider implements ContractGasProvider {
//
//    private final BigInteger gasLimit;
//    private final BigInteger maxPriorityFeePerGas;
//    private final BigInteger maxFeePerGas;
////
//    public EIP1559GasProvider(BigInteger gasLimit, BigInteger maxPriorityFeePerGas, BigInteger maxFeePerGas) {
//        this.gasLimit = gasLimit;
//        this.maxPriorityFeePerGas = maxPriorityFeePerGas;
//        this.maxFeePerGas = maxFeePerGas;
//    }
//
//    @Override
//    public BigInteger getGasPrice(String contractFunc) {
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
