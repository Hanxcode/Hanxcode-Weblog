package com.quanxiaoha.weblog.admin.model.vo.blogsetting;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "更新博客设置 VO")
public class UpdateBlogSettingsReqVO {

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
}
