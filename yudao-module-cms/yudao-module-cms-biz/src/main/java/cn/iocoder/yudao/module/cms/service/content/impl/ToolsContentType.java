package cn.iocoder.yudao.module.cms.service.content.impl;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.module.cms.controller.admin.column.vo.CmsColumnTagRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.tools.ToolsVO;
import cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo.CmsPublishPipePropVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.BCmsContent;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.tools.BCmsToolsDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.tools.CmsToolsDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.tools.CmsToolsHistory;
import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import cn.iocoder.yudao.module.cms.dal.dto.content.ToolsDTO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentAssignMapper;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.fixed.dict.ContentOpType;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import cn.iocoder.yudao.module.cms.service.content.IContentType;
import cn.iocoder.yudao.module.cms.service.content.tools.CmsToolsService;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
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

/**
 * @author Lilia
 * @Description
 * @date 2025/6/30 09:38
 **/

@Component(IContentType.BEAN_NAME_PREFIX + ToolsContentType.ID)
@RequiredArgsConstructor
public class ToolsContentType implements IContentType {

    public final static String ID = "tools";

    private final static String NAME = "工具";

    private final CmsColumnService catalogService;

    private final CmsPublishPipeService publishPipeService;

    private final CmsToolsService toolsService;

    private final CmsContentService contentService;

