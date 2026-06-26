package com.quanxiaoha.weblog.admin.model.vo.dashboard;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "仪表盘基础统计 VO")
public class DashboardStatisticsRspVO {

    private Long articleTotalCount;

    private Long categoryTotalCount;

    private Long tagTotalCount;

    private Long pvTotalCount;
}
