package org.ruoyi.education.service;

import jakarta.servlet.http.HttpServletResponse;
import org.ruoyi.education.domain.vo.EduAttachmentVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 附件服务（教师作业要求附件 / 学生提交附件共用）
 */
public interface IEduAttachmentService {

    /**
     * 上传附件（本地磁盘存储，返回元数据含附件ID）
     */
    EduAttachmentVo upload(MultipartFile file);

    /**
     * 按ID串（逗号分隔）批量查询附件信息，保持传入顺序
     */
    List<EduAttachmentVo> listByIds(String ids);

    /**
     * 下载附件
     */
    void download(Long id, HttpServletResponse response);
}
