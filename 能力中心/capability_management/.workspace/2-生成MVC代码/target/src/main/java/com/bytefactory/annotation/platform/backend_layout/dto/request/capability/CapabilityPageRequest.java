
package com.bytefactory.annotation.platform.backend_layout.dto.request.capability;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class CapabilityPageRequest {

    @JsonProperty("page_num")
    private Integer pageNum = 1;

    @JsonProperty("page_size")
    private Integer pageSize = 10;

    @JsonProperty("capability_name")
    private String capabilityName;

    @JsonProperty("status")
    private Integer status;
}
