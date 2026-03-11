package cn.iocoder.yudao.module.cms.service.qBank;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.CmsSubjectWithChapterVO;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.TagExamInfoVO;
import cn.iocoder.yudao.module.cms.controller.app.qBank.vo.AppExamDetailRespVO;
import cn.iocoder.yudao.module.cms.controller.app.qBank.vo.AppQBankExamReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.subject.CmsSubjectDO;
import cn.iocoder.yudao.module.cms.dal.mysql.subject.CmsSubjectMapper;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.utils.QBankUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author Lilia
 * @Description
 * @date 2026/1/20 22:53
 **/
@Service
@Validated
@RequiredArgsConstructor
public class CmsQBankServiceImpl implements CmsQBankService {


    private final CmsColumnService catalogService;

    private final CmsSubjectMapper subjectMapper;

    @Override
    public List<TagExamInfoVO> getExamInfo(AppQBankExamReqVO reqVO) {
        Long siteId = reqVO.getSiteId();
        CmsColumnDO catalog = null;
        if(IdUtils.validate(reqVO.getCatalogId())){
            catalog = catalogService.getCatalog(reqVO.getCatalogId());
        }

        if(catalog == null && StringUtils.isNotEmpty(reqVO.getCatalogAlias())){
            catalog = catalogService.getCatalogByAlias(siteId, reqVO.getCatalogAlias());
        }

        List<CmsColumnDO> catalogList = catalogService.resolveCatalogList(siteId, catalog, reqVO.getLevel());

        Set<Long> filterCatalogIds = catalogList.stream().map(CmsColumnDO::getId).collect(Collectors.toSet());
        // 4. 获取所有学科
        List<CmsSubjectDO> allSubjects = subjectMapper.selectList(new LambdaQueryWrapper<CmsSubjectDO>()
                .eq(CmsSubjectDO::getSiteId, siteId));

        // 5. 按栏目过滤学科（避免重复）
        List<CmsSubjectDO> filteredSubjects = allSubjects.stream()
                .filter(subject -> {
                    List<Long> categoryIds = subject.getCategoryIds();
                    return CollUtil.isNotEmpty(categoryIds) &&
                            categoryIds.stream().anyMatch(filterCatalogIds::contains);
                })
                .distinct()
                .toList();

        // 提前批量查询所有栏目信息（避免循环查库）
        Set<Long> allCategoryIds = filteredSubjects.stream()
                .flatMap(subject -> Optional.ofNullable(subject.getCategoryIds()).stream().flatMap(List::stream))
                .collect(Collectors.toSet());

        Map<Long, CmsColumnDO> catalogMap = catalogService.getCatalogMap(allCategoryIds);

        // 构造 VO 列表
        List<TagExamInfoVO> voList = filteredSubjects.stream()
                .map(subject -> QBankUtils.buildTagExamInfoVO(subject, catalogMap, catalogService))
                .toList();

        if(Boolean.FALSE.equals(reqVO.getGroup())) {
            voList = QBankUtils.filterLatestByName(voList);
        }

        List<TagExamInfoVO> list = voList
                .stream()
                .filter(vo -> vo.getExamTime() != null && !"--".equals(vo.getExamTime()))
                .toList();

        if(reqVO.getLimit() != null){
            return list.subList(0, reqVO.getLimit());
        }
        return list;

    }

