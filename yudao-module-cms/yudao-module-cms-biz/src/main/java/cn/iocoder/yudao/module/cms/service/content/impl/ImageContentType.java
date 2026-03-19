package cn.iocoder.yudao.module.cms.service.content.impl;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.image.ImageUtils;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.media.ImageAlbumVO;
import cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo.CmsPublishPipePropVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.BCmsContent;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.BCmsImage;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsImageDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import cn.iocoder.yudao.module.cms.dal.dto.content.ImageAlbumDTO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentAssignMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.media.BCmsImageMapper;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import cn.iocoder.yudao.module.cms.service.content.IContentType;
import cn.iocoder.yudao.module.cms.service.content.media.CmsImageService;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeProp;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.io.FileUtils;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.DATA_NOT_FOUND_BY_ID;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/5 11:17
 **/
@Component(IContentType.BEAN_NAME_PREFIX + ImageContentType.ID)
@RequiredArgsConstructor
public class ImageContentType implements IContentType {

    public final static String ID = "image";

    private final static String NAME = "图片";

    private final CmsContentService contentService;

    private final CmsImageService imageService;

    private final CmsColumnService catalogService;

    private final CmsPublishPipeService publishPipeService;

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
    public int getOrder() {
        return 2;
    }

    @Override
    public String getComponent() {
        return "cms/imageAlbum/editor";
    }

    @Override
    public IContent<?> newContent() {
        return new ImageContent();
    }

    @Override
    public IContent<?> loadContent(CmsContentDO xContent) {
        List<CmsContentAssignDO> classifications = cmsContentAssignMapper
                .selectList(CmsContentAssignDO::getInfoId, xContent.getId());
        xContent.setClassifications(BeanUtils.toBean(classifications, CmsClassificationsReqVO.class));
        ImageContent imageContent = new ImageContent();
        imageContent.setContentEntity(xContent);

        List<CmsImageDO> list = imageService.dao().lambdaQuery()
                .eq(CmsImageDO::getContentId, xContent.getId())
                .orderByAsc(CmsImageDO::getSortFlag)
                .list();
        imageContent.setExtendEntity(list);
        return imageContent;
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
        List<CmsImageDO> images = this.imageService.dao().lambdaQuery()
                .in(CmsImageDO::getContentId, contentIds)
                .list();
        // 构建 contentId -> List<CmsImageDO> 映射，便于快速查找
        Map<Long, List<CmsImageDO>> imageMap = images.stream()
                .collect(Collectors.groupingBy(CmsImageDO::getContentId));
        // 封装结果
        return xContentList.stream().map(content -> {
            List<CmsContentAssignDO> assigns = classificationMap.getOrDefault(content.getId(), Collections.emptyList());
            content.setClassifications(BeanUtils.toBean(assigns, CmsClassificationsReqVO.class));

            ImageContent imageContent = new ImageContent();
            imageContent.setOperator(operator);
            imageContent.setContentEntity(content);
            imageContent.setExtendEntity(imageMap.get(content.getId()));
            return imageContent;
        }).collect(Collectors.toList());
    }

    @Override
    public IContent<?> readFrom(InputStream is) {
        ImageAlbumDTO dto = JsonUtils.parseInputStream(is, ImageAlbumDTO.class);
        return readFrom0(dto);
    }

    private ImageContent readFrom0(ImageAlbumDTO dto) {
        // 内容基础信息
        CmsContentDO contentEntity = dto.convertToContentEntity(this.contentService);
        // 图集扩展信息
        List<CmsImageDO> imageList = dto.getImageList();

        if(CollUtil.isNotEmpty(imageList) && CollUtil.isEmpty(contentEntity.getImages())){
            CmsImageDO image = imageList.getFirst();
            String thumbnailPath = ImageUtils.getThumbnailPath(image.getPath(), image.getWidth(), image.getHeight());
            contentEntity.setImages(List.of(thumbnailPath));
        }

        ImageContent content = new ImageContent();
        content.setContentEntity(contentEntity);
        content.setExtendEntity(imageList);
        content.setParams(dto.getParams());
        return content;
    }

    @Override
    public ContentVO initEditor(Long catalogId, Long contentId) {
        ImageAlbumVO vo;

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

            LambdaQueryWrapper<CmsImageDO> q = new LambdaQueryWrapper<CmsImageDO>().eq(CmsImageDO::getContentId, contentId)
                    .orderByAsc(CmsImageDO::getSortFlag);
            List<CmsImageDO> list = this.imageService.dao().list(q);
            list.forEach(img -> {
                img.setSrc(InternalUrlUtils.getActualPreviewUrl(img.getPath()));
                img.setFileSizeName(FileUtils.byteCountToDisplaySize(img.getFileSize()));
            });
            vo = ImageAlbumVO.newInstance(contentEntity, list);
            props = contentEntity.getPublishPipeProps();
            classifications = this.contentService.getClassifications(contentId);
        } else {
            vo = new ImageAlbumVO();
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
            BCmsImageMapper backupMapper = this.imageService.dao().getBackupMapper();
            List<BCmsImage> backupImages = backupMapper.selectList(new LambdaQueryWrapper<BCmsImage>()
                    .eq(BCmsImage::getContentId, backupContent.getId())
                    .eq(BCmsImage::getBackupRemark, DataSourceEnum.BACKUP_REMARK_DELETE));

            backupImages.forEach(backupImage -> this.imageService.dao().recover(backupImage));
        }
    }

    @Override
    public void deleteBackups(Long contentId) {
        this.contentService.dao().deleteBackups(new LambdaQueryWrapper<BCmsContent>()
                .eq(BCmsContent::getId, contentId)
                .eq(BCmsContent::getBackupRemark, DataSourceEnum.BACKUP_REMARK_DELETE));
        this.imageService.dao().deleteBackups(new LambdaQueryWrapper<BCmsImage>()
                .eq(BCmsImage::getContentId, contentId)
                .eq(BCmsImage::getBackupRemark, DataSourceEnum.BACKUP_REMARK_DELETE));
    }

    @Override
    public void deleteBatch(List<IContent<?>> contentEntityList) {
        String operatorUName = contentEntityList.getFirst().getOperatorUName();
        // 提取主表实体
        List<CmsContentDO> contentEntities = contentEntityList.stream()
                .map(IContent::getContentEntity).toList();

        // 提取扩展表实体，并安全转换为 CmsApplicationDO
        List<Long> imageIds = contentEntityList.stream()
                .filter(e -> e instanceof ImageContent)
                .map(e -> (ImageContent) e)
                .flatMap(qc -> qc.getExtendEntity().stream())
                .map(CmsImageDO::getId)
                .toList();

        this.contentService.dao().deleteByIdsAndBackup(contentEntities);
        this.imageService.dao().deleteByContentIdAndBackup(imageIds, operatorUName);
    }
}
