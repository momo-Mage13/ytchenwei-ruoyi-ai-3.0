package org.ruoyi.chat.controller.teaching;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.stp.StpUtil;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.domain.R;
import org.ruoyi.common.core.validate.AddGroup;
import org.ruoyi.common.satoken.utils.LoginHelper;
import org.ruoyi.common.web.core.BaseController;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.domain.bo.KnowledgeAttachBo;
import org.ruoyi.domain.bo.KnowledgeFragmentBo;
import org.ruoyi.domain.bo.KnowledgeInfoBo;
import org.ruoyi.domain.bo.KnowledgeInfoUploadBo;
import org.ruoyi.domain.vo.KnowledgeAttachVo;
import org.ruoyi.domain.vo.KnowledgeFragmentVo;
import org.ruoyi.domain.vo.KnowledgeInfoVo;
import org.ruoyi.service.IKnowledgeAttachService;
import org.ruoyi.service.IKnowledgeFragmentService;
import org.ruoyi.service.IKnowledgeInfoService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

/**
 * 教学管理-知识库管理。
 */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/teaching/knowledge")
public class TeachingKnowledgeController extends BaseController {

    private final IKnowledgeInfoService knowledgeInfoService;
    private final IKnowledgeAttachService attachService;
    private final IKnowledgeFragmentService fragmentService;

    @SaCheckPermission("teaching:knowledge:list")
    @GetMapping("/list")
    public TableDataInfo<KnowledgeInfoVo> list(KnowledgeInfoBo bo, PageQuery pageQuery) {
        ensureLogin();
        if (!Objects.equals(LoginHelper.getUserId(), 1L)) {
            bo.setUid(LoginHelper.getUserId());
        }
        return knowledgeInfoService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("teaching:knowledge:add")
    @PostMapping("/save")
    public R<Void> save(@Validated(AddGroup.class) @RequestBody KnowledgeInfoBo bo) {
        ensureLogin();
        knowledgeInfoService.saveOne(bo);
        return R.ok();
    }

    @SaCheckPermission("teaching:knowledge:remove")
    @PostMapping("/remove/{kid}")
    public R<Void> remove(@PathVariable String kid) {
        ensureLogin();
        knowledgeInfoService.removeKnowledge(kid);
        return R.ok();
    }

    @SaCheckPermission("teaching:knowledge:list")
    @GetMapping("/detail/{kid}")
    public TableDataInfo<KnowledgeAttachVo> detail(KnowledgeAttachBo bo, PageQuery pageQuery, @PathVariable String kid) {
        bo.setKid(kid);
        return attachService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("teaching:knowledge:upload")
    @PostMapping("/attach/upload")
    public R<String> upload(KnowledgeInfoUploadBo bo) throws Exception {
        ensureLogin();
        knowledgeInfoService.upload(bo);
        return R.ok("上传成功");
    }

    @SaCheckPermission("teaching:knowledge:remove")
    @PostMapping("/attach/remove/{kid}")
    public R<Void> removeAttach(@NotBlank(message = "主键不能为空") @PathVariable String kid) {
        ensureLogin();
        attachService.removeKnowledgeAttach(kid);
        return R.ok();
    }

    @SaCheckPermission("teaching:knowledge:list")
    @GetMapping("/attach/info/{id}")
    public R<KnowledgeAttachVo> attachInfo(@NotNull(message = "主键不能为空") @PathVariable Long id) {
        ensureLogin();
        return R.ok(attachService.queryById(id));
    }

    @SaCheckPermission("teaching:knowledge:list")
    @GetMapping("/fragment/list/{docId}")
    public TableDataInfo<KnowledgeFragmentVo> fragmentList(KnowledgeFragmentBo bo, PageQuery pageQuery, @PathVariable String docId) {
        bo.setDocId(docId);
        return fragmentService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("teaching:knowledge:add")
    @PostMapping("/edit")
    public R<Void> edit(@RequestBody KnowledgeInfoBo bo) {
        ensureLogin();
        return toAjax(knowledgeInfoService.updateByBo(bo));
    }

    private void ensureLogin() {
        if (!StpUtil.isLogin()) {
            throw new SecurityException("请先登录");
        }
    }
}
