package org.ruoyi.education.file;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 附件存储配置（edu.file.*）
 */
@Data
@Component
@ConfigurationProperties(prefix = "edu.file")
public class EduFileProperties {

    /** 附件存储根目录（相对路径基于应用工作目录） */
    private String baseDir = "./edu-files";

    /** 单文件大小上限（MB） */
    private long maxSizeMb = 50;

    /** 允许上传的扩展名白名单（逗号分隔） */
    private String allowedExts = "doc,docx,pdf,txt,md,zip,rar,7z,png,jpg,jpeg,gif,bmp,xlsx,xls,pptx,ppt,c,cpp,h,java,py";
}
