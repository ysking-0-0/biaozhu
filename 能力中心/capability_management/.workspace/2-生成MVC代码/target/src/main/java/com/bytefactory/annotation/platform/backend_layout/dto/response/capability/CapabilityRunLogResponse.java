
package com.bytefactory.annotation.platform.backend_layout.dto.response.capability;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class CapabilityRunLogResponse {

    @JsonProperty("run_id")
    private String runId;

    @JsonProperty("version_alias")
    private String versionAlias;

    @JsonProperty("input_dataset_name")
    private String inputDatasetName;

    @JsonProperty("output_dataset_name")
    private String outputDatasetName;

    @JsonProperty("total_count")
    private Integer totalCount;

    @JsonProperty("success_count")
    private Integer successCount;

    @JsonProperty("fail_count")
    private Integer failCount;

    @JsonProperty("progress_status")
    private Integer progressStatus;

    @JsonProperty("progress_desc")
    private String progressDesc;

    @JsonProperty("progress_percent")
    private Integer progressPercent;
}
