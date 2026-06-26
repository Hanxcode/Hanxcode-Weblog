package com.quanxiaoha.weblog.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.quanxiaoha.weblog.admin.model.vo.article.DeleteArticleReqVO;
import com.quanxiaoha.weblog.admin.model.vo.article.FindArticleDetailReqVO;
import com.quanxiaoha.weblog.admin.model.vo.article.FindArticlePageListReqVO;
import com.quanxiaoha.weblog.admin.model.vo.article.FindArticlePageListRspVO;
import com.quanxiaoha.weblog.admin.model.vo.article.PublishArticleReqVO;
import com.quanxiaoha.weblog.admin.model.vo.article.UpdateArticleReqVO;
import com.quanxiaoha.weblog.admin.service.AdminArticleService;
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
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AdminArticleServiceImpl implements AdminArticleService {

    @Autowired
    private ArticleMapper articleMapper;

    @Autowired
    private ArticleTagMapper articleTagMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private TagMapper tagMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Response publishArticle(PublishArticleReqVO publishArticleReqVO) {
        // 1. 保存文章
        ArticleDO articleDO = ArticleDO.builder()
                .title(publishArticleReqVO.getTitle())
                .cover(publishArticleReqVO.getCover())
                .summary(publishArticleReqVO.getSummary())
                .content(publishArticleReqVO.getContent())
                .categoryId(publishArticleReqVO.getCategoryId())
                .readNum(0)
                .status(1)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .isDeleted(false)
                .build();
        articleMapper.insert(articleDO);

        // 2. 处理标签
        saveArticleTags(articleDO.getId(), publishArticleReqVO.getTags());
        return Response.success();
    }

    @Override
    public PageResponse findArticlePageList(FindArticlePageListReqVO findArticlePageListReqVO) {
        Long current = findArticlePageListReqVO.getCurrent() == null ? 1L : findArticlePageListReqVO.getCurrent();
        Long size = findArticlePageListReqVO.getSize() == null ? 10L : findArticlePageListReqVO.getSize();

        Page<ArticleDO> page = new Page<>(current, size);
        LambdaQueryWrapper<ArticleDO> wrapper = new LambdaQueryWrapper<>();

        String title = findArticlePageListReqVO.getTitle();
        LocalDate startDate = null;
        LocalDate endDate = null;
        if (StringUtils.isNotBlank(findArticlePageListReqVO.getStartDate())) {
            startDate = LocalDate.parse(findArticlePageListReqVO.getStartDate());
        }
        if (StringUtils.isNotBlank(findArticlePageListReqVO.getEndDate())) {
            endDate = LocalDate.parse(findArticlePageListReqVO.getEndDate());
        }
        wrapper
                .like(StringUtils.isNotBlank(title), ArticleDO::getTitle, title)
                .ge(Objects.nonNull(startDate), ArticleDO::getCreateTime, startDate)
                .le(Objects.nonNull(endDate), ArticleDO::getCreateTime, endDate)
                .orderByDesc(ArticleDO::getCreateTime);

        Page<ArticleDO> articleDOPage = articleMapper.selectPage(page, wrapper);
        List<ArticleDO> records = articleDOPage.getRecords();

        // 加载分类和标签
        Map<Long, String> categoryMap = new HashMap<>();
        List<CategoryDO> categories = categoryMapper.selectList(null);
        if (!CollectionUtils.isEmpty(categories)) {
            categoryMap = categories.stream().collect(Collectors.toMap(CategoryDO::getId, CategoryDO::getName, (a, b) -> a));
        }

        List<FindArticlePageListRspVO> vos = new ArrayList<>();
        if (!CollectionUtils.isEmpty(records)) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            for (ArticleDO a : records) {
                List<String> tagNames = getTagNamesByArticleId(a.getId());
                vos.add(FindArticlePageListRspVO.builder()
                        .id(a.getId())
                        .title(a.getTitle())
                        .cover(a.getCover())
                        .summary(a.getSummary())
                        .categoryId(a.getCategoryId())
                        .categoryName(categoryMap.get(a.getCategoryId()))
                        .tags(tagNames)
                        .readNum(a.getReadNum() == null ? 0 : a.getReadNum())
                        .status(a.getStatus())
                        .createTime(a.getCreateTime() != null ? a.getCreateTime().format(formatter) : null)
                        .updateTime(a.getUpdateTime() != null ? a.getUpdateTime().format(formatter) : null)
                        .build());
            }
        }
        return PageResponse.success(articleDOPage, vos);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Response deleteArticle(DeleteArticleReqVO deleteArticleReqVO) {
        Long id = deleteArticleReqVO.getId();
        articleMapper.deleteById(id);
        articleTagMapper.deleteByArticleId(id);
        return Response.success();
    }

    @Override
    public Response findArticleDetail(FindArticleDetailReqVO findArticleDetailReqVO) {
        Long id = findArticleDetailReqVO.getId();
        ArticleDO articleDO = articleMapper.selectById(id);
        if (Objects.isNull(articleDO)) {
            return Response.fail();
        }
        List<String> tagNames = getTagNamesByArticleId(id);
        com.quanxiaoha.weblog.admin.model.vo.article.FindArticleDetailRspVO rspVO =
                com.quanxiaoha.weblog.admin.model.vo.article.FindArticleDetailRspVO.builder()
                        .id(articleDO.getId())
                        .title(articleDO.getTitle())
                        .cover(articleDO.getCover())
                        .summary(articleDO.getSummary())
                        .content(articleDO.getContent())
                        .categoryId(articleDO.getCategoryId())
                        .tags(tagNames)
                        .build();
        return Response.success(rspVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Response updateArticle(UpdateArticleReqVO updateArticleReqVO) {
        ArticleDO articleDO = ArticleDO.builder()
                .id(updateArticleReqVO.getId())
                .title(updateArticleReqVO.getTitle())
                .cover(updateArticleReqVO.getCover())
                .summary(updateArticleReqVO.getSummary())
                .content(updateArticleReqVO.getContent())
                .categoryId(updateArticleReqVO.getCategoryId())
                .updateTime(LocalDateTime.now())
                .build();
        articleMapper.updateById(articleDO);

        // 删除旧标签关联
        articleTagMapper.deleteByArticleId(updateArticleReqVO.getId());
        // 保存新标签
        saveArticleTags(updateArticleReqVO.getId(), updateArticleReqVO.getTags());
        return Response.success();
    }

    /**
     * 保存文章的标签关联
     */
    private void saveArticleTags(Long articleId, List<String> tagNames) {
        if (CollectionUtils.isEmpty(tagNames)) {
            return;
        }
        for (String name : tagNames) {
            if (StringUtils.isBlank(name)) continue;
            name = name.trim();
            // 查找已存在的标签
            LambdaQueryWrapper<TagDO> tagWrapper = new LambdaQueryWrapper<>();
            tagWrapper.eq(TagDO::getName, name);
            TagDO existTag = tagMapper.selectOne(tagWrapper);
            Long tagId;
            if (Objects.isNull(existTag)) {
                TagDO newTag = TagDO.builder()
                        .name(name)
                        .createTime(LocalDateTime.now())
                        .updateTime(LocalDateTime.now())
                        .isDeleted(false)
                        .build();
                tagMapper.insert(newTag);
                tagId = newTag.getId();
            } else {
                tagId = existTag.getId();
            }
            // 保存关联
            ArticleTagDO rel = ArticleTagDO.builder()
                    .articleId(articleId)
                    .tagId(tagId)
                    .createTime(LocalDateTime.now())
                    .updateTime(LocalDateTime.now())
                    .isDeleted(false)
                    .build();
            try {
                articleTagMapper.insert(rel);
            } catch (Exception e) {
                log.warn("文章标签关联已存在 articleId={}, tagId={}", articleId, tagId);
            }
        }
    }

    private List<String> getTagNamesByArticleId(Long articleId) {
        List<ArticleTagDO> rels = articleTagMapper.selectByArticleId(articleId);
        if (CollectionUtils.isEmpty(rels)) {
            return new ArrayList<>();
        }
        List<Long> tagIds = rels.stream().map(ArticleTagDO::getTagId).collect(Collectors.toList());
        List<TagDO> tags = tagMapper.selectBatchIds(tagIds);
        if (CollectionUtils.isEmpty(tags)) {
            return new ArrayList<>();
        }
        return tags.stream().map(TagDO::getName).collect(Collectors.toList());
    }
}
