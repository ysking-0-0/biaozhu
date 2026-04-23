
package com.bytefactory.annotation.platform.backend_layout.dto.response.capability;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class FileTypeOptionResponse {

    @JsonProperty("id")
    private String id;

    @JsonProperty("type_name")
    private Integer typeName;

    @JsonProperty("type_desc")
    private String typeDesc;
}
