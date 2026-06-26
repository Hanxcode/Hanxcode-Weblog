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
public class FrontendArticleVO {
    private Long id;
    private String title;
    private String cover;
    private String summary;
    private String createDate;
    private Long categoryId;
    private String categoryName;
    private List<FrontendTagVO> tags;
    private Integer readNum;
    private String content;
    private FrontendArticleVO preArticle;
    private FrontendArticleVO nextArticle;
}
