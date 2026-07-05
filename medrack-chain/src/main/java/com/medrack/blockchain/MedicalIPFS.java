package com.medrack.blockchain;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.DynamicArray;
import org.web3j.abi.datatypes.DynamicStruct;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.Type;
import org.web3j.abi.datatypes.Utf8String;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.RemoteCall;
import org.web3j.protocol.core.RemoteFunctionCall;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.tuples.generated.Tuple2;
import org.web3j.tx.Contract;
import org.web3j.tx.TransactionManager;
import org.web3j.tx.gas.ContractGasProvider;

/**
 * <p>Auto generated code.
 * <p><strong>Do not modify!</strong>
 * <p>Please use the <a href="https://docs.web3j.io/command_line.html">web3j command line tools</a>,
 * or the org.web3j.codegen.SolidityFunctionWrapperGenerator in the 
 * <a href="https://github.com/LFDT-web3j/web3j/tree/main/codegen">codegen module</a> to update.
 *
 * <p>Generated with web3j version 1.7.0.
 */
@SuppressWarnings("rawtypes")
public class MedicalIPFS extends Contract {
    public static final String BINARY = "6080604052348015600e575f5ffd5b50610adf8061001c5f395ff3fe608060405234801561000f575f5ffd5b506004361061003f575f3560e01c80636367da9c1461004357806382a6c0ac14610073578063ccfdd32b146100a4575b5f5ffd5b61005d600480360381019061005891906103b5565b6100c0565b60405161006a919061055d565b60405180910390f35b61008d600480360381019061008891906105a7565b6101f1565b60405161009b92919061063c565b60405180910390f35b6100be60048036038101906100b99190610796565b6102b0565b005b60605f5f8373ffffffffffffffffffffffffffffffffffffffff1673ffffffffffffffffffffffffffffffffffffffff1681526020019081526020015f20805480602002602001604051908101604052809291908181526020015f905b828210156101e6578382905f5260205f2090600202016040518060400160405290815f8201805461014d9061080a565b80601f01602080910402602001604051908101604052809291908181526020018280546101799061080a565b80156101c45780601f1061019b576101008083540402835291602001916101c4565b820191905f5260205f20905b8154815290600101906020018083116101a757829003601f168201915b505050505081526020016001820154815250508152602001906001019061011d565b505050509050919050565b5f602052815f5260405f208181548110610209575f80fd5b905f5260205f2090600202015f9150915050805f0180546102299061080a565b80601f01602080910402602001604051908101604052809291908181526020018280546102559061080a565b80156102a05780601f10610277576101008083540402835291602001916102a0565b820191905f5260205f20905b81548152906001019060200180831161028357829003601f168201915b5050505050908060010154905082565b5f5f3373ffffffffffffffffffffffffffffffffffffffff1673ffffffffffffffffffffffffffffffffffffffff1681526020019081526020015f20604051806040016040528083815260200142815250908060018154018082558091505060019003905f5260205f2090600202015f909190919091505f820151815f01908161033a91906109da565b5060208201518160010155505050565b5f604051905090565b5f5ffd5b5f5ffd5b5f73ffffffffffffffffffffffffffffffffffffffff82169050919050565b5f6103848261035b565b9050919050565b6103948161037a565b811461039e575f5ffd5b50565b5f813590506103af8161038b565b92915050565b5f602082840312156103ca576103c9610353565b5b5f6103d7848285016103a1565b91505092915050565b5f81519050919050565b5f82825260208201905092915050565b5f819050602082019050919050565b5f81519050919050565b5f82825260208201905092915050565b8281835e5f83830152505050565b5f601f19601f8301169050919050565b5f61044b82610409565b6104558185610413565b9350610465818560208601610423565b61046e81610431565b840191505092915050565b5f819050919050565b61048b81610479565b82525050565b5f604083015f8301518482035f8601526104ab8282610441565b91505060208301516104c06020860182610482565b508091505092915050565b5f6104d68383610491565b905092915050565b5f602082019050919050565b5f6104f4826103e0565b6104fe81856103ea565b935083602082028501610510856103fa565b805f5b8581101561054b578484038952815161052c85826104cb565b9450610537836104de565b925060208a01995050600181019050610513565b50829750879550505050505092915050565b5f6020820190508181035f83015261057581846104ea565b905092915050565b61058681610479565b8114610590575f5ffd5b50565b5f813590506105a18161057d565b92915050565b5f5f604083850312156105bd576105bc610353565b5b5f6105ca858286016103a1565b92505060206105db85828601610593565b9150509250929050565b5f82825260208201905092915050565b5f6105ff82610409565b61060981856105e5565b9350610619818560208601610423565b61062281610431565b840191505092915050565b61063681610479565b82525050565b5f6040820190508181035f83015261065481856105f5565b9050610663602083018461062d565b9392505050565b5f5ffd5b5f5ffd5b7f4e487b71000000000000000000000000000000000000000000000000000000005f52604160045260245ffd5b6106a882610431565b810181811067ffffffffffffffff821117156106c7576106c6610672565b5b80604052505050565b5f6106d961034a565b90506106e5828261069f565b919050565b5f67ffffffffffffffff82111561070457610703610672565b5b61070d82610431565b9050602081019050919050565b828183375f83830152505050565b5f61073a610735846106ea565b6106d0565b9050828152602081018484840111156107565761075561066e565b5b61076184828561071a565b509392505050565b5f82601f83011261077d5761077c61066a565b5b813561078d848260208601610728565b91505092915050565b5f602082840312156107ab576107aa610353565b5b5f82013567ffffffffffffffff8111156107c8576107c7610357565b5b6107d484828501610769565b91505092915050565b7f4e487b71000000000000000000000000000000000000000000000000000000005f52602260045260245ffd5b5f600282049050600182168061082157607f821691505b602082108103610834576108336107dd565b5b50919050565b5f819050815f5260205f209050919050565b5f6020601f8301049050919050565b5f82821b905092915050565b5f600883026108967fffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffff8261085b565b6108a0868361085b565b95508019841693508086168417925050509392505050565b5f819050919050565b5f6108db6108d66108d184610479565b6108b8565b610479565b9050919050565b5f819050919050565b6108f4836108c15665\r\n";