    private final CmsContentAssignMapper cmsContentAssignMapper;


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
        return "cms/article/editor";
    }

    @Override
    public IContent<?> newContent() {
        return new ToolsContent();
    }

    @Override
    public IContent<?> loadContent(CmsContentDO xContent) {
        List<CmsContentAssignDO> classifications = cmsContentAssignMapper
                .selectList(CmsContentAssignDO::getInfoId, xContent.getId());
        xContent.setClassifications(BeanUtils.toBean(classifications, CmsClassificationsReqVO.class));

        ToolsContent toolsContent = new ToolsContent();
        toolsContent.setContentEntity(xContent);
        CmsToolsDO tool = this.toolsService.dao().getById(xContent.getId());
        toolsContent.setExtendEntity(tool);
        return toolsContent;
    }

    @Override
    public List<IContent<?>> loadContentList(List<CmsContentDO> xContentList, AdminUserRespDTO operator) {
        if (CollUtil.isEmpty(xContentList)) {
            return Collections.emptyList();
        }

        List<Long> ids = xContentList.stream().map(CmsContentDO::getId).toList();

        // 查询栏目分类信息，并按内容ID分组
        Map<Long, List<CmsContentAssignDO>> classificationMap = cmsContentAssignMapper
                .selectList(CmsContentAssignDO::getInfoId, ids)
                .stream()
                .collect(Collectors.groupingBy(CmsContentAssignDO::getInfoId));

        // 构建 ID -> Article 映射，便于快速查找
        Map<Long, CmsToolsDO> toolsMap = this.toolsService.dao()
                .listByIds(ids)
                .stream()
                .collect(Collectors.toMap(CmsToolsDO::getContentId, Function.identity()));

        // 构建结果列表
        return xContentList.stream().map(content -> {
            List<CmsContentAssignDO> assigns = classificationMap.getOrDefault(content.getId(), Collections.emptyList());
            content.setClassifications(BeanUtils.toBean(assigns, CmsClassificationsReqVO.class));

            ToolsContent content0 = new ToolsContent();
            content0.setOperator(operator);
            content0.setContentEntity(content);
            content0.setExtendEntity(toolsMap.get(content.getId()));
            return content0;
        }).collect(Collectors.toList());
    }

    @Override
    public IContent<?> readFrom(InputStream is) {
        ToolsDTO dto = JsonUtils.parseInputStream(is, ToolsDTO.class);
        return readFrom0(dto);
    }

    private ToolsContent readFrom0(ToolsDTO dto) {
        // 内容基础信息
        CmsContentDO contentEntity = dto.convertToContentEntity(this.contentService);
        contentEntity.setSortFlag(Long.valueOf(dto.getSeries()));
        // 文章扩展信息
        CmsToolsDO extendEntity = new CmsToolsDO();
        if (ContentOpType.UPDATE.equals(dto.getOpType())) {
            // 加载原始扩展信息（如存在）
            this.toolsService.dao()
                    .getOptById(contentEntity.getId())
                    .ifPresent(existing -> {
                        BeanUtils.copyProperties(existing, extendEntity);
                        // 判断版本号是否变更
                        if (isVersionChanged(dto.getVersion(), existing.getVersion())) {
                            List<CmsToolsHistory> historyList = Optional
                                    .ofNullable(existing.getHistoryVersion())
                                    .orElseGet(ArrayList::new);

                            CmsToolsHistory history = new CmsToolsHistory()
                                .setVersion(existing.getVersion())
                                .setUpdateDescription(existing.getUpdateDescription())
                                .setReleaseNotes(existing.getReleaseNotes());
                            historyList.add(history);

                            extendEntity.setHistoryVersion(historyList);
                        }
                    });
        }

        BeanUtils.copyProperties(dto, extendEntity);
        extendEntity.setContentId(contentEntity.getId());
        extendEntity.setPath(dto.getSeries().toString());
        extendEntity.setName(dto.getTitle());
        if(CollUtil.isNotEmpty(dto.getImages())){
            extendEntity.setLogo(dto.getImages().getFirst());
        }

        ToolsContent content = new ToolsContent();
        content.setContentEntity(contentEntity);
        content.setExtendEntity(extendEntity);
        content.setParams(dto.getParams());
        return content;
    }

    private boolean isVersionChanged(String newVersion, String oldVersion) {
        return StringUtils.isNotBlank(newVersion)
                && StringUtils.isNotBlank(oldVersion)
                && !newVersion.equals(oldVersion);
    }

    @Override
    public ContentVO initEditor(Long catalogId, Long contentId) {
        ToolsVO vo;

        List<CmsClassificationsRespVO> classifications = new ArrayList<>();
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

            CmsToolsDO extendEntity = this.toolsService.dao().getById(contentId);
            vo = ToolsVO.newInstance(contentEntity, extendEntity);
            props = contentEntity.getPublishPipeProps();
            classifications = this.contentService.getClassifications(contentId);

            if(IdUtils.validate(extendEntity.getRelationCategory())){
                CmsColumnDO relationCate = this.catalogService.getCatalog(extendEntity.getRelationCategory());
                if(relationCate != null){
                    vo.setRelationCateInfo(new CmsColumnTagRespVO()
                            .setId(relationCate.getId())
                            .setName(relationCate.getName()));
                }
            }
        } else {
            vo = new ToolsVO();
            vo.setId(IdUtils.getSnowflakeId());
            vo.setContentType(ID);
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
            BCmsToolsDO backupTool = this.toolsService.dao().getOneBackup(new LambdaQueryWrapper<BCmsToolsDO>()
                    .eq(BCmsToolsDO::getContentId, backupContent.getId())
                    .eq(BCmsToolsDO::getBackupRemark, DataSourceEnum.BACKUP_REMARK_DELETE));
            this.toolsService.dao().recover(backupTool);
        }
    }

    @Override
    public void deleteBackups(Long contentId) {
        this.contentService.dao().deleteBackups(new LambdaQueryWrapper<BCmsContent>()
                .eq(BCmsContent::getId, contentId)
                .eq(BCmsContent::getBackupRemark, DataSourceEnum.BACKUP_REMARK_DELETE));
        this.toolsService.dao().deleteBackups(new LambdaQueryWrapper<BCmsToolsDO>()
                .eq(BCmsToolsDO::getContentId, contentId)
                .eq(BCmsToolsDO::getBackupRemark, DataSourceEnum.BACKUP_REMARK_DELETE));
    }

    @Override
    public void deleteBatch(List<IContent<?>> contentEntityList) {
        // 提取主表实体
        List<CmsContentDO> contentEntities = contentEntityList.stream()
                .map(IContent::getContentEntity).toList();
        // 提取扩展表实体，并安全转换为 CmsApplicationDO
        List<CmsToolsDO> extendEntities = contentEntityList.stream()
                .map(IContent::getExtendEntity)
                .filter(e -> e instanceof CmsToolsDO)
                .map(e -> (CmsToolsDO) e)
                .toList();

        this.contentService.dao().deleteByIdsAndBackup(contentEntities);
        this.toolsService.dao().deleteByIdsAndBackup(extendEntities);
    }
}
