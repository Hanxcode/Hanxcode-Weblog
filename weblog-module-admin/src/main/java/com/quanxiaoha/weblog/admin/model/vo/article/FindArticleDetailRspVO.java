package com.quanxiaoha.weblog.admin.model.vo.article;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "文章详情返回 VO")
public class FindArticleDetailRspVO {

    private Long id;

    private String title;

    private String cover;

    private String summary;

    private String content;

    private Long categoryId;

    private List<String> tags;
}
