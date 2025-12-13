package dev.burgerman.bitelo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Schema(description = "API Domain Response DTO")
@AllArgsConstructor
@Getter
@Setter
public class ApiDomainResponse {

        @Schema(description = "Response message", example = "Operation completed successfully")
        private String message;

        @Schema(description = "Indicates if the operation was successful", example = "true")
        private boolean success;
}
