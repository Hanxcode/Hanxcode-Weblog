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
public class FrontendArchiveVO {
    private String month;
    private List<FrontendArticleVO> articles;
}
