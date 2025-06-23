package cn.iocoder.yudao.module.cms.service.content.question;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.cms.mq.producer.CmsElasticProducer;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.system.async.AsyncTask;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.question.CmsQuestionPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.subject.vo.CmsSubjectTreeVO;
import cn.iocoder.yudao.module.cms.dal.dao.BCmsQuestionDAO;
import cn.iocoder.yudao.module.cms.dal.dao.CmsQuestionDAO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.BCmsQuestionDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentAssignMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.question.BCmsQuestionMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.question.CmsQuestionMapper;
import cn.iocoder.yudao.module.cms.service.subject.CmsSubjectService;
import cn.iocoder.yudao.module.cms.utils.CmsCommonUtils;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils.getLoginUserId;

/**
 * 考试类信息主表 Service 实现类
 *
 * @author Lilia
 */
@Slf4j
@Service
@Validated
@RequiredArgsConstructor
public class CmsQuestionServiceImpl implements CmsQuestionService {

    private final BCmsQuestionDAO backupDAO;

    private final CmsQuestionMapper questionMapper;

    private final BCmsQuestionMapper bQuestionMapper;

    private final CmsSubjectService cmsSubjectService;

    private final CmsContentAssignMapper cmsContentAssignMapper;

    private final CmsElasticProducer elasticProducer;

    private final AdminUserApi adminUserApi;

    private final AsyncTaskManager asyncTaskManager;



    @Override
    public CmsQuestionDAO dao() {
        return new CmsQuestionDAO(questionMapper, bQuestionMapper, backupDAO);
    }

    @Override
    public List<CmsClassificationsRespVO> getClassifications(Long contentId) {

        List<CmsContentAssignDO> list = cmsContentAssignMapper.selectList(CmsContentAssignDO::getInfoId, contentId);
        List<CmsClassificationsReqVO> classificationsVO = BeanUtils.toBean(list, CmsClassificationsReqVO.class);

        return classificationsVO.stream().map(c -> {
            List<String> value = new ArrayList<>();

            addValueIfPositive(c.getSubjectId(), "subject", c.getSubjectName(), value);
            addValueIfPositive(c.getChapterId(), "chapter", c.getChapterName(), value);
            addValueIfPositive(c.getSectionId(), "section", c.getSectionName(), value);

            List<CmsSubjectTreeVO> tree = cmsSubjectService.getSubjectTree(c.getCategoryId());

            return new CmsClassificationsRespVO()
                    .setValue(value)
                    .setCategoryId(c.getCategoryId())
                    .setCategoryName(c.getCategoryName())
                    .setSubjectTree(tree);
        }).collect(Collectors.toList());
    }


    @Override
    public List<CmsQuestionDO> getQuestionList(Long contentId) {
        return questionMapper.selectList(CmsQuestionDO::getContentId, contentId);
    }

    @Override
    public PageResult<CmsQuestionDO> getQuestionList(CmsQuestionPageReqVO reqVO) {

        Page<Long> page = new Page<>(reqVO.getPageNo(), reqVO.getPageSize());
        IPage<Long> idPage = questionMapper.selectPagedContentIds(page, reqVO);
        if (CollUtil.isEmpty(idPage.getRecords())) {
            return new PageResult<>(Collections.emptyList(), 0L);
        }

        List<CmsQuestionDO> list = questionMapper.selectList(
                new LambdaQueryWrapperX<CmsQuestionDO>()
                        .in(CmsQuestionDO::getId, idPage.getRecords())
                        .orderByDesc(CmsQuestionDO::getContentId)
        );
        return new PageResult<>(list, idPage.getTotal());
    }

    private void addValueIfPositive(Long id, String prefix, String name, List<String> value) {
        if (id > 0) {
            value.add(prefix + ":" + id + ":" + name);
        }
    }


    // 指纹生成
    @Override
    public void setQuestionFingerprint(CmsQuestionDO question) {
        Map<String, String> optionsMap = question.getOptions();
        String options = "";

        if (optionsMap != null && !optionsMap.isEmpty()) {
            options = optionsMap.entrySet().stream()
                    .map(entry -> entry.getKey() + "." + entry.getValue())
                    .collect(Collectors.joining(";"));
        }

        String text = question.getContent() + options;
        question.setFingerprint(CmsCommonUtils.getFingerprint(text));
    }

    @Override
    public List<CmsQuestionDO> getQuestionListByQuery(LambdaQueryWrapperX<CmsQuestionDO> query) {
        return questionMapper.selectList(query);
    }

    @Override
    public void updateDuplicationStatus(List<Long> ids) {
        questionMapper.updateDuplicationStatus(ids, 1);
        elasticProducer.sendAfterQuestionUpdateMessage(ids, ServletUtils.getCurrentSite());
    }

    @Override
    public Map<Long, List<CmsClassificationsRespVO>> getClassificationsMap(Set<Long> contentIds) {
        if (CollUtil.isEmpty(contentIds)) {
            return Collections.emptyMap();
        }

        List<CmsContentAssignDO> assignDOList = cmsContentAssignMapper.selectList(
                new LambdaQueryWrapperX<CmsContentAssignDO>()
                .in(CmsContentAssignDO::getInfoId, contentIds)
        );

        return assignDOList.stream()
                .collect(Collectors.groupingBy(
                        CmsContentAssignDO::getInfoId,
                        Collectors.mapping(assign ->
                                BeanUtils.toBean(assign, CmsClassificationsRespVO.class), Collectors.toList())
                ));
    }

    @Override
    public List<Long> getContentIdsForRemoval(List<CmsQuestionDO> questionList) {
        if (CollUtil.isEmpty(questionList) || questionList.size() == 1) {
            return Collections.emptyList(); // 没有重复，直接返回空
        }

        // 自定义唯一性 key（根据业务字段选择字段组合）
        record Key(
                Integer type,
                String content,
                Map<String, String>  options,
                String answer,
                String analysis,
                Integer parentSonType,
                Integer parentSonOrder,
                String parentQuestion
        ) {}

        // 提取所有的 key 并检查是否全部相同
        Set<Key> keySet = questionList.stream()
                .map(q -> new Key(
                        q.getType(),
                        Jsoup.parse(q.getContent()).text(),
                        q.getOptions(),
                        StringUtils.isNotEmpty(q.getAnswer()) ? q.getAnswer(): "",
                        StringUtils.isNotEmpty(q.getAnalysis()) ? Jsoup.parse(q.getAnalysis()).text() : "",
                        q.getParentSonType(),
                        q.getParentSonOrder(),
                        StringUtils.isNotEmpty(q.getParentQuestion()) ? Jsoup.parse(q.getParentQuestion()).text() : ""
                ))
                .collect(Collectors.toSet());

        System.out.println(keySet);

        if (keySet.size() > 1) {
            return Collections.emptyList(); // 不一致，返回空（不删）
        }

        // 全部一致，保留第一个，其余取 contentId
        return questionList.stream()
                .skip(1) // 跳过第一个
                .map(CmsQuestionDO::getContentId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public PageResult<CmsQuestionDO> getQuestionPage(CmsQuestionPageReqVO reqVO) {
        return questionMapper.selectPage(reqVO);
    }



    @Override
    public PageResult<CmsQuestionDO> getQuestionRecyclePage(CmsQuestionPageReqVO reqVO) {
        PageResult<BCmsQuestionDO> page = dao().getBackupMapper().selectPage(reqVO);
        return BeanUtils.toBean(page, CmsQuestionDO.class);
    }

    @Override
    public void deleteClassifications(Long contentId) {
        cmsContentAssignMapper.delete(CmsContentAssignDO::getInfoId, contentId);
    }
}