package org.ruoyi.education.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.exception.ServiceException;
import org.ruoyi.common.core.utils.StringUtils;
import org.ruoyi.common.satoken.utils.LoginHelper;
import org.ruoyi.domain.KnowledgeAttach;
import org.ruoyi.domain.KnowledgeFragment;
import org.ruoyi.domain.bo.KnowledgeInfoBo;
import org.ruoyi.domain.vo.KnowledgeInfoVo;
import org.ruoyi.mapper.KnowledgeAttachMapper;
import org.ruoyi.mapper.KnowledgeFragmentMapper;
import org.ruoyi.service.IKnowledgeInfoService;
import org.ruoyi.education.service.IEduCourseKbService;
import org.ruoyi.system.domain.EduCourse;
import org.ruoyi.system.mapper.EduCourseMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 课程知识库：每门课懒初始化一个 knowledge_info，上传文档解析入库（kid 统一用数字 id 字符串）
 */
@RequiredArgsConstructor
@Service
public class EduCourseKbServiceImpl implements IEduCourseKbService {

    /** 可解析入知识库的扩展名（与 ResourceLoaderFactory 支持的加载器对齐，ppt/图片不支持） */
    private static final Set<String> SUPPORTED_EXTS = Set.of(
            "txt", "md", "pdf", "doc", "docx", "xls", "xlsx", "csv", "json", "log", "xml",
            "c", "h", "cpp", "java", "py");

    private final EduCourseMapper courseMapper;
    private final IKnowledgeInfoService knowledgeInfoService;
    private final KnowledgeAttachMapper attachMapper;
    private final KnowledgeFragmentMapper fragmentMapper;

    @Override
    public KnowledgeInfoVo ensureKnowledgeBase(Long courseId) {
        EduCourse course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new ServiceException("课程不存在");
        }
        if (course.getKnowledgeId() != null) {
            KnowledgeInfoVo existing = knowledgeInfoService.queryById(course.getKnowledgeId());
            if (existing != null) {
                return existing;
            }
        }
        KnowledgeInfoBo bo = new KnowledgeInfoBo();
        bo.setKid(RandomUtil.randomString(10));
        bo.setUid(LoginHelper.getUserId());
        bo.setKname(course.getCourseName() + "课程知识库");
        bo.setShare(1);
        bo.setDescription("课程《" + course.getCourseName() + "》配套知识库：课件/教案/教材解析入库，供智能答疑与知识图谱使用");
        bo.setRetrieveLimit(5L);
        bo.setTextBlockSize(512L);
        bo.setOverlapChar(30L);
        bo.setVectorModelName("milvus");
        bo.setSystemPrompt("你是《" + course.getCourseName() + "》课程助教，请依据参考资料用中文清晰、准确地作答。");
        if (!Boolean.TRUE.equals(knowledgeInfoService.insertByBo(bo)) || bo.getId() == null) {
            throw new ServiceException("课程知识库创建失败，请稍后重试");
        }
        EduCourse update = new EduCourse();
        update.setId(courseId);
        update.setKnowledgeId(bo.getId());
        courseMapper.updateById(update);
        return knowledgeInfoService.queryById(bo.getId());
    }

    @Override
    public Map<String, Object> kbInfo(Long courseId) {
        Map<String, Object> info = new LinkedHashMap<>();
        EduCourse course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new ServiceException("课程不存在");
        }
        info.put("courseId", courseId);
        info.put("knowledgeId", null);
        info.put("kname", null);
        info.put("docCount", 0L);
        info.put("fragmentCount", 0L);
        if (course.getKnowledgeId() == null) {
            return info;
        }
        KnowledgeInfoVo kb = knowledgeInfoService.queryById(course.getKnowledgeId());
        if (kb == null) {
            return info;
        }
        List<String> kids = kidKeys(kb);
        info.put("knowledgeId", kb.getId());
        info.put("kname", kb.getKname());
        info.put("description", kb.getDescription());
        info.put("docCount", attachMapper.selectCount(
                Wrappers.<KnowledgeAttach>lambdaQuery().in(KnowledgeAttach::getKid, kids)));
        info.put("fragmentCount", fragmentMapper.selectCount(
                Wrappers.<KnowledgeFragment>lambdaQuery().in(KnowledgeFragment::getKid, kids)));
        return info;
    }

    @Override
    public KnowledgeInfoVo kbLookup(Long knowledgeId) {
        return knowledgeInfoService.queryById(knowledgeId);
    }

    @Override
    public void syncDocument(Long courseId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ServiceException("请选择要上传的文档");
        }
        String name = file.getOriginalFilename();
        String ext = StringUtils.isBlank(name) || !name.contains(".")
                ? ""
                : name.substring(name.lastIndexOf('.') + 1).toLowerCase();
        if (!SUPPORTED_EXTS.contains(ext)) {
            throw new ServiceException("该文件类型（." + ext + "）不支持解析入知识库，支持：txt/md/pdf/doc(x)/xls(x)/csv/json 等");
        }
        KnowledgeInfoVo kb = ensureKnowledgeBase(courseId);
        try {
            knowledgeInfoService.storeContent(file, String.valueOf(kb.getId()));
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("文档解析入库失败：" + e.getMessage());
        }
    }

    /** 兼容两种片段键：数字 id 字符串（页面上传）与 varchar kid（历史种子） */
    public static List<String> kidKeys(KnowledgeInfoVo kb) {
        String numeric = String.valueOf(kb.getId());
        return kb.getKid() != null && !kb.getKid().equals(numeric)
                ? Arrays.asList(numeric, kb.getKid())
                : List.of(numeric);
    }
}
