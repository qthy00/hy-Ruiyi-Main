package cn.iocoder.yudao.module.cms.service.content.impl;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.module.cms.controller.admin.column.vo.CmsColumnSubjectTreeVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsExamContentRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.question.CmsQuestionSaveDTO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.question.CmsQuestionVO;
import cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo.CmsPublishPipePropVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.BCmsContent;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.BCmsQuestionDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.question.BCmsQuestionMapper;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.fixed.dict.ContentOpType;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import cn.iocoder.yudao.module.cms.service.content.IContentType;
import cn.iocoder.yudao.module.cms.service.content.question.CmsQuestionService;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.DATA_NOT_FOUND_BY_ID;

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

    private final CmsSiteService siteService;

    private final CmsColumnService catalogService;

    private final CmsPublishPipeService publishPipeService;

    private final CmsQuestionService questionService;

    private final CmsContentService contentService;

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
    public IContent<?> readFrom(InputStream is) {
        CmsQuestionSaveDTO dto = JsonUtils.parseInputStream(is, CmsQuestionSaveDTO.class);
        return readFrom0(dto);
    }

    private QuestionContent readFrom0(CmsQuestionSaveDTO dto) {
        // 内容基础信息
        CmsContentDO contentEntity = dto.convertToContentEntity(this.catalogService, this.contentService);
        // 题目扩展信息
        List<CmsQuestionDO> questionList = dto.getQuestionList();

        QuestionContent content = new QuestionContent();
        content.setContentEntity(contentEntity);
        content.setExtendEntity(questionList);
        content.setParams(dto.getParams());
        return content;
    }

    @Override
    public ContentVO initEditor(Long catalogId, Long contentId) {
        CmsColumnDO catalog;
        CmsQuestionVO vo;
        List<CmsClassificationsRespVO> subjectList = new ArrayList<>();
        if (IdUtils.validate(contentId)) {

            CmsContentDO contentEntity = this.contentService.dao().getById(contentId);
            if (contentEntity == null) {
                throw exception(DATA_NOT_FOUND_BY_ID, "contentId", contentId);
            }
            catalog = this.catalogService.getCatalog(contentEntity.getCatalogId());
            if (catalog == null) {
                throw exception(DATA_NOT_FOUND_BY_ID, "catalogId", contentEntity.getCatalogId());
            }

            List<CmsQuestionDO> list = this.questionService.dao().lambdaQuery()
                    .eq(CmsQuestionDO::getContentId, contentId)
                    .orderByAsc(CmsQuestionDO::getParentSonOrder)
                    .list();
            vo = CmsQuestionVO.newInstance(contentEntity, list);
            // 发布通道模板数据
            List<CmsPublishPipePropVO> publishPipeProps = this.publishPipeService.getPublishPipeProps(catalog.getSiteId(),
                    CmsPublishPipeProp.PublishPipePropUseType.Content, contentEntity.getPublishPipeProps());
            vo.setPublishPipeProps(publishPipeProps);

            subjectList = questionService.getClassifications(contentId);
        } else {
            catalog = this.catalogService.getCatalog(catalogId);
            if (catalog == null) {
                throw exception(DATA_NOT_FOUND_BY_ID, "catalogId", catalogId);
            }
            vo = new CmsQuestionVO();
            vo.setId(IdUtils.getSnowflakeId());
            vo.setCatalogId(catalog.getId());
            vo.setContentType(ID);
            // 发布通道初始数据
            List<CmsPublishPipeDO> publishPipes = this.publishPipeService.getPublishPipeList(catalog.getSiteId());
            vo.setPublishPipe(publishPipes.stream().map(CmsPublishPipeDO::getCode).toArray(String[]::new));
            // 发布通道模板数据
            List<CmsPublishPipePropVO> publishPipeProps = this.publishPipeService.getPublishPipeProps(catalog.getSiteId(),
                    CmsPublishPipeProp.PublishPipePropUseType.Content, null);
            vo.setPublishPipeProps(publishPipeProps);

            CmsColumnSubjectTreeVO subjectInfo = catalogService.getSubjectInfo(catalogId);
            CmsClassificationsRespVO subject = new CmsClassificationsRespVO()
                    .setCategoryId(catalog.getId())
                    .setCategoryName(catalog.getName())
                    .setSubjectTree(subjectInfo.getSubjectTree());
            subjectList.add(subject);
        }
        vo.setClassifications(subjectList);
        vo.setCatalogName(catalog.getName());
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

}
