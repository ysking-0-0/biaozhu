
package com.bytefactory.annotation.platform.backend_layout.dto.request.capability;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class CapabilityVersionParamValueDTO {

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
