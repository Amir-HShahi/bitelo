package dev.burgerman.bitelo.tron.dto.response;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountResourceResponse {
    private Long freeNetUsed;
    private Long freeNetLimit;
    private Long netUsed;
    private Long netLimit;
    private Long totalNetLimit;
    private Long totalNetWeight;
    private Long totalTronPowerWeight;
    private Long tronPowerLimit;
    private Long tronPowerUsed;
    private Long energyUsed;
    private Long energyLimit;
    private Long totalEnergyLimit;
    private Long totalEnergyWeight;
    private Map<String, Long> assetNetUsed;
    private Map<String, Long> assetNetLimit;
}
