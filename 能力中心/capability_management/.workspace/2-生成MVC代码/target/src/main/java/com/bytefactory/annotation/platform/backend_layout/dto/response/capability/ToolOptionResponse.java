
package com.bytefactory.annotation.platform.backend_layout.dto.response.capability;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ToolOptionResponse {

    @JsonProperty("id")
    private String id;

    @JsonProperty("tool_name")
    private String toolName;

    @JsonProperty("template_type")
    private Integer templateType;

    @JsonProperty("template_type_desc")
    private String templateTypeDesc;
}
