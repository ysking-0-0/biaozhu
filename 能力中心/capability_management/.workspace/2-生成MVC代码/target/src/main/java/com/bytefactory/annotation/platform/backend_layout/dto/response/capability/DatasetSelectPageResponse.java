
package com.bytefactory.annotation.platform.backend_layout.dto.response.capability;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class DatasetSelectPageResponse {

    @JsonProperty("id")
    private String id;

    @JsonProperty("dataset_name")
    private String datasetName;

    @JsonProperty("creator_name")
    private String creatorName;

    @JsonProperty("created_time")
    private Long createdTime;

    @JsonProperty("cover_file_url")
    private String coverFileUrl;

    @JsonProperty("file_count")
    private Integer fileCount;

    @JsonProperty("file_size")
    private BigDecimal fileSize;
}
