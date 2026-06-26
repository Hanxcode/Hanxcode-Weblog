package com.quanxiaoha.weblog.common.domain.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.quanxiaoha.weblog.common.domain.dos.ArticleTagDO;

import java.util.List;

public interface ArticleTagMapper extends BaseMapper<ArticleTagDO> {

    default List<ArticleTagDO> selectByArticleId(Long articleId) {
        LambdaQueryWrapper<ArticleTagDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArticleTagDO::getArticleId, articleId);
        return selectList(wrapper);
    }

    default int deleteByArticleId(Long articleId) {
        LambdaQueryWrapper<ArticleTagDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ArticleTagDO::getArticleId, articleId);
        return delete(wrapper);
    }
}
