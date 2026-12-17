package org.ruoyi.education.controller;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.domain.R;
import org.ruoyi.education.domain.vo.EduAttachmentVo;
import org.ruoyi.education.service.IEduAttachmentService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 作业附件（登录即可用：教师布置作业上传要求附件 / 学生提交作业上传源码包、文档、截图）
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/attachment")
public class EduAttachmentController {

    private final IEduAttachmentService attachmentService;

    /**
     * 上传附件（单文件，前端多文件循环调用）
     */
    @PostMapping("/upload")
    public R<EduAttachmentVo> upload(@RequestParam("file") MultipartFile file) {
        return R.ok(attachmentService.upload(file));
    }

    /**
     * 批量获取附件信息（ids为逗号分隔的附件ID）
     */
    @GetMapping("/list/{ids}")
    public R<List<EduAttachmentVo>> list(@NotBlank(message = "ids不能为空") @PathVariable String ids) {
        return R.ok(attachmentService.listByIds(ids));
    }

    /**
     * 下载附件
     */
    @GetMapping("/download/{id}")
    public void download(@NotNull(message = "ID不能为空") @PathVariable Long id, HttpServletResponse response) {
        attachmentService.download(id, response);
    }
}
