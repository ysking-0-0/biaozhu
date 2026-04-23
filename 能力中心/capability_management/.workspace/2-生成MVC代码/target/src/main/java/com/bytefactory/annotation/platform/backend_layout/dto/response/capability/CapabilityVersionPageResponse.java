
package com.bytefactory.annotation.platform.backend_layout.dto.response.capability;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class CapabilityVersionPageResponse {

    @JsonProperty("id")
    private String id;

    @JsonProperty("version_no")
    private String versionNo;

    @JsonProperty("version_alias")
    private String versionAlias;

    @JsonProperty("is_default")
    private Integer isDefault;

    @JsonProperty("is_default_desc")
    private String isDefaultDesc;

    @JsonProperty("creator_name")
    private String creatorName;

    @JsonProperty("created_time")
    private Long createdTime;

    @JsonProperty("version_status")
    private Integer versionStatus;

    @JsonProperty("version_status_desc")
    private String versionStatusDesc;
}
