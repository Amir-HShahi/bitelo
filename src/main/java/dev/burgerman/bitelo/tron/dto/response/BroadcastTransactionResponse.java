package dev.burgerman.bitelo.tron.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BroadcastTransactionResponse {
    private Boolean result;
    private String txid;
    private String code;
    private String message;
}
