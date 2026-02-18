package dev.burgerman.bitelo.tron.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetAccountResourceRequest {
    private String address;
    private Boolean visible;
}
