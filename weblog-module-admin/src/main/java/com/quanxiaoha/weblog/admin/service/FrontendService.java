package com.quanxiaoha.weblog.admin.service;

import com.quanxiaoha.weblog.admin.model.vo.frontend.FrontendArticleVO;
import com.quanxiaoha.weblog.admin.model.vo.frontend.FrontendArchiveVO;
import com.quanxiaoha.weblog.admin.model.vo.frontend.FrontendCategoryVO;
import com.quanxiaoha.weblog.admin.model.vo.frontend.FrontendTagDetailVO;
import com.quanxiaoha.weblog.common.utils.PageResponse;
import com.quanxiaoha.weblog.common.utils.Response;

import java.util.List;

public interface FrontendService {

    /**
     * 前台分类列表
     */
    Response findCategoryList();

    /**
     * 前台分类下的文章分页
     */
    PageResponse findCategoryArticlePageList(Long categoryId, Long current, Long size);

    /**
     * 前台标签列表
     */
    Response findTagList();

    /**
     * 前台标签下的文章分页
     */
    PageResponse findTagArticlePageList(Long tagId, Long current, Long size);

    /**
     * 前台文章分页
     */
    PageResponse findArticlePageList(Long current, Long size);

    /**
     * 前台文章详情
     */
    Response findArticleDetail(Long articleId);

    /**
     * 前台归档分页
     */
    PageResponse findArchivePageList(Long current, Long size);
}
