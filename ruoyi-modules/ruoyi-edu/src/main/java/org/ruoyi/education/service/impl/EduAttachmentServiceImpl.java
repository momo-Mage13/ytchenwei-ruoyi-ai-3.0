package org.ruoyi.education.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.exception.ServiceException;
import org.ruoyi.common.core.utils.StringUtils;
import org.ruoyi.common.core.utils.file.FileUtils;
import org.ruoyi.common.satoken.utils.LoginHelper;
import org.ruoyi.education.domain.EduAttachment;
import org.ruoyi.education.domain.vo.EduAttachmentVo;
import org.ruoyi.education.file.EduFileProperties;
import org.ruoyi.education.mapper.EduAttachmentMapper;
import org.ruoyi.education.service.IEduAttachmentService;
import org.ruoyi.common.core.utils.MapstructUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class EduAttachmentServiceImpl extends ServiceImpl<EduAttachmentMapper, EduAttachment>
    implements IEduAttachmentService {

    private final EduFileProperties properties;

    @Override
    public EduAttachmentVo upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ServiceException("上传文件不能为空");
        }
        String originalName = StringUtils.defaultIfBlank(
            file.getOriginalFilename(), "unnamed");
        // 防目录穿越：仅保留文件名部分
        originalName = originalName.replace("\\", "/");
        originalName = originalName.substring(originalName.lastIndexOf('/') + 1);

        String ext = getExtension(originalName);
        List<String> allowed = Arrays.stream(properties.getAllowedExts().split(","))
            .map(String::trim).map(s -> s.toLowerCase(Locale.ROOT)).toList();
        if (!allowed.contains(ext)) {
            throw new ServiceException("不支持的文件类型 ." + ext + "，允许：" + properties.getAllowedExts());
        }
        if (file.getSize() > properties.getMaxSizeMb() * 1024 * 1024) {
            throw new ServiceException("文件超过大小上限 " + properties.getMaxSizeMb() + "MB");
        }

        String monthDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        String storedName = monthDir + "/" + UUID.randomUUID() + (ext.isEmpty() ? "" : "." + ext);
        Path target = Paths.get(properties.getBaseDir(), storedName);
        try {
            Files.createDirectories(target.getParent());
            try (var in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new ServiceException("附件保存失败：" + e.getMessage());
        }

        EduAttachment attachment = new EduAttachment();
        attachment.setOriginalName(originalName);
        attachment.setStoredName(storedName);
        attachment.setFileSize(file.getSize());
        attachment.setContentType(file.getContentType());
        attachment.setUploadBy(LoginHelper.getUserId());
        baseMapper.insert(attachment);
        return MapstructUtils.convert(attachment, EduAttachmentVo.class);
    }

    @Override
    public List<EduAttachmentVo> listByIds(String ids) {
        List<EduAttachmentVo> result = new ArrayList<>();
        if (StringUtils.isBlank(ids)) {
            return result;
        }
        List<Long> idList = Arrays.stream(ids.split(","))
            .map(String::trim).filter(StringUtils::isNotBlank)
            .filter(s -> s.matches("\\d+"))
            .map(Long::valueOf).toList();
        if (idList.isEmpty()) {
            return result;
        }
        // 保持传入顺序，便于前端按上传顺序展示
        var found = baseMapper.selectBatchIds(idList);
        for (Long id : idList) {
            found.stream().filter(a -> a.getId().equals(id)).findFirst().ifPresent(
                a -> result.add(MapstructUtils.convert(a, EduAttachmentVo.class)));
        }
        return result;
    }

    @Override
    public void download(Long id, HttpServletResponse response) {
        EduAttachment attachment = baseMapper.selectById(id);
        if (attachment == null) {
            throw new ServiceException("附件不存在");
        }
        Path path = Paths.get(properties.getBaseDir(), attachment.getStoredName()).normalize();
        // 二次校验仍在存储目录内（防stored_name被篡改后穿越）
        if (!path.startsWith(Paths.get(properties.getBaseDir()).normalize())) {
            throw new ServiceException("非法的附件路径");
        }
        File file = path.toFile();
        if (!file.isFile()) {
            throw new ServiceException("附件文件已丢失，请联系教师重新上传");
        }
        response.setContentType(StringUtils.defaultIfBlank(
            attachment.getContentType(), "application/octet-stream"));
        response.setContentLengthLong(file.length());
        FileUtils.setAttachmentResponseHeader(response, attachment.getOriginalName());
        try {
            Files.copy(path, response.getOutputStream());
        } catch (IOException e) {
            throw new ServiceException("附件下载失败：" + e.getMessage());
        }
    }

    private String getExtension(String filename) {
        int idx = filename.lastIndexOf('.');
        return idx < 0 ? "" : filename.substring(idx + 1).toLowerCase(Locale.ROOT);
    }
}
