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
@ApiModel(value = "文章分页查询 VO")
public class FindArticlePageListReqVO {

    private Long current = 1L;

    private Long size = 10L;

    private String title;

    private String startDate;

    private String endDate;
}
