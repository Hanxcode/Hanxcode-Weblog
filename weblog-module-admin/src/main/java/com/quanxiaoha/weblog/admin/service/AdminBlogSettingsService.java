package com.quanxiaoha.weblog.admin.service;

import com.quanxiaoha.weblog.admin.model.vo.blogsetting.UpdateBlogSettingsReqVO;
import com.quanxiaoha.weblog.common.utils.Response;

public interface AdminBlogSettingsService {

    Response findDetail();

    Response updateSettings(UpdateBlogSettingsReqVO updateBlogSettingsReqVO);
}
