package org.ruoyi.education.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ruoyi.common.chat.deepseek.DeepSeekClient;
import org.ruoyi.common.core.exception.ServiceException;
import org.ruoyi.common.core.utils.MapstructUtils;
import org.ruoyi.common.core.utils.StringUtils;
import org.ruoyi.domain.KnowledgeAttach;
import org.ruoyi.domain.vo.KnowledgeInfoVo;
import org.ruoyi.mapper.KnowledgeAttachMapper;
import org.ruoyi.education.domain.EduCourseGraph;
import org.ruoyi.education.domain.EduKnowledgePoint;
import org.ruoyi.education.domain.vo.EduCourseGraphVo;
import org.ruoyi.education.mapper.EduCourseGraphMapper;
import org.ruoyi.education.mapper.EduKnowledgePointMapper;
import org.ruoyi.education.prompt.CourseGraphPrompt;
import org.ruoyi.education.service.IEduCourseGraphService;
import org.ruoyi.education.service.IEduCourseKbService;
import org.ruoyi.system.domain.EduCourse;
import org.ruoyi.system.mapper.EduCourseMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 课程知识图谱构建：课程信息+知识点+知识库文档 → DeepSeek 分块抽取 → 合并去重 → JSON 入库
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class EduCourseGraphServiceImpl implements IEduCourseGraphService {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final int MAX_NODES = 80;
    private static final int MAX_EDGES = 160;
    private static final int MAX_DOC = 8;
    private static final int DOC_CHAR_CAP = 4000;
    private static final int CHUNK_CHAR_CAP = 3000;
    private static final int MAX_CHUNKS = 6;
    private static final long BUILDING_GUARD_MS = 10 * 60 * 1000L;

    private final EduCourseGraphMapper baseMapper;
    private final EduCourseMapper courseMapper;
    private final EduKnowledgePointMapper knowledgePointMapper;
    private final KnowledgeAttachMapper attachMapper;
    private final IEduCourseKbService courseKbService;
    private final DeepSeekClient deepSeekClient;

    @Override
    public EduCourseGraphVo getByCourse(Long courseId) {
        EduCourseGraph graph = baseMapper.selectOne(
                Wrappers.<EduCourseGraph>lambdaQuery().eq(EduCourseGraph::getCourseId, courseId));
        return toVo(graph, courseId);
    }

    @Override
    public EduCourseGraphVo build(Long courseId) {
        EduCourse course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new ServiceException("课程不存在");
        }
        EduCourseGraph graph = baseMapper.selectOne(
                Wrappers.<EduCourseGraph>lambdaQuery().eq(EduCourseGraph::getCourseId, courseId));
        if (graph == null) {
            graph = new EduCourseGraph();
            graph.setCourseId(courseId);
            graph.setStatus("1");
            baseMapper.insert(graph);
        } else {
            if ("1".equals(graph.getStatus()) && graph.getUpdateTime() != null
                    && System.currentTimeMillis() - graph.getUpdateTime().getTime() < BUILDING_GUARD_MS) {
                throw new ServiceException("图谱正在构建中，请稍后再试");
            }
            graph.setStatus("1");
            graph.setErrorMsg(null);
            baseMapper.updateById(graph);
        }

        try {
            List<String> chunks = buildInputChunks(course);
            if (chunks.isEmpty()) {
                throw new ServiceException("没有可用的课程资料（请先完善课程简介/知识点或同步资料入知识库）");
            }
            ExtractResult merged = new ExtractResult();
            for (String chunk : chunks) {
                ExtractResult part = deepSeekClient.chatJson(
                        CourseGraphPrompt.COURSE_GRAPH_EXTRACTION_PROMPT, chunk,
                        new TypeReference<ExtractResult>() {});
                mergeResult(merged, part);
            }
            String nodesJson = OBJECT_MAPPER.writeValueAsString(buildNodes(merged));
            String edgesJson = OBJECT_MAPPER.writeValueAsString(buildEdges(merged));

            graph.setStatus("2");
            graph.setNodes(nodesJson);
            graph.setEdges(edgesJson);
            graph.setEntityCount(countEntities(merged));
            graph.setRelationCount(countRelations(merged));
            graph.setBuildTime(new Date());
            graph.setErrorMsg(null);
            baseMapper.updateById(graph);
        } catch (Exception e) {
            graph.setStatus("3");
            graph.setErrorMsg(StringUtils.substring(e.getMessage(), 0, 500));
            baseMapper.updateById(graph);
            if (e instanceof ServiceException se) {
                throw se;
            }
            log.error("课程图谱构建失败: courseId={}, err={}", courseId, e.getMessage());
            throw new ServiceException("图谱构建失败：" + e.getMessage());
        }
        return toVo(graph, courseId);
    }

    /** 组装抽取输入：基础信息块 + 知识库文档块（每块 ≤3000 字，≤6 块） */
    private List<String> buildInputChunks(EduCourse course) {
        StringBuilder base = new StringBuilder();
        base.append("课程名称：").append(course.getCourseName()).append('\n');
        if (StringUtils.isNotBlank(course.getCourseIntro())) {
            base.append("课程简介：").append(StringUtils.substring(course.getCourseIntro(), 0, 1000)).append('\n');
        }
        if (StringUtils.isNotBlank(course.getCourseTarget())) {
            base.append("教学目标：").append(StringUtils.substring(course.getCourseTarget(), 0, 1000)).append('\n');
        }
        List<EduKnowledgePoint> points = knowledgePointMapper.selectList(
                Wrappers.<EduKnowledgePoint>lambdaQuery()
                        .eq(EduKnowledgePoint::getCourseId, course.getId())
                        .eq(EduKnowledgePoint::getStatus, 0)
                        .orderByAsc(EduKnowledgePoint::getSortOrder)
                        .last("limit 60"));
        if (!points.isEmpty()) {
            String pointNames = points.stream()
                    .map(p -> p.getName() + (StringUtils.isBlank(p.getCategory()) ? "" : "（" + p.getCategory() + "）"))
                    .collect(Collectors.joining("、"));
            base.append("知识点清单：").append(pointNames).append('\n');
        }

        List<String> chunks = new ArrayList<>();
        chunks.add(base.toString());

        if (course.getKnowledgeId() != null) {
            KnowledgeInfoVo kb = null;
            try {
                kb = courseKbService.ensureKnowledgeBase(course.getId());
            } catch (Exception ignore) {
                // 知识库不可用不影响基础块构建
            }
            if (kb != null) {
                List<KnowledgeAttach> docs = attachMapper.selectList(
                        Wrappers.<KnowledgeAttach>lambdaQuery()
                                .in(KnowledgeAttach::getKid, EduCourseKbServiceImpl.kidKeys(kb))
                                .isNotNull(KnowledgeAttach::getContent)
                                .orderByDesc(KnowledgeAttach::getId)
                                .last("limit " + MAX_DOC));
                for (KnowledgeAttach doc : docs) {
                    String text = doc.getContent();
                    if (StringUtils.isBlank(text)) {
                        continue;
                    }
                    text = StringUtils.substring(text, 0, DOC_CHAR_CAP);
                    for (int start = 0; start < text.length() && chunks.size() < MAX_CHUNKS; start += CHUNK_CHAR_CAP) {
                        String piece = "资料《" + doc.getDocName() + "》内容：\n"
                                + text.substring(start, Math.min(text.length(), start + CHUNK_CHAR_CAP));
                        chunks.add(piece);
                    }
                    if (chunks.size() >= MAX_CHUNKS) {
                        break;
                    }
                }
            }
        }
        return chunks;
    }

    /** 按名称归并实体、按(source,target)归并关系（保留最大强度） */
    private void mergeResult(ExtractResult merged, ExtractResult part) {
        if (part == null) {
            return;
        }
        if (merged.entities == null) {
            merged.entities = new ArrayList<>();
        }
        if (merged.relations == null) {
            merged.relations = new ArrayList<>();
        }
        Map<String, GraphEntity> byName = merged.entities.stream()
                .collect(Collectors.toMap(e -> normalizeName(e.name), e -> e, (a, b) -> a, LinkedHashMap::new));
        if (part.entities != null) {
            for (GraphEntity e : part.entities) {
                if (e == null || StringUtils.isBlank(e.name) || e.type == null) {
                    continue;
                }
                byName.putIfAbsent(normalizeName(e.name), e);
            }
        }
        Map<String, GraphRelation> byPair = new LinkedHashMap<>();
        for (GraphRelation r : merged.relations) {
            byPair.put(normalizeName(r.source) + "|" + normalizeName(r.target), r);
        }
        if (part.relations != null) {
            for (GraphRelation r : part.relations) {
                if (r == null || StringUtils.isBlank(r.source) || StringUtils.isBlank(r.target)) {
                    continue;
                }
                String key = normalizeName(r.source) + "|" + normalizeName(r.target);
                GraphRelation existing = byPair.get(key);
                if (existing == null || strength(r) > strength(existing)) {
                    byPair.put(key, r);
                }
            }
        }
        merged.entities = new ArrayList<>(byName.values());
        merged.relations = byPair.values().stream()
                // 丢弃端点不存在的孤儿关系
                .filter(r -> byName.containsKey(normalizeName(r.source)) && byName.containsKey(normalizeName(r.target)))
                .sorted(Comparator.comparingInt(EduCourseGraphServiceImpl::strength).reversed())
                .limit(MAX_EDGES)
                .collect(Collectors.toList());
        if (merged.entities.size() > MAX_NODES) {
            // 保留被关系引用的实体优先，其余按原顺序截断
            Map<String, Long> refCount = new LinkedHashMap<>();
            for (GraphRelation r : merged.relations) {
                refCount.merge(normalizeName(r.source), 1L, Long::sum);
                refCount.merge(normalizeName(r.target), 1L, Long::sum);
            }
            merged.entities.sort((a, b) -> Long.compare(
                    refCount.getOrDefault(normalizeName(b.name), 0L),
                    refCount.getOrDefault(normalizeName(a.name), 0L)));
            merged.entities = merged.entities.subList(0, MAX_NODES);
            // 截断后再次过滤孤儿关系
            java.util.Set<String> kept = merged.entities.stream()
                    .map(e -> normalizeName(e.name)).collect(Collectors.toSet());
            merged.relations = merged.relations.stream()
                    .filter(r -> kept.contains(normalizeName(r.source)) && kept.contains(normalizeName(r.target)))
                    .collect(Collectors.toList());
        }
    }

    private List<Map<String, Object>> buildNodes(ExtractResult result) {
        Map<String, String> idByName = new LinkedHashMap<>();
        List<Map<String, Object>> nodes = new ArrayList<>();
        int seq = 1;
        for (GraphEntity e : result.entities) {
            String id = "n" + seq++;
            idByName.put(normalizeName(e.name), id);
            Map<String, Object> node = new LinkedHashMap<>();
            node.put("id", id);
            node.put("label", StringUtils.substring(e.name.trim(), 0, 20));
            node.put("type", e.type);
            node.put("description", StringUtils.substring(trimToNull(e.description), 0, 60));
            nodes.add(node);
        }
        // 供 buildEdges 使用：把映射暂存在 result 上（线程内单次构建，无并发问题）
        result.idByName = idByName;
        return nodes;
    }

    private List<Map<String, Object>> buildEdges(ExtractResult result) {
        List<Map<String, Object>> edges = new ArrayList<>();
        for (GraphRelation r : result.relations) {
            String source = result.idByName.get(normalizeName(r.source));
            String target = result.idByName.get(normalizeName(r.target));
            if (source == null || target == null) {
                continue;
            }
            Map<String, Object> edge = new LinkedHashMap<>();
            edge.put("source", source);
            edge.put("target", target);
            edge.put("label", StringUtils.substring(trimToNull(r.description), 0, 30));
            edge.put("weight", Math.max(1, Math.min(10, strength(r))) / 10.0);
            edges.add(edge);
        }
        return edges;
    }

    private int countEntities(ExtractResult result) {
        return result.entities == null ? 0 : result.entities.size();
    }

    private int countRelations(ExtractResult result) {
        return result.relations == null ? 0 : result.relations.size();
    }

    private static String normalizeName(String name) {
        return name == null ? "" : name.trim().toLowerCase().replaceAll("\\s+", "");
    }

    private static String trimToNull(String s) {
        return StringUtils.isBlank(s) ? null : s.trim();
    }

    private static int strength(GraphRelation r) {
        return r.strength == null ? 5 : Math.max(1, Math.min(10, r.strength));
    }

    private EduCourseGraphVo toVo(EduCourseGraph graph, Long courseId) {
        if (graph == null) {
            EduCourseGraphVo empty = new EduCourseGraphVo();
            empty.setCourseId(courseId);
            empty.setStatus("0");
            empty.setNodes("[]");
            empty.setEdges("[]");
            empty.setEntityCount(0);
            empty.setRelationCount(0);
            return empty;
        }
        EduCourseGraphVo vo = MapstructUtils.convert(graph, EduCourseGraphVo.class);
        if (vo != null && StringUtils.isBlank(vo.getNodes())) {
            vo.setNodes("[]");
            vo.setEdges("[]");
        }
        return vo;
    }

    /** DeepSeek 严格 JSON 抽取结果（公共字段便于 Jackson 反序列化） */
    public static class ExtractResult {
        public List<GraphEntity> entities;
        public List<GraphRelation> relations;
        /** 构建过程中的 name→nodeId 映射（非抽取字段） */
        public transient Map<String, String> idByName;
    }

    public static class GraphEntity {
        public String name;
        public String type;
        public String description;
    }

    public static class GraphRelation {
        public String source;
        public String target;
        public String description;
        public Integer strength;
    }
}
