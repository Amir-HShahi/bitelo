package dev.burgerman.bitelo.tron.client;

import org.springframework.stereotype.Service;

import dev.burgerman.bitelo.tron.dto.request.GetAccountTransactionsRequest;
import dev.burgerman.bitelo.tron.dto.request.GetTransactionInfoRequest;
import dev.burgerman.bitelo.tron.dto.request.CreateTransactionRequest;
import dev.burgerman.bitelo.tron.dto.request.GetAccountResourceRequest;
import dev.burgerman.bitelo.tron.dto.response.CreateTransactionResponse;
import dev.burgerman.bitelo.tron.dto.response.AccountResourceResponse;
import dev.burgerman.bitelo.tron.dto.response.BroadcastTransactionResponse;
import dev.burgerman.bitelo.model.enums.DomainErrorType;
import dev.burgerman.bitelo.model.exception.DomainException;
import dev.burgerman.bitelo.tron.dto.request.BroadcastTransactionRequest;
import dev.burgerman.bitelo.tron.dto.response.AccountTransactionsResponse;
import dev.burgerman.bitelo.tron.dto.response.GetNowBlockResponse;
import dev.burgerman.bitelo.tron.dto.response.TransactionInfoResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bouncycastle.jcajce.provider.digest.SHA256;
import org.bouncycastle.util.encoders.Hex;
import java.util.List;

import org.tron.trident.core.key.KeyPair;

@Service
@Slf4j
@RequiredArgsConstructor
public class TronGridService {
    private final TronGridClient tronGridClient;

    public AccountTransactionsResponse getAccountTransactions(GetAccountTransactionsRequest request) {
        log.info("Fetching transactions for address: {}", request.getAddress());

        String endpoint = "/v1/accounts/" + request.getAddress() + "/transactions";
        return tronGridClient.get(endpoint, request.toQueryParams(), AccountTransactionsResponse.class);
    }

    public TransactionInfoResponse getTransactionInfo(String txId) {
        log.info("Fetching transaction info for txId: {}", txId);

        GetTransactionInfoRequest request = GetTransactionInfoRequest.builder()
                .value(txId)
                .build();

        String endpoint = "/walletsolidity/gettransactioninfobyid";
        return tronGridClient.post(endpoint, request, TransactionInfoResponse.class);
    }

    public GetNowBlockResponse getNowBlock() {
        log.info("Fetching current block from solidity node");
        String endpoint = "/walletsolidity/getnowblock";
        return tronGridClient.get(endpoint, GetNowBlockResponse.class);
    }

    public Long getCurrentBlockNumber() {
        GetNowBlockResponse response = getNowBlock();
        return response.getBlock_header().getRaw_data().getNumber();
    }

    public CreateTransactionResponse createTransaction(CreateTransactionRequest request) {
        log.info("Creating unsigned transaction: {} -> {} ({} sun)", request.getOwner_address(),
                request.getTo_address(), request.getAmount());
        String endpoint = "/wallet/createtransaction";
        return tronGridClient.post(endpoint, request, CreateTransactionResponse.class);
    }

    public AccountResourceResponse getAccountResource(GetAccountResourceRequest request) {
        log.info("Fetching account resources for address: {}", request.getAddress());
        String endpoint = "/wallet/getaccountresource";
        return tronGridClient.post(endpoint, request, AccountResourceResponse.class);
    }

    public BroadcastTransactionResponse broadcastTransaction(BroadcastTransactionRequest signedTransaction) {
        log.info("Broadcasting signed transaction: {}", signedTransaction.getTxID());
        String endpoint = "/wallet/broadcasttransaction";
        return tronGridClient.post(endpoint, signedTransaction, BroadcastTransactionResponse.class);
    }

    public BroadcastTransactionRequest signTransaction(
            CreateTransactionResponse unsignedTx,
            String privateKeyHex) {
        try {
            // 1. Hash the raw data
            byte[] rawData = Hex.decode(unsignedTx.getRaw_data_hex());
            SHA256.Digest digest = new SHA256.Digest();
            byte[] hash = digest.digest(rawData);

            // 2. Sign with ECKey (from trident)
            KeyPair keyPair = new KeyPair(privateKeyHex);

            byte[] signatureBytes = KeyPair.signTransaction(hash, keyPair);

            return BroadcastTransactionRequest.builder()
                    .txID(unsignedTx.getTxID())
                    .raw_data_hex(unsignedTx.getRaw_data_hex())
                    .signature(List.of(Hex.toHexString(signatureBytes)))
                    .visible(true)
                    .build();

        } catch (Exception e) {
            throw new DomainException("Transaction signing failed", DomainErrorType.SIGNING_FAILED);
        }
    }
}
