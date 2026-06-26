package com.quanxiaoha.weblog.admin.model.vo.frontend;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FrontendTagVO {
    private Long id;
    private String name;
}
