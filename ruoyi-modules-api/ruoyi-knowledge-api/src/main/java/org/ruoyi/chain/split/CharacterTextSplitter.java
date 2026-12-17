package org.ruoyi.chain.split;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.ruoyi.common.core.utils.StringUtils;
import org.ruoyi.domain.vo.KnowledgeInfoVo;
import org.ruoyi.service.IKnowledgeInfoService;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
@Slf4j
@Primary
public class CharacterTextSplitter implements TextSplitter {

    @Lazy
    @Resource
    private IKnowledgeInfoService knowledgeInfoService;

    @Override
    public List<String> split(String content, String kid) {
        // 从知识库表中获取配置（kid 非数字或库不存在时用默认值，避免历史数据导致切分失败）
        String knowledgeSeparator = null;
        int textBlockSize = 512;
        int overlapChar = 0;
        try {
            KnowledgeInfoVo knowledgeInfoVo = knowledgeInfoService.queryById(Long.valueOf(kid));
            if (knowledgeInfoVo != null) {
                knowledgeSeparator = knowledgeInfoVo.getKnowledgeSeparator();
                if (knowledgeInfoVo.getTextBlockSize() != null && knowledgeInfoVo.getTextBlockSize() > 0) {
                    textBlockSize = knowledgeInfoVo.getTextBlockSize();
                }
                if (knowledgeInfoVo.getOverlapChar() != null && knowledgeInfoVo.getOverlapChar() > 0) {
                    overlapChar = knowledgeInfoVo.getOverlapChar();
                }
            }
        } catch (NumberFormatException ignored) {
            // 历史种子库 kid 为随机串，走默认切分参数
        }
        List<String> chunkList = new ArrayList<>();
        if (StringUtils.isNotBlank(knowledgeSeparator) && content.contains(knowledgeSeparator)) {
            // 按自定义分隔符切分
            String[] chunks = content.split(knowledgeSeparator);
            chunkList.addAll(Arrays.asList(chunks));
        } else {
            int indexMin = 0;
            int len = content.length();
            int i = 0;
            int right = 0;
            while (true) {
                if (len > right) {
                    int begin = i * textBlockSize - overlapChar;
                    if (begin < indexMin) {
                        begin = indexMin;
                    }
                    int end = textBlockSize * (i + 1) + overlapChar;
                    if (end > len) {
                        end = len;
                    }
                    String chunk = content.substring(begin, end);
                    chunkList.add(chunk);
                    i++;
                    right = right + textBlockSize;
                } else {
                    break;
                }
            }
        }
        return chunkList;
    }
}
