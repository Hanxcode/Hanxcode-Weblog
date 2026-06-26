package com.quanxiaoha.weblog.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.quanxiaoha.weblog.admin.model.vo.frontend.FrontendArticleVO;
import com.quanxiaoha.weblog.admin.model.vo.frontend.FrontendArchiveVO;
import com.quanxiaoha.weblog.admin.model.vo.frontend.FrontendCategoryVO;
import com.quanxiaoha.weblog.admin.model.vo.frontend.FrontendTagDetailVO;
import com.quanxiaoha.weblog.admin.model.vo.frontend.FrontendTagVO;
import com.quanxiaoha.weblog.admin.service.FrontendService;
import com.quanxiaoha.weblog.common.domain.dos.ArticleDO;
import com.quanxiaoha.weblog.common.domain.dos.ArticleTagDO;
import com.quanxiaoha.weblog.common.domain.dos.CategoryDO;
import com.quanxiaoha.weblog.common.domain.dos.TagDO;
import com.quanxiaoha.weblog.common.domain.mapper.ArticleMapper;
import com.quanxiaoha.weblog.common.domain.mapper.ArticleTagMapper;
import com.quanxiaoha.weblog.common.domain.mapper.CategoryMapper;
import com.quanxiaoha.weblog.common.domain.mapper.TagMapper;
import com.quanxiaoha.weblog.common.utils.PageResponse;
import com.quanxiaoha.weblog.common.utils.Response;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Slf4j
public class FrontendServiceImpl implements FrontendService {

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private TagMapper tagMapper;

    @Autowired
    private ArticleTagMapper articleTagMapper;

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public Response findCategoryList() {
        List<CategoryDO> categories = categoryMapper.selectList(null);
        if (CollectionUtils.isEmpty(categories)) {
            return Response.success(categories);
        }
        // 计算每个分类下的文章数
        Map<Long, Long> countMap = new HashMap<>();
        List<ArticleDO> articles = articleMapper.selectList(null);
        if (articles != null) {
            for (ArticleDO a : articles) {
                if (a.getCategoryId() != null) {
                    countMap.merge(a.getCategoryId(), 1L, Long::sum);
                }
            }
        }
        List<FrontendCategoryVO> vos = categories.stream()
                .map(c -> FrontendCategoryVO.builder()
                        .id(c.getId())
                        .name(c.getName())
                        .articleTotal(countMap.getOrDefault(c.getId(), 0L).intValue())
                        .build())
                .collect(Collectors.toList());
        return Response.success(vos);
    }

    @Override
    public PageResponse findCategoryArticlePageList(Long categoryId, Long current, Long size) {
        if (current == null) current = 1L;
        if (size == null) size = 10L;

        Page<ArticleDO> page = new Page<>(current, size);
        LambdaQueryWrapper<ArticleDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArticleDO::getCategoryId, categoryId)
                .eq(ArticleDO::getStatus, 1)
                .orderByDesc(ArticleDO::getCreateTime);

        Page<ArticleDO> articleDOPage = articleMapper.selectPage(page, wrapper);
        List<ArticleDO> records = articleDOPage.getRecords();

        Map<Long, String> categoryMap = new HashMap<>();
        if (categoryId != null) {
            CategoryDO c = categoryMapper.selectById(categoryId);
            if (c != null) {
                categoryMap.put(c.getId(), c.getName());
            }
        } else {
            List<CategoryDO> categories = categoryMapper.selectList(null);
            if (categories != null) {
                categoryMap = categories.stream().collect(Collectors.toMap(CategoryDO::getId, CategoryDO::getName, (a, b) -> a));
            }
        }

