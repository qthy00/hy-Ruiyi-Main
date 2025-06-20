package cn.iocoder.yudao.module.cms.service.content.impl;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.module.cms.controller.admin.column.vo.CmsColumnSubjectTreeVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.question.CmsQuestionSaveDTO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.question.CmsQuestionVO;
import cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo.CmsPublishPipePropVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.BCmsContent;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.BCmsQuestionDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentAssignMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.question.BCmsQuestionMapper;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.mq.producer.CmsElasticProducer;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import cn.iocoder.yudao.module.cms.service.content.IContentType;
import cn.iocoder.yudao.module.cms.service.content.question.CmsQuestionService;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;

import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 05:03
 **/
@Component(IContentType.BEAN_NAME_PREFIX + QuestionContentType.ID)
@RequiredArgsConstructor
public class QuestionContentType implements IContentType {

    public final static String ID = "question";

    private final static String NAME = "题目";

    private final CmsColumnService catalogService;

    private final CmsPublishPipeService publishPipeService;

    private final CmsQuestionService questionService;

    private final CmsContentService contentService;

    private final CmsContentAssignMapper cmsContentAssignMapper;

    private final CmsElasticProducer elasticProducer;

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String getComponent() {
        return "cms/question/editor";
    }

    @Override
    public IContent<?> newContent() {
        return new QuestionContent();
    }

    @Override
    public IContent<?> loadContent(CmsContentDO xContent) {
        List<CmsContentAssignDO> classifications = cmsContentAssignMapper
                .selectList(CmsContentAssignDO::getInfoId, xContent.getId());
        xContent.setClassifications(BeanUtils.toBean(classifications, CmsClassificationsReqVO.class));

        QuestionContent questionContent = new QuestionContent();
        questionContent.setContentEntity(xContent);
        List<CmsQuestionDO> list = this.questionService.dao().lambdaQuery()
                .eq(CmsQuestionDO::getContentId, xContent.getId())
                .orderByAsc(CmsQuestionDO::getParentSonOrder)
                .list();
        questionContent.setExtendEntity(list);
        return questionContent;
    }

    @Override
    public List<IContent<?>> loadContentList(List<CmsContentDO> xContentList, AdminUserRespDTO operator) {
        if (CollUtil.isEmpty(xContentList)) {
            return Collections.emptyList();
        }

        List<Long> contentIds  = xContentList.stream().map(CmsContentDO::getId).toList();

        // 查询栏目分类信息，并按内容ID分组
        Map<Long, List<CmsContentAssignDO>> classificationMap = cmsContentAssignMapper
                .selectList(CmsContentAssignDO::getInfoId, contentIds)
                .stream()
                .collect(Collectors.groupingBy(CmsContentAssignDO::getInfoId));
        // 批量查询扩展表
        List<CmsQuestionDO> questions = this.questionService.dao().lambdaQuery()
                .in(CmsQuestionDO::getContentId, contentIds)
                .list();
        // 构建 contentId -> List<CmsQuestionDO> 映射，便于快速查找
        Map<Long, List<CmsQuestionDO>> questionMap = questions.stream()
                .collect(Collectors.groupingBy(CmsQuestionDO::getContentId));
        // 封装结果
        return xContentList.stream().map(content -> {
            List<CmsContentAssignDO> assigns = classificationMap.getOrDefault(content.getId(), Collections.emptyList());
            content.setClassifications(BeanUtils.toBean(assigns, CmsClassificationsReqVO.class));

            QuestionContent questionContent = new QuestionContent();
            questionContent.setOperator(operator);
            questionContent.setContentEntity(content);
            questionContent.setExtendEntity(questionMap.get(content.getId()));

            return questionContent;
        }).collect(Collectors.toList());
    }


    @Override
    public IContent<?> readFrom(InputStream is) {
        CmsQuestionSaveDTO dto = JsonUtils.parseInputStream(is, CmsQuestionSaveDTO.class);
        return readFrom0(dto);
    }

    private QuestionContent readFrom0(CmsQuestionSaveDTO dto) {
        // 内容基础信息
        CmsContentDO contentEntity = dto.convertToContentEntity(this.contentService);
        // 题目扩展信息
        List<CmsQuestionDO> questionList = dto.getQuestionList();
        if(CollUtil.isEmpty(questionList)){
            throw exception(CONTENT_NOT_EXISTS_QUESTION);
        }

        if(StringUtils.isNotBlank(contentEntity.getTitle())){
            String title = Jsoup.parse(questionList.getFirst().getContent()).text();
            if(questionList.size()>1){
                title = Jsoup.parse(questionList.getFirst().getParentQuestion()).text();
            }
            contentEntity.setTitle(StrUtils.truncate(title));
        }

        QuestionContent content = new QuestionContent();
        content.setContentEntity(contentEntity);
        content.setExtendEntity(questionList);
        content.setParams(dto.getParams());
        return content;
    }

