package dev.burgerman.bitelo.tron.dto.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateTransactionResponse {
    private String txID;
    private String raw_data_hex;
    private RawData raw_data;
    private List<String> signature;
    private List<ReturnData> ret;
    private Boolean visible;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RawData {
        private List<Contract> contract;
        private String ref_block_bytes;
        private String ref_block_hash;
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
    public static class ReturnData {
        private String contractRet;
        private Long fee;
    }

    public long estimateBandwidth() {
        // Bandwidth = size of raw_data_hex / 2 (hex to bytes)
        return raw_data_hex != null ? raw_data_hex.length() / 2 : 0;
    }
}
