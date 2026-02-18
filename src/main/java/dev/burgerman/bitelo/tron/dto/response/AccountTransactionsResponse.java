package dev.burgerman.bitelo.tron.dto.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountTransactionsResponse {
    private List<TransactionData> data;
    private Boolean success;
    private MetaData meta;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransactionData {
        private String txID;
        private Integer blockNumber;
        private Long block_timestamp;
        private List<ReturnData> ret;
        private List<String> signature;
        private String raw_data_hex;
        private RawData raw_data;
        private Long energy_fee;
        private Long energy_usage;
        private Long energy_usage_total;
        private Long net_fee;
        private Long net_usage;
        private List<String> internal_transactions;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReturnData {
        private String contractRet;
        private Long fee;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RawData {
        private List<Contract> contract;
        private Long timestamp;
        private Long expiration;

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Contract {
            private Parameter parameter;
            private String type;

            @Data
            @NoArgsConstructor
            @AllArgsConstructor
            public static class Parameter {
                private Value value;
                private String type_url;

                @Data
                @NoArgsConstructor
                @AllArgsConstructor
                public static class Value {
                    private Long amount;
                    private String owner_address;
                    private String to_address;
                }
            }
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MetaData {
        private Long at;
        private Integer page_size;
        private String fingerprint;
        private Links links;

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Links {
            private String next;
        }
    }
}
