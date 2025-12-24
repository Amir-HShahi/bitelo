package dev.burgerman.bitelo.tron.dto.request;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BroadcastTransactionRequest {
    private Boolean visible;
    private String txID;
    private RawData raw_data;
    private String raw_data_hex;
    private List<String> signature;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RawData {
        private java.util.List<Contract> contract;
        private String ref_block_bytes;
        private String ref_block_hash;
        private Long expiration;
        private Long timestamp;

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
}