    private static String librariesLinkedBinary;

    public static final String FUNC_GETCIDS = "getCIDs";

    public static final String FUNC_RECORDS = "records";

    public static final String FUNC_STORECID = "storeCID";

    @Deprecated
    protected MedicalIPFS(String contractAddress, Web3j web3j, Credentials credentials,
            BigInteger gasPrice, BigInteger gasLimit) {
        super(BINARY, contractAddress, web3j, credentials, gasPrice, gasLimit);
    }

    protected MedicalIPFS(String contractAddress, Web3j web3j, Credentials credentials,
            ContractGasProvider contractGasProvider) {
        super(BINARY, contractAddress, web3j, credentials, contractGasProvider);
    }

    @Deprecated
    protected MedicalIPFS(String contractAddress, Web3j web3j,
            TransactionManager transactionManager, BigInteger gasPrice, BigInteger gasLimit) {
        super(BINARY, contractAddress, web3j, transactionManager, gasPrice, gasLimit);
    }

    protected MedicalIPFS(String contractAddress, Web3j web3j,
            TransactionManager transactionManager, ContractGasProvider contractGasProvider) {
        super(BINARY, contractAddress, web3j, transactionManager, contractGasProvider);
    }

    public RemoteFunctionCall<List> getCIDs(String user) {
        final Function function = new Function(FUNC_GETCIDS, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.Address(160, user)), 
                Arrays.<TypeReference<?>>asList(new TypeReference<DynamicArray<Record>>() {}));
        return new RemoteFunctionCall<List>(function,
                new Callable<List>() {
                    @Override
                    @SuppressWarnings("unchecked")
                    public List call() throws Exception {
                        List<Type> result = (List<Type>) executeCallSingleValueReturn(function, List.class);
                        return convertToNative(result);
                    }
                });
    }

    public RemoteFunctionCall<Tuple2<String, BigInteger>> records(String param0,
            BigInteger param1) {
        final Function function = new Function(FUNC_RECORDS, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.Address(160, param0), 
                new org.web3j.abi.datatypes.generated.Uint256(param1)), 
                Arrays.<TypeReference<?>>asList(new TypeReference<Utf8String>() {}, new TypeReference<Uint256>() {}));
        return new RemoteFunctionCall<Tuple2<String, BigInteger>>(function,
                new Callable<Tuple2<String, BigInteger>>() {
                    @Override
                    public Tuple2<String, BigInteger> call() throws Exception {
                        List<Type> results = executeCallMultipleValueReturn(function);
                        return new Tuple2<String, BigInteger>(
                                (String) results.get(0).getValue(), 
                                (BigInteger) results.get(1).getValue());
                    }
                });
    }

    public RemoteFunctionCall<TransactionReceipt> storeCID(String _cid) {
        final Function function = new Function(
                FUNC_STORECID, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.Utf8String(_cid)), 
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function);
    }

    @Deprecated
    public static MedicalIPFS load(String contractAddress, Web3j web3j, Credentials credentials,
            BigInteger gasPrice, BigInteger gasLimit) {
        return new MedicalIPFS(contractAddress, web3j, credentials, gasPrice, gasLimit);
    }

    @Deprecated
    public static MedicalIPFS load(String contractAddress, Web3j web3j,
            TransactionManager transactionManager, BigInteger gasPrice, BigInteger gasLimit) {
        return new MedicalIPFS(contractAddress, web3j, transactionManager, gasPrice, gasLimit);
    }

    public static MedicalIPFS load(String contractAddress, Web3j web3j, Credentials credentials,
            ContractGasProvider contractGasProvider) {
        return new MedicalIPFS(contractAddress, web3j, credentials, contractGasProvider);
    }

    public static MedicalIPFS load(String contractAddress, Web3j web3j,
            TransactionManager transactionManager, ContractGasProvider contractGasProvider) {
        return new MedicalIPFS(contractAddress, web3j, transactionManager, contractGasProvider);
    }

    public static RemoteCall<MedicalIPFS> deploy(Web3j web3j, Credentials credentials,
            ContractGasProvider contractGasProvider) {
        return deployRemoteCall(MedicalIPFS.class, web3j, credentials, contractGasProvider, getDeploymentBinary(), "");
    }

    @Deprecated
    public static RemoteCall<MedicalIPFS> deploy(Web3j web3j, Credentials credentials,
            BigInteger gasPrice, BigInteger gasLimit) {
        return deployRemoteCall(MedicalIPFS.class, web3j, credentials, gasPrice, gasLimit, getDeploymentBinary(), "");
    }

    public static RemoteCall<MedicalIPFS> deploy(Web3j web3j, TransactionManager transactionManager,
            ContractGasProvider contractGasProvider) {
        return deployRemoteCall(MedicalIPFS.class, web3j, transactionManager, contractGasProvider, getDeploymentBinary(), "");
    }

    @Deprecated
    public static RemoteCall<MedicalIPFS> deploy(Web3j web3j, TransactionManager transactionManager,
            BigInteger gasPrice, BigInteger gasLimit) {
        return deployRemoteCall(MedicalIPFS.class, web3j, transactionManager, gasPrice, gasLimit, getDeploymentBinary(), "");
    }

    public static void linkLibraries(List<Contract.LinkReference> references) {
        librariesLinkedBinary = linkBinaryWithReferences(BINARY, references);
    }

    private static String getDeploymentBinary() {
        if (librariesLinkedBinary != null) {
            return librariesLinkedBinary;
        } else {
            return BINARY;
        }
    }

    public static class Record extends DynamicStruct {
        public String cid;

        public BigInteger timestamp;

        public Record(String cid, BigInteger timestamp) {
            super(new org.web3j.abi.datatypes.Utf8String(cid), 
                    new org.web3j.abi.datatypes.generated.Uint256(timestamp));
            this.cid = cid;
            this.timestamp = timestamp;
        }

        public Record(Utf8String cid, Uint256 timestamp) {
            super(cid, timestamp);
            this.cid = cid.getValue();
            this.timestamp = timestamp.getValue();
        }
    }
}
