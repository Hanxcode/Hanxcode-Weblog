package com.quanxiaoha.weblog.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.quanxiaoha.weblog.admin.model.vo.tag.AddTagReqVO;
import com.quanxiaoha.weblog.admin.model.vo.tag.DeleteTagReqVO;
import com.quanxiaoha.weblog.admin.model.vo.tag.FindTagPageListReqVO;
import com.quanxiaoha.weblog.admin.model.vo.tag.FindTagPageListRspVO;
import com.quanxiaoha.weblog.admin.model.vo.tag.SearchTagReqVO;
import com.quanxiaoha.weblog.admin.service.AdminTagService;
import com.quanxiaoha.weblog.common.domain.dos.TagDO;
import com.quanxiaoha.weblog.common.domain.mapper.TagMapper;
import com.quanxiaoha.weblog.common.model.vo.SelectRspVO;
import com.quanxiaoha.weblog.common.utils.PageResponse;
import com.quanxiaoha.weblog.common.utils.Response;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AdminTagServiceImpl implements AdminTagService {

    @Autowired
    private TagMapper tagMapper;

    @Override
    public Response addTags(AddTagReqVO addTagReqVO) {
        List<TagDO> tagDOS = addTagReqVO.getTags()
                .stream()
                .map(tagName -> TagDO.builder()
                        .name(tagName.trim())
                        .createTime(java.time.LocalDateTime.now())
                        .updateTime(java.time.LocalDateTime.now())
                        .isDeleted(false)
                        .build())
                .collect(Collectors.toList());

        try {
            for (TagDO tag : tagDOS) {
                LambdaQueryWrapper<TagDO> dup = new LambdaQueryWrapper<>();
                dup.eq(TagDO::getName, tag.getName());
                Long cnt = tagMapper.selectCount(dup);
                if (cnt == null || cnt == 0) {
                    tagMapper.insert(tag);
                }
            }
        } catch (Exception e) {
            log.warn("部分标签已存在，忽略重复", e);
        }
        return Response.success();
    }

    @Override
    public PageResponse findTagPageList(FindTagPageListReqVO findTagPageListReqVO) {
        Long current = findTagPageListReqVO.getCurrent() == null ? 1L : findTagPageListReqVO.getCurrent();
        Long size = findTagPageListReqVO.getSize() == null ? 10L : findTagPageListReqVO.getSize();

        Page<TagDO> page = new Page<>(current, size);

        LambdaQueryWrapper<TagDO> wrapper = new LambdaQueryWrapper<>();
        String name = findTagPageListReqVO.getName();
        LocalDate startDate = null;
        LocalDate endDate = null;
        if (StringUtils.isNotBlank(findTagPageListReqVO.getStartDate())) {
            startDate = LocalDate.parse(findTagPageListReqVO.getStartDate());
        }
        if (StringUtils.isNotBlank(findTagPageListReqVO.getEndDate())) {
            endDate = LocalDate.parse(findTagPageListReqVO.getEndDate());
        }

        wrapper
                .like(StringUtils.isNotBlank(name), TagDO::getName, name)
                .ge(Objects.nonNull(startDate), TagDO::getCreateTime, startDate)
                .le(Objects.nonNull(endDate), TagDO::getCreateTime, endDate)
                .orderByDesc(TagDO::getCreateTime);

        Page<TagDO> tagDOPage = tagMapper.selectPage(page, wrapper);
        List<TagDO> records = tagDOPage.getRecords();

        List<FindTagPageListRspVO> vos = null;
        if (!CollectionUtils.isEmpty(records)) {
            vos = records.stream().map(tagDO -> FindTagPageListRspVO.builder()
                    .id(tagDO.getId())
                    .name(tagDO.getName())
                    .createTime(tagDO.getCreateTime())
                    .build()).collect(Collectors.toList());
        }

        return PageResponse.success(tagDOPage, vos);
    }

    @Override
    public Response deleteTag(DeleteTagReqVO deleteTagReqVO) {
        Long id = deleteTagReqVO.getId();
        tagMapper.deleteById(id);
        return Response.success();
    }

    @Override
    public Response searchTags(SearchTagReqVO searchTagReqVO) {
        LambdaQueryWrapper<TagDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(TagDO::getId, TagDO::getName);
        if (StringUtils.isNotBlank(searchTagReqVO.getKey())) {
            wrapper.like(TagDO::getName, searchTagReqVO.getKey().trim());
        }
        wrapper.orderByDesc(TagDO::getCreateTime);
        List<TagDO> tagDOS = tagMapper.selectList(wrapper);

        List<SelectRspVO> vos = tagDOS.stream()
                .map(tagDO -> SelectRspVO.builder()
                        .label(tagDO.getName())
                        .value(tagDO.getId())
                        .build())
                .collect(Collectors.toList());
        return Response.success(vos);
    }

    @Override
    public Response findTagSelectList() {
        List<TagDO> tagDOS = tagMapper.selectList(null);
        List<SelectRspVO> vos = tagDOS.stream()
                .map(tagDO -> SelectRspVO.builder()
                        .label(tagDO.getName())
                        .value(tagDO.getId())
                        .build())
                .collect(Collectors.toList());
        return Response.success(vos);
    }
}