    @Override
    public ContentVO initEditor(Long catalogId, Long contentId) {
        CmsQuestionVO vo;
        List<CmsClassificationsRespVO> subjectList = new ArrayList<>();
        Map<String, Map<String, Object>> props = null;

        CmsColumnDO catalog = this.catalogService.getCatalog(catalogId);
        if (catalog == null) {
            throw exception(DATA_NOT_FOUND_BY_ID, "catalogId", catalogId);
        }

        if (IdUtils.validate(contentId)) {
            CmsContentDO contentEntity = this.contentService.dao().getById(contentId);
            if (contentEntity == null) {
                throw exception(DATA_NOT_FOUND_BY_ID, "contentId", contentId);
            }

            Long copyId = contentId;
            if(IdUtils.validate(contentEntity.getCopyId()) && ContentCopyType.isMapping(contentEntity.getCopyType())){
                copyId = contentEntity.getCopyId();
            }

            List<CmsQuestionDO> list = this.questionService.dao().lambdaQuery()
                    .eq(CmsQuestionDO::getContentId, copyId)
                    .orderByAsc(CmsQuestionDO::getParentSonOrder)
                    .list();
            vo = CmsQuestionVO.newInstance(contentEntity, list);
            props = contentEntity.getPublishPipeProps();
            subjectList = questionService.getClassifications(contentId);
        } else {
            vo = new CmsQuestionVO();
            vo.setId(IdUtils.getSnowflakeId());
            vo.setContentType(ID);
            // 发布通道初始数据
            List<CmsPublishPipeDO> publishPipes = this.publishPipeService.getPublishPipeList(catalog.getSiteId());
            vo.setPublishPipe(publishPipes.stream().map(CmsPublishPipeDO::getCode).toArray(String[]::new));

            CmsColumnSubjectTreeVO subjectInfo = catalogService.getSubjectInfo(catalogId);
            CmsClassificationsRespVO subject = new CmsClassificationsRespVO()
                    .setCategoryId(catalog.getId())
                    .setCategoryName(catalog.getName())
                    .setSubjectTree(subjectInfo.getSubjectTree());
            subjectList.add(subject);
        }
        // 发布通道模板数据
        List<CmsPublishPipePropVO> publishPipeProps = this.publishPipeService.getPublishPipeProps(catalog.getSiteId(),
                CmsPublishPipeProp.PublishPipePropUseType.Content, props);
        vo.setPublishPipeProps(publishPipeProps);
        vo.setClassifications(subjectList);
        return vo;
    }

    @Override
    public void recover(BCmsContent backupContent) {
        this.contentService.dao().recover(backupContent);

        if (!YesOrNo.isYes(backupContent.getLinkFlag()) && !ContentCopyType.isMapping(backupContent.getCopyType())) {
            BCmsQuestionMapper backupMapper = this.questionService.dao().getBackupMapper();
            List<BCmsQuestionDO> backupQuestions = backupMapper.selectList(new LambdaQueryWrapper<BCmsQuestionDO>()
                    .eq(BCmsQuestionDO::getContentId, backupContent.getId())
                    .eq(BCmsQuestionDO::getBackupRemark, DataSourceEnum.BACKUP_REMARK_DELETE));

            backupQuestions.forEach(backupQuestion -> this.questionService.dao().recover(backupQuestion));
        }
    }

    @Override
    public void deleteBackups(Long contentId) {
        this.contentService.dao().deleteBackups(new LambdaQueryWrapper<BCmsContent>()
                .eq(BCmsContent::getId, contentId)
                .eq(BCmsContent::getBackupRemark, DataSourceEnum.BACKUP_REMARK_DELETE));

        this.questionService.dao().deleteBackups(new LambdaQueryWrapper<BCmsQuestionDO>()
                .eq(BCmsQuestionDO::getContentId, contentId)
                .eq(BCmsQuestionDO::getBackupRemark, DataSourceEnum.BACKUP_REMARK_DELETE));

        this.questionService.deleteClassifications(contentId);
    }

    @Override
    public void deleteBatch(List<IContent<?>> contentEntityList) {
        String operatorUName = contentEntityList.getFirst().getOperatorUName();
        Long siteId = contentEntityList.getFirst().getSiteId();
        // 提取主表实体
        List<CmsContentDO> contentEntities = contentEntityList.stream()
                .map(IContent::getContentEntity).toList();

        // 提取扩展表实体，并安全转换为 CmsApplicationDO
        List<Long> questionIds = contentEntityList.stream()
                .filter(e -> e instanceof QuestionContent)
                .map(e -> (QuestionContent) e)
                .flatMap(qc -> {
                    List<CmsQuestionDO> list = qc.getExtendEntity();
                    return list != null ? list.stream() : Stream.empty();
                })
                .map(CmsQuestionDO::getId)
                .toList();

        this.contentService.dao().deleteByIdsAndBackup(contentEntities);

        if(CollUtil.isNotEmpty(questionIds)){
            this.questionService.dao().deleteByIdAndBackup(questionIds, operatorUName);
            elasticProducer.sendAfterQuestionDeleteMessage(questionIds, siteId);
        }
    }

}
