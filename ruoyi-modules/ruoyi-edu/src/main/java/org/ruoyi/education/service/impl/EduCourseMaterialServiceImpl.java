package org.ruoyi.education.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.exception.ServiceException;
import org.ruoyi.common.core.utils.MapstructUtils;
import org.ruoyi.education.domain.EduAttachment;
import org.ruoyi.education.domain.EduCourseMaterial;
import org.ruoyi.education.domain.bo.EduCourseMaterialBo;
import org.ruoyi.education.domain.vo.EduAttachmentVo;
import org.ruoyi.education.domain.vo.EduCourseMaterialVo;
import org.ruoyi.education.mapper.EduAttachmentMapper;
import org.ruoyi.education.mapper.EduCourseMaterialMapper;
import org.ruoyi.education.service.IEduAttachmentService;
import org.ruoyi.education.service.IEduCourseKbService;
import org.ruoyi.education.service.IEduCourseMaterialService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 课程配套资料：附件落盘 + 资料记录 + 可选同步知识库
 */
@RequiredArgsConstructor
@Service
public class EduCourseMaterialServiceImpl implements IEduCourseMaterialService {

    private final EduCourseMaterialMapper baseMapper;
    private final EduAttachmentMapper attachmentMapper;
    private final IEduAttachmentService attachmentService;
    private final IEduCourseKbService courseKbService;

    @Override
    public List<EduCourseMaterialVo> listByCourse(Long courseId) {
        List<EduCourseMaterial> list = baseMapper.selectList(
                Wrappers.<EduCourseMaterial>lambdaQuery()
                        .eq(EduCourseMaterial::getCourseId, courseId)
                        .orderByAsc(EduCourseMaterial::getSort)
                        .orderByDesc(EduCourseMaterial::getId));
        if (list.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> attachIds = list.stream().map(EduCourseMaterial::getAttachmentId).filter(Objects::nonNull).toList();
        Map<Long, EduAttachment> attachMap = attachIds.isEmpty()
                ? Collections.emptyMap()
                : attachmentMapper.selectByIds(attachIds).stream()
                        .collect(Collectors.toMap(EduAttachment::getId, Function.identity(), (a, b) -> a));
        return list.stream().map(m -> {
            EduCourseMaterialVo vo = MapstructUtils.convert(m, EduCourseMaterialVo.class);
            if (vo != null && vo.getAttachmentId() != null) {
                EduAttachment attach = attachMap.get(vo.getAttachmentId());
                if (attach != null) {
                    vo.setFileName(attach.getOriginalName());
                    vo.setFileSize(attach.getFileSize());
                    vo.setContentType(attach.getContentType());
                }
            }
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean add(EduCourseMaterialBo bo, MultipartFile file, Boolean syncKb) {
        if (file == null || file.isEmpty()) {
            throw new ServiceException("请选择要上传的资料文件");
        }
        EduAttachmentVo attach = attachmentService.upload(file);
        bo.setAttachmentId(attach.getId());
        EduCourseMaterial add = MapstructUtils.convert(bo, EduCourseMaterial.class);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag && Boolean.TRUE.equals(syncKb)) {
            // 知识库解析失败不回滚资料本身，只提示
            courseKbService.syncDocument(bo.getCourseId(), file);
        }
        return flag;
    }

    @Override
    public Boolean removeByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        return baseMapper.deleteByIds(ids) > 0;
    }
}
