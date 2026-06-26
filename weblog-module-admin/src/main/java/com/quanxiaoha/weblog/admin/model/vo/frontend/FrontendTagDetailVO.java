package com.quanxiaoha.weblog.admin.model.vo.frontend;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FrontendTagDetailVO {
    private Long id;
    private String name;
    private Integer articleTotal;
    private List<FrontendArticleVO> articles;
}
