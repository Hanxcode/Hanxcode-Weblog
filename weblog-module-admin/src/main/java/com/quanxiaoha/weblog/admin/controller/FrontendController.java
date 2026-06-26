package com.quanxiaoha.weblog.admin.controller;

import com.quanxiaoha.weblog.admin.model.vo.blogsetting.FindBlogSettingsDetailRspVO;
import com.quanxiaoha.weblog.admin.service.AdminBlogSettingsService;
import com.quanxiaoha.weblog.admin.service.FrontendService;
import com.quanxiaoha.weblog.common.utils.PageResponse;
import com.quanxiaoha.weblog.common.utils.Response;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("")
@Api(tags = "前台接口")
public class FrontendController {

    @Autowired
    private FrontendService frontendService;

    @Autowired
    private AdminBlogSettingsService blogSettingsService;

    // ===== 分类 =====
    @PostMapping("/category/list")
    public Response categoryList(@RequestBody(required = false) Map<String, Object> data) {
        return frontendService.findCategoryList();
    }

    @PostMapping("/category/article/list")
    public PageResponse categoryArticleList(@RequestBody Map<String, Object> data) {
        Long id = data.get("id") == null ? null : Long.valueOf(data.get("id").toString());
        Long current = data.get("current") == null ? 1L : Long.valueOf(data.get("current").toString());
        Long size = data.get("size") == null ? 10L : Long.valueOf(data.get("size").toString());
        return frontendService.findCategoryArticlePageList(id, current, size);
    }

    // ===== 标签 =====
    @PostMapping("/tag/list")
    public Response tagList(@RequestBody(required = false) Map<String, Object> data) {
        return frontendService.findTagList();
    }

    @PostMapping("/tag/article/list")
    public PageResponse tagArticleList(@RequestBody Map<String, Object> data) {
        Long id = data.get("id") == null ? null : Long.valueOf(data.get("id").toString());
        Long current = data.get("current") == null ? 1L : Long.valueOf(data.get("current").toString());
        Long size = data.get("size") == null ? 10L : Long.valueOf(data.get("size").toString());
        return frontendService.findTagArticlePageList(id, current, size);
    }

    // ===== 文章 =====
    @PostMapping("/article/list")
    public PageResponse articleList(@RequestBody Map<String, Object> data) {
        Long current = data.get("current") == null ? 1L : Long.valueOf(data.get("current").toString());
        Long size = data.get("size") == null ? 10L : Long.valueOf(data.get("size").toString());
        return frontendService.findArticlePageList(current, size);
    }

    @PostMapping("/article/detail")
    public Response articleDetail(@RequestBody Map<String, Object> data) {
        Long id = data.get("articleId") == null ? null : Long.valueOf(data.get("articleId").toString());
        if (id == null && data.get("id") != null) {
            id = Long.valueOf(data.get("id").toString());
        }
        return frontendService.findArticleDetail(id);
    }

    // ===== 归档 =====
    @PostMapping("/archive/list")
    public PageResponse archiveList(@RequestBody Map<String, Object> data) {
        Long current = data.get("current") == null ? 1L : Long.valueOf(data.get("current").toString());
        Long size = data.get("size") == null ? 10L : Long.valueOf(data.get("size").toString());
        return frontendService.findArchivePageList(current, size);
    }

    // ===== 博客设置 =====
    @PostMapping("/blog/settings/detail")
    public Response blogSettingsDetail() {
        Response r = blogSettingsService.findDetail();
        if (r != null && r.getData() instanceof FindBlogSettingsDetailRspVO) {
            return r;
        }
        return r;
    }
}
