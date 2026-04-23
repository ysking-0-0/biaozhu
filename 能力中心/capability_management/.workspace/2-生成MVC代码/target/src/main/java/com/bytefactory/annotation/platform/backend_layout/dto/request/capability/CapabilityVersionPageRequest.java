
package com.bytefactory.annotation.platform.backend_layout.dto.request.capability;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class CapabilityVersionPageRequest {

    @JsonProperty("page_num")
    private Integer pageNum = 1;

    @JsonProperty("page_size")
    private Integer pageSize = 10;

    @JsonProperty("capability_id")
    private String capabilityId;

    @JsonProperty("version_alias")
    private String versionAlias;
}
