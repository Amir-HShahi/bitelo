package dev.burgerman.bitelo.tron.dto.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetNowBlockResponse {
    private String blockID;
    private BlockHeader block_header;
    private List<Transaction> transactions;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BlockHeader {
        private RawData raw_data;
        private String witness_signature;

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class RawData {
            private Long timestamp;
            private String txTrieRoot;
            private String parentHash;
            private Long number; // Block number 
            private Long witness_id;
            private String witness_address;
            private Integer version;
            private String accountStateRoot;
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Transaction {
        // Same as AccountTransactionsResponse.TransactionData if needed
        private String txID;
        private Long block_timestamp;
    }
}