        List<FrontendArticleVO> vos = buildArticleListVO(records, categoryMap);
        return PageResponse.success(articleDOPage, vos);
    }

    @Override
    public Response findTagList() {
        List<TagDO> tags = tagMapper.selectList(null);
        if (CollectionUtils.isEmpty(tags)) {
            return Response.success(tags);
        }
        // 统计每个标签的文章数量
        List<ArticleTagDO> rels = articleTagMapper.selectList(null);
        Map<Long, Long> countMap = new HashMap<>();
        if (rels != null) {
            for (ArticleTagDO rel : rels) {
                if (rel.getTagId() != null) {
                    countMap.merge(rel.getTagId(), 1L, Long::sum);
                }
            }
        }
        List<FrontendTagDetailVO> vos = tags.stream()
                .map(t -> FrontendTagDetailVO.builder()
                        .id(t.getId())
                        .name(t.getName())
                        .articleTotal(countMap.getOrDefault(t.getId(), 0L).intValue())
                        .build())
                .collect(Collectors.toList());
        return Response.success(vos);
    }

    @Override
    public PageResponse findTagArticlePageList(Long tagId, Long current, Long size) {
        if (current == null) current = 1L;
        if (size == null) size = 10L;

        // 找到对应 tagId 的所有文章 ID
        LambdaQueryWrapper<ArticleTagDO> relWrapper = new LambdaQueryWrapper<>();
        relWrapper.eq(ArticleTagDO::getTagId, tagId);
        List<ArticleTagDO> rels = articleTagMapper.selectList(relWrapper);
        if (CollectionUtils.isEmpty(rels)) {
            return PageResponse.success(new Page<>(current, size), new ArrayList<>());
        }
        List<Long> articleIds = rels.stream().map(ArticleTagDO::getArticleId).collect(Collectors.toList());

        Page<ArticleDO> page = new Page<>(current, size);
        LambdaQueryWrapper<ArticleDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ArticleDO::getId, articleIds)
                .eq(ArticleDO::getStatus, 1)
                .orderByDesc(ArticleDO::getCreateTime);

        Page<ArticleDO> articleDOPage = articleMapper.selectPage(page, wrapper);
        List<FrontendArticleVO> vos = buildArticleListVO(articleDOPage.getRecords(), null);
        return PageResponse.success(articleDOPage, vos);
    }

    @Override
    public PageResponse findArticlePageList(Long current, Long size) {
        if (current == null) current = 1L;
        if (size == null) size = 10L;

        Page<ArticleDO> page = new Page<>(current, size);
        LambdaQueryWrapper<ArticleDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArticleDO::getStatus, 1)
                .orderByDesc(ArticleDO::getCreateTime);

        Page<ArticleDO> articleDOPage = articleMapper.selectPage(page, wrapper);
        List<FrontendArticleVO> vos = buildArticleListVO(articleDOPage.getRecords(), null);
        return PageResponse.success(articleDOPage, vos);
    }

    @Override
    public Response findArticleDetail(Long articleId) {
        ArticleDO article = articleMapper.selectById(articleId);
        if (Objects.isNull(article) || (article.getIsDeleted() != null && article.getIsDeleted())) {
            return Response.fail("20010", "文章不存在");
        }

        // 累加阅读数
        article.setReadNum((article.getReadNum() == null ? 0 : article.getReadNum()) + 1);
        articleMapper.updateById(article);

        // 分类
        CategoryDO category = null;
        if (article.getCategoryId() != null) {
            category = categoryMapper.selectById(article.getCategoryId());
        }

        // 标签
        List<FrontendTagVO> tagVOs = new ArrayList<>();
        List<ArticleTagDO> rels = articleTagMapper.selectByArticleId(articleId);
        if (!CollectionUtils.isEmpty(rels)) {
            List<Long> tagIds = rels.stream().map(ArticleTagDO::getTagId).collect(Collectors.toList());
            List<TagDO> tags = tagMapper.selectBatchIds(tagIds);
            if (tags != null) {
                tagVOs = tags.stream().map(t -> FrontendTagVO.builder().id(t.getId()).name(t.getName()).build()).collect(Collectors.toList());
            }
        }

        // 上一篇、下一篇
        FrontendArticleVO preArticle = null;
        FrontendArticleVO nextArticle = null;
        LambdaQueryWrapper<ArticleDO> preWrapper = new LambdaQueryWrapper<>();
        preWrapper.lt(ArticleDO::getId, articleId)
                .eq(ArticleDO::getStatus, 1)
                .orderByDesc(ArticleDO::getId)
                .last("LIMIT 1");
        ArticleDO pre = articleMapper.selectOne(preWrapper);
        if (pre != null) {
            preArticle = FrontendArticleVO.builder().id(pre.getId()).title(pre.getTitle()).build();
        }

        LambdaQueryWrapper<ArticleDO> nextWrapper = new LambdaQueryWrapper<>();
        nextWrapper.gt(ArticleDO::getId, articleId)
                .eq(ArticleDO::getStatus, 1)
                .orderByAsc(ArticleDO::getId)
                .last("LIMIT 1");
        ArticleDO next = articleMapper.selectOne(nextWrapper);
        if (next != null) {
            nextArticle = FrontendArticleVO.builder().id(next.getId()).title(next.getTitle()).build();
        }

        FrontendArticleVO vo = FrontendArticleVO.builder()
                .id(article.getId())
                .title(article.getTitle())
                .cover(article.getCover())
                .summary(article.getSummary())
                .content(article.getContent())
                .createDate(article.getCreateTime() != null ? article.getCreateTime().format(DATETIME_FORMAT) : null)
                .categoryId(category != null ? category.getId() : null)
                .categoryName(category != null ? category.getName() : null)
                .tags(tagVOs)
                .readNum(article.getReadNum())
                .preArticle(preArticle)
                .nextArticle(nextArticle)
                .build();
        return Response.success(vo);
    }

    @Override
    public PageResponse findArchivePageList(Long current, Long size) {
        if (current == null) current = 1L;
        if (size == null) size = 10L;

        Page<ArticleDO> page = new Page<>(current, size * 12); // 一页显示大概 12 个月
        LambdaQueryWrapper<ArticleDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArticleDO::getStatus, 1)
                .orderByDesc(ArticleDO::getCreateTime);

        Page<ArticleDO> articleDOPage = articleMapper.selectPage(page, wrapper);
        List<ArticleDO> records = articleDOPage.getRecords();

        // 按月份分组
        Map<String, List<FrontendArticleVO>> monthMap = new LinkedHashMap<>();
        if (records != null) {
            for (ArticleDO a : records) {
                String monthKey = a.getCreateTime() != null
                        ? a.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy 年 MM 月"))
                        : "未知";
                List<FrontendArticleVO> list = monthMap.computeIfAbsent(monthKey, k -> new ArrayList<>());
                list.add(FrontendArticleVO.builder()
                        .id(a.getId())
                        .title(a.getTitle())
                        .cover(a.getCover())
                        .createDate(a.getCreateTime() != null ? a.getCreateTime().format(DATE_FORMAT) : null)
                        .build());
            }
        }
        List<FrontendArchiveVO> archives = new ArrayList<>();
        for (Map.Entry<String, List<FrontendArticleVO>> e : monthMap.entrySet()) {
            archives.add(FrontendArchiveVO.builder()
                    .month(e.getKey())
                    .articles(e.getValue())
                    .build());
        }
        return PageResponse.success(articleDOPage, archives);
    }

    private List<FrontendArticleVO> buildArticleListVO(List<ArticleDO> records, Map<Long, String> categoryMap) {
        List<FrontendArticleVO> vos = new ArrayList<>();
        if (CollectionUtils.isEmpty(records)) {
            return vos;
        }
        if (categoryMap == null) {
            categoryMap = new HashMap<>();
            List<CategoryDO> categories = categoryMapper.selectList(null);
            if (categories != null) {
                categoryMap = categories.stream().collect(Collectors.toMap(CategoryDO::getId, CategoryDO::getName, (a, b) -> a));
            }
        }
        for (ArticleDO a : records) {
            List<ArticleTagDO> rels = articleTagMapper.selectByArticleId(a.getId());
            List<FrontendTagVO> tagVOs = new ArrayList<>();
            if (!CollectionUtils.isEmpty(rels)) {
                List<Long> tagIds = rels.stream().map(ArticleTagDO::getTagId).collect(Collectors.toList());
                List<TagDO> tags = tagMapper.selectBatchIds(tagIds);
                if (tags != null) {
                    tagVOs = tags.stream().map(t -> FrontendTagVO.builder().id(t.getId()).name(t.getName()).build()).collect(Collectors.toList());
                }
            }
            vos.add(FrontendArticleVO.builder()
                    .id(a.getId())
                    .title(a.getTitle())
                    .cover(a.getCover())
                    .summary(a.getSummary())
                    .createDate(a.getCreateTime() != null ? a.getCreateTime().format(DATE_FORMAT) : null)
                    .categoryId(a.getCategoryId())
                    .categoryName(categoryMap.get(a.getCategoryId()))
                    .tags(tagVOs)
                    .readNum(a.getReadNum() == null ? 0 : a.getReadNum())
                    .build());
        }
        return vos;
    }
}
