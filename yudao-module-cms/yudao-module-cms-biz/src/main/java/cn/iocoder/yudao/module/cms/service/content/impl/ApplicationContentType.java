package cn.iocoder.yudao.module.cms.service.content.impl;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.application.ApplicationVO;
import cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo.CmsPublishPipePropVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.BCmsContent;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsQuestionAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.application.BCmsApplicationDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.application.CmsApplicationDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.dto.ApplicationDTO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsQuestionAssignMapper;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.fixed.dict.ContentOpType;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import cn.iocoder.yudao.module.cms.service.content.IContentType;
import cn.iocoder.yudao.module.cms.service.content.application.CmsApplicationService;
import cn.iocoder.yudao.module.cms.service.property.impl.DownloadRemoteImage;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.DATA_NOT_FOUND_BY_ID;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.PARAMS_NOT_EXISTS;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 05:03
 **/
@Component(IContentType.BEAN_NAME_PREFIX + ApplicationContentType.ID)
@RequiredArgsConstructor
public class ApplicationContentType implements IContentType {

    public final static String ID = "application";

    private final static String NAME = "资源下载";

    private final CmsSiteService siteService;

    private final CmsColumnService catalogService;

    private final CmsPublishPipeService publishPipeService;

    private final CmsApplicationService applicationService;

    private final CmsContentService contentService;

