
package com.bytefactory.annotation.platform.backend_layout.dto.response.capability;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class CapabilityVersionParamResponse {

    @JsonProperty("id")
    private String id;

    @JsonProperty("param_order")
    private Integer paramOrder;

    @JsonProperty("zh_name")
    private String zhName;

    @JsonProperty("en_name")
    private String enName;

    @JsonProperty("help_tip")
    private String helpTip;

    @JsonProperty("is_required")
    private Integer isRequired;

    @JsonProperty("param_type")
    private Integer paramType;

    @JsonProperty("data_type")
    private Integer dataType;

    @JsonProperty("values")
    private List<CapabilityVersionParamValueResponse> values;
}