    @Override
    public AppExamDetailRespVO getExamDetail(Long catalogId, Long siteId) {
        AppExamDetailRespVO respVO = new AppExamDetailRespVO();

        // 1. 获取栏目信息
        CmsColumnDO catalog = catalogService.getCatalog(catalogId);
        if (catalog == null) {
            return respVO;
        }
        respVO.setId(catalog.getId());
        respVO.setName(catalog.getName());
        // 设置栏目封面（如果有logo字段则使用，否则为空）
        respVO.setImage(catalog.getLogo());

        List<Long> catalogIds = new ArrayList<>();
        if(Boolean.FALSE.equals(catalog.getIsLast())){
            List<CmsColumnDO> children = catalogService.getChildrenCatalogs(catalog, true);
            if(CollUtil.isEmpty(children)){
                return respVO;
            }
            catalogIds = children.stream()
                    .map(CmsColumnDO::getId)
                    .filter(Objects::nonNull)
                    .toList();
        }
        //  处理catalogIds为空的情况（无数据直接返回）
        if (CollUtil.isEmpty(catalogIds)) {
            return respVO;
        }
        // 2. 获取子栏目下的所有科目
        List<CmsSubjectDO> subjects = subjectMapper.selectList(new LambdaQueryWrapper<CmsSubjectDO>()
                .eq(CmsSubjectDO::getSiteId, siteId)
                // 核心优化：多ID匹配FIND_IN_SET，拼接所有子栏目ID
                .apply("FIND_IN_SET(category_ids, {0})", String.join(",", catalogIds.stream().map(String::valueOf).toList()))
                .orderByAsc(CmsSubjectDO::getMyOrder)
                // SQL层面去重（优先推荐，性能比内存去重好）
                .groupBy(CmsSubjectDO::getId));

        // 3. 构造科目列表
        List<AppExamDetailRespVO.Subject> subjectList = subjects.stream()
                .map(subject -> {
                    AppExamDetailRespVO.Subject s = new AppExamDetailRespVO.Subject();
                    s.setId(subject.getId());
                    s.setName(subject.getName());
                    s.setAlias(subject.getAliasName());
                    return s;
                })
                .collect(Collectors.toList());
        respVO.setSubjects(subjectList);

        // 4. 计算距离考试天数（取最近的考试日期）
        Integer daysLeft = calculateDaysLeft(subjects);
        respVO.setDaysLeft(daysLeft);

        // 5. 组装资讯列表（从栏目信息或扩展配置中获取，这里使用模拟数据逻辑）
        List<AppExamDetailRespVO.NewsItem> newsList = buildNewsList(catalog);
        respVO.setNews(newsList);

        // 6. 组装资料列表
        List<AppExamDetailRespVO.Material> materialList = buildMaterialList(catalog);
        respVO.setMaterials(materialList);

        // 7. 组装报名信息、考试信息、成绩查询信息
//        respVO.setRegistrationItems(buildRegistrationItems(subjects));
//        respVO.setExamItems(buildExamItems(subjects));
//        respVO.setScoreItems(buildScoreItems(subjects));

        return respVO;
    }

