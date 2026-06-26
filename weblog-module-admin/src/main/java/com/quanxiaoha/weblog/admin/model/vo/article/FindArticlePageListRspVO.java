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
@ApiModel(value = "文章分页返回 VO")
public class FindArticlePageListRspVO {

    private Long id;

    private String title;

    private String cover;

    private String summary;

    private Long categoryId;

    private String categoryName;

    private List<String> tags;

    private Integer readNum;

    private Integer status;

    private String createTime;

    private String updateTime;
}
