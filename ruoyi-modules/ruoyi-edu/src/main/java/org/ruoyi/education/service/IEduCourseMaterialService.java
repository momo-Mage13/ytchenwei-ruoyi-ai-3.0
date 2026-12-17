package org.ruoyi.education.service;

import org.ruoyi.education.domain.bo.EduCourseMaterialBo;
import org.ruoyi.education.domain.vo.EduCourseMaterialVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 课程配套资料服务（课件/教案/教材，可选同步入课程知识库）
 */
public interface IEduCourseMaterialService {

    /** 课程资料列表（含附件元数据） */
    List<EduCourseMaterialVo> listByCourse(Long courseId);

    /** 新增资料：先落附件，再写资料记录；syncKb=true 时解析入课程知识库 */
    Boolean add(EduCourseMaterialBo bo, MultipartFile file, Boolean syncKb);

    /** 批量删除资料 */
    Boolean removeByIds(List<Long> ids);
}
