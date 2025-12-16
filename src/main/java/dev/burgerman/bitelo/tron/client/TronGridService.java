package dev.burgerman.bitelo.tron.client;

import org.springframework.stereotype.Service;

import dev.burgerman.bitelo.tron.dto.request.GetAccountTransactionsRequest;
import dev.burgerman.bitelo.tron.dto.request.GetTransactionInfoRequest;
import dev.burgerman.bitelo.tron.dto.response.AccountTransactionsResponse;
import dev.burgerman.bitelo.tron.dto.response.GetNowBlockResponse;
import dev.burgerman.bitelo.tron.dto.response.TransactionInfoResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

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
}