    private final CmsQuestionAssignMapper questionAssignMapper;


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
        return "cms/application/editor";
    }

    @Override
    public IContent<?> newContent() {
        return new ApplicationContent();
    }

    @Override
    public IContent<?> loadContent(CmsContentDO xContent) {
        List<CmsQuestionAssignDO> classifications = questionAssignMapper
                .selectList(CmsQuestionAssignDO::getInfoId, xContent.getId());
        xContent.setClassifications(BeanUtils.toBean(classifications, CmsClassificationsReqVO.class));

        ApplicationContent applicationContent = new ApplicationContent();
        applicationContent.setContentEntity(xContent);
        CmsApplicationDO application = this.applicationService.dao().getById(xContent.getId());
        applicationContent.setExtendEntity(application);
        return applicationContent;
    }

    @Override
    public List<IContent<?>> loadContentList(List<CmsContentDO> xContentList, AdminUserRespDTO operator) {
        if (CollUtil.isEmpty(xContentList)) {
            return Collections.emptyList();
        }

        List<Long> ids = xContentList.stream().map(CmsContentDO::getId).toList();
        // 查询栏目分类信息，并按内容ID分组
        Map<Long, List<CmsQuestionAssignDO>> classificationMap = questionAssignMapper
                .selectList(CmsQuestionAssignDO::getInfoId, ids)
                .stream()
                .collect(Collectors.groupingBy(CmsQuestionAssignDO::getInfoId));

        // 查询扩展应用数据并构建映射
        Map<Long, CmsApplicationDO> appMap = applicationService.dao()
                .listByIds(ids)
                .stream()
                .collect(Collectors.toMap(CmsApplicationDO::getContentId, Function.identity()));

        // 构建结果列表
        return xContentList.stream().map(content -> {
            List<CmsQuestionAssignDO> assigns = classificationMap.getOrDefault(content.getId(), Collections.emptyList());
            content.setClassifications(BeanUtils.toBean(assigns, CmsClassificationsReqVO.class));

            ApplicationContent contentWrapper = new ApplicationContent();
            contentWrapper.setOperator(operator);
            contentWrapper.setContentEntity(content);
            contentWrapper.setExtendEntity(appMap.get(content.getId())); // 可能为 null，无需判断
            return contentWrapper;
        }).collect(Collectors.toList());
    }

    @Override
    public IContent<?> readFrom(InputStream is) {
        ApplicationDTO dto = JsonUtils.parseInputStream(is, ApplicationDTO.class);
        return readFrom0(dto);
    }

    private ApplicationContent readFrom0(ApplicationDTO dto) {
        // 内容基础信息
        CmsContentDO contentEntity = dto.convertToContentEntity(this.contentService);
        // 文章扩展信息
        CmsApplicationDO extendEntity = new CmsApplicationDO();
        if (ContentOpType.UPDATE.equals(dto.getOpType())) {
            Optional<CmsApplicationDO> opt = this.applicationService.dao().getOptById(contentEntity.getId());
            if (opt.isPresent()) {
                extendEntity = opt.get();
            }
        }
        BeanUtils.copyProperties(dto, extendEntity);
        extendEntity.setContentId(contentEntity.getId());
        ApplicationContent content = new ApplicationContent();
        content.setContentEntity(contentEntity);
        content.setExtendEntity(extendEntity);
        content.setParams(dto.getParams());
        if (content.hasExtendEntity() && StringUtils.isEmpty(extendEntity.getContentHtml())) {
            throw exception(PARAMS_NOT_EXISTS, "contentHtml");
        }
        return content;
    }

    @Override
    public ContentVO initEditor(Long catalogId, Long contentId) {
        ApplicationVO vo;

        List<CmsClassificationsRespVO> classifications = new ArrayList<>();
        Map<String, Map<String, Object>> props = null;

        CmsColumnDO catalog = this.catalogService.getCatalog(catalogId);
        if (catalog == null) {
            throw exception(DATA_NOT_FOUND_BY_ID, "catalogId", catalogId);
        }

        if (IdUtils.validate(contentId)) {
            CmsContentDO contentEntity = this.contentService.dao().getById(contentId);
            if(contentEntity == null){
                throw exception(DATA_NOT_FOUND_BY_ID, "contentId", contentId);
            }
            CmsApplicationDO extendEntity = this.applicationService.dao().getById(contentId);
            vo = ApplicationVO.newInstance(contentEntity, extendEntity);
            props = contentEntity.getPublishPipeProps();
            classifications = this.contentService.getClassifications(contentId);
        } else {
            vo = new ApplicationVO();
            vo.setId(IdUtils.getSnowflakeId());
            vo.setContentType(ID);
            CmsSiteDO site = siteService.getSite(catalog.getSiteId());
            vo.setDownloadRemoteImage(DownloadRemoteImage.getValue(site.getConfigProps()));
            // 发布通道初始数据
            List<CmsPublishPipeDO> publishPipes = this.publishPipeService.getPublishPipeList(catalog.getSiteId());
            vo.setPublishPipe(publishPipes.stream().map(CmsPublishPipeDO::getCode).toArray(String[]::new));
            CmsClassificationsRespVO classification = new CmsClassificationsRespVO()
                    .setCategoryId(catalog.getId())
                    .setCategoryName(catalog.getName());
            classifications.add(classification);
        }
        // 发布通道模板数据
        List<CmsPublishPipePropVO> publishPipeProps = this.publishPipeService.getPublishPipeProps(catalog.getSiteId(),
                CmsPublishPipeProp.PublishPipePropUseType.Content, props);
        vo.setPublishPipeProps(publishPipeProps);
        vo.setClassifications(classifications);
        return vo;
    }

    @Override
    public void recover(BCmsContent backupContent) {
        this.contentService.dao().recover(backupContent);

        if (!YesOrNo.isYes(backupContent.getLinkFlag()) && !ContentCopyType.isMapping(backupContent.getCopyType())) {
            BCmsApplicationDO backupArticle = this.applicationService.dao()
                    .getOneBackup(new LambdaQueryWrapper<BCmsApplicationDO>()
                    .eq(BCmsApplicationDO::getContentId, backupContent.getId())
                    .eq(BCmsApplicationDO::getBackupRemark, DataSourceEnum.BACKUP_REMARK_DELETE));
            this.applicationService.dao().recover(backupArticle);
        }
    }

    @Override
    public void deleteBackups(Long contentId) {
        this.contentService.dao().deleteBackups(new LambdaQueryWrapper<BCmsContent>()
                .eq(BCmsContent::getId, contentId)
                .eq(BCmsContent::getBackupRemark, DataSourceEnum.BACKUP_REMARK_DELETE));
        this.applicationService.dao().deleteBackups(new LambdaQueryWrapper<BCmsApplicationDO>()
                .eq(BCmsApplicationDO::getContentId, contentId)
                .eq(BCmsApplicationDO::getBackupRemark, DataSourceEnum.BACKUP_REMARK_DELETE));
    }

    @Override
    public void deleteBatch(List<IContent<?>> contentEntityList) {
        // 提取主表实体
        List<CmsContentDO> contentEntities = contentEntityList.stream()
                .map(IContent::getContentEntity).toList();
        // 提取扩展表实体，并安全转换为 CmsApplicationDO
        List<CmsApplicationDO> extendEntities = contentEntityList.stream()
                .map(IContent::getExtendEntity)
                .filter(e -> e instanceof CmsApplicationDO)
                .map(e -> (CmsApplicationDO) e)
                .toList();

        this.contentService.dao().deleteByIdsAndBackup(contentEntities);
        this.applicationService.dao().deleteByIdsAndBackup(extendEntities);
    }

}
