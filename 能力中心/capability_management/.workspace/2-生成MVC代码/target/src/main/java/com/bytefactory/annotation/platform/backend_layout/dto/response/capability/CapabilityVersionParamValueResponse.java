
package com.bytefactory.annotation.platform.backend_layout.dto.response.capability;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class CapabilityVersionParamValueResponse {

    @JsonProperty("id")
    private String id;

    @JsonProperty("parent_value_id")
    private String parentValueId;

    @JsonProperty("option_value")
    private String optionValue;

    @JsonProperty("option_display")
    private String optionDisplay;

    @JsonProperty("is_default")
    private Integer isDefault;

    @JsonProperty("value_order")
    private Integer valueOrder;
}
