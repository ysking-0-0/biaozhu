
package com.bytefactory.annotation.platform.backend_layout.dto.request.capability;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class DatasetSelectPageRequest {

    @JsonProperty("page_num")
    private Integer pageNum = 1;

    @JsonProperty("page_size")
    private Integer pageSize = 12;

    @JsonProperty("dataset_name")
    private String datasetName;

    @JsonProperty("sort_order")
    private String sortOrder;
}
