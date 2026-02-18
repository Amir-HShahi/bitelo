package dev.burgerman.bitelo.tron.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateTransactionRequest {
    private String owner_address;
    private String to_address;
    private Long amount; // in SUN (1 TRX = 1_000_000 SUN)
    private Integer permission_id;
    private Boolean visible;
    private String extra_data;
}
