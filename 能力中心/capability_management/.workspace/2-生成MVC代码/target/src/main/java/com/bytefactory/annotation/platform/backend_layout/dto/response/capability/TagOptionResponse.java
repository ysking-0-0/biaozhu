
package com.bytefactory.annotation.platform.backend_layout.dto.response.capability;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class TagOptionResponse {

    @JsonProperty("id")
    private String id;

    @JsonProperty("tag_name")
    private String tagName;
}
