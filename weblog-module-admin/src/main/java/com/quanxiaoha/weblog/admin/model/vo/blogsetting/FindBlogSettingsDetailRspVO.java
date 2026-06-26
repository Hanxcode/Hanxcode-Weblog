package com.quanxiaoha.weblog.admin.model.vo.blogsetting;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "博客设置详情 VO")
public class FindBlogSettingsDetailRspVO {

    private String blogName;

    private String author;

    private String introduction;

    private String avatar;

    private String github;

    private String gitee;

    private String email;

    private String csdn;

    private String zhihu;

    private String juejin;

    private String copyright;

    private LocalDateTime updateTime;
}
