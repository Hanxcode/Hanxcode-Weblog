package com.quanxiaoha.weblog.admin.controller;

import com.quanxiaoha.weblog.admin.service.DashboardService;
import com.quanxiaoha.weblog.common.aspect.ApiOperationLog;
import com.quanxiaoha.weblog.common.utils.Response;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
@Api(tags = "Admin 仪表盘模块")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @PostMapping("/dashboard/statistics")
    @ApiOperation(value = "获取仪表盘基础统计")
    @ApiOperationLog(description = "获取仪表盘基础统计")
    public Response findDashboardStatistics() {
        return dashboardService.findDashboardStatistics();
    }

    @PostMapping("/dashboard/publishArticle/statistics")
    @ApiOperation(value = "获取仪表盘文章发布热点统计")
    @ApiOperationLog(description = "获取仪表盘文章发布热点统计")
    public Response findPublishArticleStatistics() {
        return dashboardService.findPublishArticleStatistics();
    }

    @PostMapping("/dashboard/pv/statistics")
    @ApiOperation(value = "获取仪表盘最近一周 PV 访问量信息")
    @ApiOperationLog(description = "获取仪表盘最近一周 PV 访问量信息")
    public Response findArticlePVStatistics() {
        return dashboardService.findArticlePVStatistics();
    }
}
