package dev.burgerman.bitelo.tron.dto.response;

import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionInfoResponse {
    private String id;
    private Long fee;
    private Long blockNumber;
    private Long blockTimeStamp;
    private List<String> contractResult;
    private String contract_address;
    private ResourceReceipt receipt;
    private List<Log> log;
    private String result;
    private String resMessage;
    private Long withdraw_amount;
    private Long unfreeze_amount;
    private List<InternalTransaction> internal_transactions;
    private Long withdraw_expire_amount;
    private Map<String, Long> cancel_unfreezeV2_amount;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResourceReceipt {
        private Long energy_usage;
        private Long energy_fee;
        private Long origin_energy_usage;
        private Long energy_usage_total;
        private Long net_usage;
        private Long net_fee;
        private String result;
        private Long energy_penalty_total;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Log {
        private String address;
        private List<String> topics;
        private String data;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InternalTransaction {
        private String hash;
        private String caller_address;
        private String transferTo_address;
        private List<CallValueInfo> callValueInfo;
        private String note;
        private Boolean rejected;

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class CallValueInfo {
            private String tokenId;
            private String callValue;
        }
    }
}