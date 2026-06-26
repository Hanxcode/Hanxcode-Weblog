package com.quanxiaoha.weblog.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.quanxiaoha.weblog.admin.model.vo.blogsetting.FindBlogSettingsDetailRspVO;
import com.quanxiaoha.weblog.admin.model.vo.blogsetting.UpdateBlogSettingsReqVO;
import com.quanxiaoha.weblog.admin.service.AdminBlogSettingsService;
import com.quanxiaoha.weblog.common.domain.dos.BlogSettingDO;
import com.quanxiaoha.weblog.common.domain.mapper.BlogSettingMapper;
import com.quanxiaoha.weblog.common.utils.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class AdminBlogSettingsServiceImpl implements AdminBlogSettingsService {

    @Autowired
    private BlogSettingMapper blogSettingMapper;

    @Override
    public Response findDetail() {
        BlogSettingDO setting = getOrInit();
        FindBlogSettingsDetailRspVO vo = FindBlogSettingsDetailRspVO.builder()
                .blogName(setting.getBlogName())
                .author(setting.getAuthor())
                .introduction(setting.getIntroduction())
                .avatar(setting.getAvatar())
                .github(setting.getGithub())
                .gitee(setting.getGitee())
                .email(setting.getEmail())
                .csdn(setting.getCsdn())
                .zhihu(setting.getZhihu())
                .juejin(setting.getJuejin())
                .copyright(setting.getCopyright())
                .updateTime(setting.getUpdateTime())
                .build();
        return Response.success(vo);
    }

    @Override
    public Response updateSettings(UpdateBlogSettingsReqVO req) {
        BlogSettingDO setting = getOrInit();
        setting.setBlogName(req.getBlogName());
        setting.setAuthor(req.getAuthor());
        setting.setIntroduction(req.getIntroduction());
        setting.setAvatar(req.getAvatar());
        setting.setGithub(req.getGithub());
        setting.setGitee(req.getGitee());
        setting.setEmail(req.getEmail());
        setting.setCsdn(req.getCsdn());
        setting.setZhihu(req.getZhihu());
        setting.setJuejin(req.getJuejin());
        setting.setCopyright(req.getCopyright());
        setting.setUpdateTime(LocalDateTime.now());
        blogSettingMapper.updateById(setting);
        return Response.success();
    }

    private BlogSettingDO getOrInit() {
        LambdaQueryWrapper<BlogSettingDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.last("LIMIT 1");
        BlogSettingDO setting = blogSettingMapper.selectOne(wrapper);
        if (Objects.isNull(setting)) {
            setting = BlogSettingDO.builder()
                    .blogName("Hanxcode的博客")
                    .author("Hanxcode")
                    .introduction("Stay hungry, stay foolish.")
                    .avatar("/avatar.jpg?v=2")
                    .github("https://github.com/")
                    .gitee("https://gitee.com/")
                    .email("hanxcode@example.com")
                    .csdn("https://blog.csdn.net/")
                    .zhihu("https://www.zhihu.com/")
                    .juejin("https://juejin.cn/")
                    .copyright("Copyright © " + LocalDateTime.now().getYear() + " Hanxcode")
                    .createTime(LocalDateTime.now())
                    .updateTime(LocalDateTime.now())
                    .build();
            blogSettingMapper.insert(setting);
        }
        return setting;
    }
}
