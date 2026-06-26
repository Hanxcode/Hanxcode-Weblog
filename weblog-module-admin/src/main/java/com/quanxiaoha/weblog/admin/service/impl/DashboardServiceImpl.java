package com.quanxiaoha.weblog.admin.service.impl;

import com.quanxiaoha.weblog.admin.model.vo.dashboard.DashboardStatisticsRspVO;
import com.quanxiaoha.weblog.admin.service.DashboardService;
import com.quanxiaoha.weblog.common.domain.mapper.ArticleMapper;
import com.quanxiaoha.weblog.common.domain.mapper.CategoryMapper;
import com.quanxiaoha.weblog.common.domain.mapper.TagMapper;
import com.quanxiaoha.weblog.common.utils.Response;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private TagMapper tagMapper;

    @Override
    public Response findDashboardStatistics() {
        Long articleTotal = articleMapper.selectCount(null);
        Long categoryTotal = categoryMapper.selectCount(null);
        Long tagTotal = tagMapper.selectCount(null);

        // 简单累加阅读数作为 PV
        Long pvTotal = 0L;
        try {
            List<com.quanxiaoha.weblog.common.domain.dos.ArticleDO> all = articleMapper.selectList(null);
            if (all != null) {
                for (com.quanxiaoha.weblog.common.domain.dos.ArticleDO a : all) {
                    if (a.getReadNum() != null) {
                        pvTotal += a.getReadNum();
                    }
                }
            }
        } catch (Exception ignore) {
        }

        DashboardStatisticsRspVO vo = DashboardStatisticsRspVO.builder()
                .articleTotalCount(articleTotal == null ? 0L : articleTotal)
                .categoryTotalCount(categoryTotal == null ? 0L : categoryTotal)
                .tagTotalCount(tagTotal == null ? 0L : tagTotal)
                .pvTotalCount(pvTotal)
                .build();
        return Response.success(vo);
    }

    @Override
    public Response findPublishArticleStatistics() {
        // 返回最近 12 个月每月发布数量
        List<Map<String, Object>> result = new ArrayList<>();
        try {
            List<com.quanxiaoha.weblog.common.domain.dos.ArticleDO> articles = articleMapper.selectList(null);
            Map<String, Long> countMap = new HashMap<>();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
            if (articles != null) {
                for (com.quanxiaoha.weblog.common.domain.dos.ArticleDO a : articles) {
                    if (a.getCreateTime() != null) {
                        String key = a.getCreateTime().format(formatter);
                        countMap.merge(key, 1L, Long::sum);
                    }
                }
            }
            // 倒序输出
            List<String> sortedKeys = new ArrayList<>(countMap.keySet());
            sortedKeys.sort((a, b) -> b.compareTo(a));
            int count = 0;
            for (String k : sortedKeys) {
                if (count++ >= 12) break;
                Map<String, Object> item = new HashMap<>();
                item.put("date", k);
                item.put("count", countMap.get(k));
                result.add(item);
            }
        } catch (Exception e) {
            log.warn("统计文章发布数量出错", e);
        }
        return Response.success(result);
    }

    @Override
    public Response findArticlePVStatistics() {
        // 返回最近 7 天每天的 PV（基于 readNum 累加，简化处理）
        List<Map<String, Object>> result = new ArrayList<>();
        try {
            List<com.quanxiaoha.weblog.common.domain.dos.ArticleDO> articles = articleMapper.selectList(null);
            Map<String, Long> countMap = new HashMap<>();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            if (articles != null) {
                for (com.quanxiaoha.weblog.common.domain.dos.ArticleDO a : articles) {
                    if (a.getCreateTime() != null && a.getReadNum() != null) {
                        String key = a.getCreateTime().format(formatter);
                        countMap.merge(key, (long) a.getReadNum(), Long::sum);
                    }
                }
            }
            for (int i = 6; i >= 0; i--) {
                String date = LocalDate.now().minusDays(i).format(formatter);
                Map<String, Object> item = new HashMap<>();
                item.put("date", date);
                item.put("count", countMap.getOrDefault(date, 0L));
                result.add(item);
            }
        } catch (Exception e) {
            log.warn("统计 PV 出错", e);
        }
        return Response.success(result);
    }
}
