package org.example.service;

import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.web3j.abi.FunctionEncoder;
import org.web3j.abi.FunctionReturnDecoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.*;
import org.web3j.abi.datatypes.Address;
import org.web3j.crypto.Credentials;
import org.web3j.crypto.RawTransaction;
import org.web3j.crypto.TransactionEncoder;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.request.Transaction;
import org.web3j.protocol.core.methods.response.EthGetTransactionCount;
import org.web3j.utils.Numeric;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class BlockchainService {

    @Value("${blockchain.rpc-url}")
    private String rpcUrl;

    @Value("${blockchain.contract-address}")
    private String contractAddress;

    @Value("${blockchain.private-key}")
    private String privateKey;

    @Value("${blockchain.account}")
    private String fromAddress;

    private final OkHttpClient client = new OkHttpClient();
    private final Web3j web3j;

    public BlockchainService(Web3j web3j) {
        this.web3j = web3j;
    }

    public String getLatestCid(String userAddress) throws Exception {
        List<String> list = getAllCidsForUser(userAddress);

        if (list == null || list.isEmpty()) {
            return null;
        }

        // Return last CID stored
        return list.get(list.size() - 1);
    }


    // ----------------------------------------------------
    //  STORE CID  (Works Fine)
    // ----------------------------------------------------
    public String storeCID(String cid) throws Exception {

        Credentials creds = Credentials.create(privateKey);

        System.out.println("🔥 Using Account: " + fromAddress);
        System.out.println("🔥 Contract: " + contractAddress);

        Function function = new Function(
                "storeCID",
                Arrays.asList(new Utf8String(cid)),
                List.of()
        );

        String data = FunctionEncoder.encode(function);

        EthGetTransactionCount txCount =
                web3j.ethGetTransactionCount(fromAddress, DefaultBlockParameterName.PENDING)
                        .send();

        BigInteger nonce = Numeric.decodeQuantity(txCount.getResult());
        BigInteger gasPrice = BigInteger.valueOf(1_000_000_000L);
        BigInteger gasLimit = BigInteger.valueOf(300_000L);

        RawTransaction tx = RawTransaction.createTransaction(
                nonce,
                gasPrice,
                gasLimit,
                contractAddress,
                data
        );

        byte[] signed = TransactionEncoder.signMessage(tx, 31337, creds);
        String signedHex = Numeric.toHexString(signed);

        String payload = """
            {
              "jsonrpc": "2.0",
              "method": "eth_sendRawTransaction",
              "params": ["%s"],
              "id": 1
            }
        """.formatted(signedHex);

        Request request = new Request.Builder()
                .url(rpcUrl)
                .post(RequestBody.create(payload, MediaType.parse("application/json")))
                .build();

        Response response = client.newCall(request).execute();
        String body = response.body().string();

        System.out.println("🔥 Blockchain TX Response: " + body);

        if (body.contains("\"result\"")) {
            int start = body.indexOf("\"result\"") + 10;
            int end = body.indexOf("\"", start);
            return body.substring(start, end);
        }

        return null;
    }

    // ----------------------------------------------------
    //  GET ALL CIDs FOR USER (FINAL VERSION)
    // ----------------------------------------------------
    public List<String> getAllCidsForUser(String userAddress) throws Exception {

        System.out.println("🔍 Fetching CIDs for user: " + userAddress);

        Function function = new Function(
                "getCIDs",
                Arrays.asList(new Address(userAddress)),
                Arrays.asList(new TypeReference<DynamicArray<RecordStruct>>() {})
        );

        String encoded = FunctionEncoder.encode(function);

        String response = web3j.ethCall(
                Transaction.createEthCallTransaction(fromAddress, contractAddress, encoded),
                DefaultBlockParameterName.LATEST
        ).send().getValue();

        System.out.println("🔍 Raw blockchain return: " + response);

        List<Type> decoded = FunctionReturnDecoder.decode(response, function.getOutputParameters());

        List<String> cids = new ArrayList<>();

        if (!decoded.isEmpty()) {
            @SuppressWarnings("unchecked")
            List<RecordStruct> records = (List<RecordStruct>) decoded.get(0).getValue();

            for (RecordStruct rec : records) {
                cids.add(rec.cid.getValue());
            }
        }

        System.out.println("🔍 Decoded CIDs: " + cids);
        return cids;
    }

}
