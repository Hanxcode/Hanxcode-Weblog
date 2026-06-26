package com.quanxiaoha.weblog.admin.model.vo.tag;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "标签分页查询 VO")
public class FindTagPageListReqVO {

    private Long current = 1L;

    private Long size = 10L;

    private String name;

    private String startDate;

    private String endDate;
}
