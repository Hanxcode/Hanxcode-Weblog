package com.quanxiaoha.weblog.admin.service;

import com.quanxiaoha.weblog.common.utils.Response;

public interface DashboardService {

    /**
     * 仪表盘基础统计（文章数、分类数、标签数、总浏览量）
     */
    Response findDashboardStatistics();

    /**
     * 文章发布热点统计
     */
    Response findPublishArticleStatistics();

    /**
     * 文章 PV 访问量统计
     */
    Response findArticlePVStatistics();
}
