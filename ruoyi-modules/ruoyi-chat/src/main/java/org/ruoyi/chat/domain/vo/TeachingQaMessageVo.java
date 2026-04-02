package org.ruoyi.chat.domain.vo;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class TeachingQaMessageVo {

    private Long id;

    private Long sessionId;

    private String role;

    private String content;

    private List<String> references;

    private Date createTime;
}

