
package com.bytefactory.annotation.platform.backend_layout.dto.response.capability;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ModelOptionResponse {

    @JsonProperty("id")
    private String id;

    @JsonProperty("model_name")
    private String modelName;

    @JsonProperty("model_type")
    private Integer modelType;
}
