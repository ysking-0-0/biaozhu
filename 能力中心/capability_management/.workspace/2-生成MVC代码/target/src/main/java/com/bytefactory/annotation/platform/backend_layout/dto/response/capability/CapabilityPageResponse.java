
package com.bytefactory.annotation.platform.backend_layout.dto.response.capability;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class CapabilityPageResponse {

    @JsonProperty("id")
    private String id;

    @JsonProperty("capability_name")
    private String capabilityName;

    @JsonProperty("status")
    private Integer status;

    @JsonProperty("status_desc")
    private String statusDesc;

    @JsonProperty("default_version_alias")
    private String defaultVersionAlias;

    @JsonProperty("creator_name")
    private String creatorName;

    @JsonProperty("created_time")
    private Long createdTime;

    @JsonProperty("tag_names")
    private List<String> tagNames;

    @JsonProperty("running_count")
    private Integer runningCount;

    @JsonProperty("queue_count")
    private Integer queueCount;
}
