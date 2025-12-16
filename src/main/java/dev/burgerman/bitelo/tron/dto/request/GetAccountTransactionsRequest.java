package dev.burgerman.bitelo.tron.dto.request;

import java.util.HashMap;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetAccountTransactionsRequest {
    private String address;

    @Builder.Default
    private Boolean onlyConfirmed = false;

    private Boolean onlyUnconfirmed;

    @Builder.Default
    private Boolean onlyTo = false;

    @Builder.Default
    private Boolean onlyFrom = false;

    @Builder.Default
    private Integer limit = 20;

    private String fingerprint;

    private String orderBy;

    private Long minTimestamp;

    private Long maxTimestamp;

    public Map<String, String> toQueryParams() {
        Map<String, String> params = new HashMap<>();
        if (onlyConfirmed != null)
            params.put("only_confirmed", onlyConfirmed.toString());
        if (onlyUnconfirmed != null)
            params.put("only_unconfirmed", onlyUnconfirmed.toString());
        if (onlyTo != null)
            params.put("only_to", onlyTo.toString());
        if (onlyFrom != null)
            params.put("only_from", onlyFrom.toString());
        if (limit != null)
            params.put("limit", limit.toString());
        if (fingerprint != null)
            params.put("fingerprint", fingerprint);
        if (orderBy != null)
            params.put("order_by", orderBy);
        if (minTimestamp != null)
            params.put("min_timestamp", minTimestamp.toString());
        if (maxTimestamp != null)
            params.put("max_timestamp", maxTimestamp.toString());
        return params;
    }
}