    /**
     * 计算距离考试的天数（取最近的考试日期）
     */
    private Integer calculateDaysLeft(List<CmsSubjectDO> subjects) {
        if (CollUtil.isEmpty(subjects)) {
            return null;
        }

        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        return subjects.stream()
                .map(CmsSubjectDO::getProperties)
                .filter(Objects::nonNull)
                .map(CmsSubjectWithChapterVO.SubjectInfo::getExamTime)
                .filter(StringUtils::isNotBlank)
                .map(examTime -> {
                    try {
                        LocalDate date = LocalDateTime.parse(examTime, formatter).toLocalDate();
                        if (date.isBefore(today)) {
                            return date.plusYears(1);
                        }
                        return date;
                    } catch (Exception e) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .min(Comparator.naturalOrder())
                .map(examDate -> (int) ChronoUnit.DAYS.between(today, examDate))
                .orElse(null);
    }

    /**
     * 构建资讯列表
     */
    private List<AppExamDetailRespVO.NewsItem> buildNewsList(CmsColumnDO catalog) {
        // TODO: 根据实际业务从数据库或配置中获取资讯列表
        // 这里提供示例数据，实际应根据栏目关联的内容获取
        List<AppExamDetailRespVO.NewsItem> newsList = new ArrayList<>();
        AppExamDetailRespVO.NewsItem news1 = new AppExamDetailRespVO.NewsItem();
        news1.setTitle("希赛荣获2026年度项目管理优秀合作培训机构奖");
        news1.setUrl("/news/1");
        newsList.add(news1);

        AppExamDetailRespVO.NewsItem news2 = new AppExamDetailRespVO.NewsItem();
        news2.setTitle("2026年一级建造师考试大纲解读");
        news2.setUrl("/news/2");
        newsList.add(news2);

        return newsList;
    }

    /**
     * 构建资料列表
     */
    private List<AppExamDetailRespVO.Material> buildMaterialList(CmsColumnDO catalog) {
        // TODO: 根据实际业务从数据库或配置中获取资料列表
        List<AppExamDetailRespVO.Material> materialList = new ArrayList<>();

        AppExamDetailRespVO.Material material1 = new AppExamDetailRespVO.Material();
        material1.setTitle("一级建造师题库");
        material1.setDescription("高频考点精讲");
        material1.setImage(null);
        material1.setUrl("/material/outline");
        materialList.add(material1);

        AppExamDetailRespVO.Material material2 = new AppExamDetailRespVO.Material();
        material2.setTitle("高频考点精讲");
        material2.setDescription("近五年考试真题及答案解析");
        material2.setImage(null);
        material2.setUrl("/material/papers");
        materialList.add(material2);

        AppExamDetailRespVO.Material material3 = new AppExamDetailRespVO.Material();
        material3.setTitle("历年真题解析");
        material3.setDescription("近五年考试真题及答案解析");
        material3.setImage(null);
        material3.setUrl("/material/papers");
        materialList.add(material3);

        return materialList;
    }

    /**
     * 构建报名信息列表
     */
    private List<String> buildRegistrationItems(List<CmsSubjectDO> subjects) {
        // 从科目属性中提取报名时间信息
        List<String> items = new ArrayList<>();

        for (CmsSubjectDO subject : subjects) {
            if (subject.getProperties() != null && subject.getProperties().getRegisterTime() != null) {
                String[] registerTimes = subject.getProperties().getRegisterTime();
                if (registerTimes != null && registerTimes.length >= 2) {
                    items.add(subject.getName() + "：" + registerTimes[0] + " 至 " + registerTimes[1]);
                }
            }
        }

        if (items.isEmpty()) {
            items.add("报名时间：请关注官方通知");
        }

        return items;
    }

    /**
     * 构建考试信息列表
     */
    private List<String> buildExamItems(List<CmsSubjectDO> subjects) {
        List<String> items = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime now = LocalDateTime.now();

        for (CmsSubjectDO subject : subjects) {
            if (subject.getProperties() != null) {
                String examTime = subject.getProperties().getExamTime();
                if (StringUtils.isNotBlank(examTime) && !"--".equals(examTime)) {
                    try {
                        LocalDateTime examDateTime = LocalDateTime.parse(examTime, formatter);
                        if (examDateTime.isAfter(now)) {
                            items.add(subject.getName() + "：" + examTime);
                        }
                    } catch (Exception e) {
                        // 忽略解析错误的日期
                    }
                }
            }
        }

        if (items.isEmpty()) {
            items.add("考试时间：请关注官方通知");
        }

        return items;
    }

    /**
     * 构建成绩查询列表
     */
    private List<String> buildScoreItems(List<CmsSubjectDO> subjects) {
        List<String> items = new ArrayList<>();

        for (CmsSubjectDO subject : subjects) {
            if (subject.getProperties() != null) {
                String scoreTime = subject.getProperties().getScoreTime();
                if (StringUtils.isNotBlank(scoreTime) && !"--".equals(scoreTime)) {
                    items.add(subject.getName() + "：" + scoreTime);
                }
            }
        }

        if (items.isEmpty()) {
            items.add("成绩查询时间：请关注官方通知");
        }

        return items;
    }


}