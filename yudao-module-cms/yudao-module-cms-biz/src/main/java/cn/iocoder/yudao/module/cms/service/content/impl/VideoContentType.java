package cn.iocoder.yudao.module.cms.service.content.impl;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.media.VideoAlbumVO;
import cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo.CmsPublishPipePropVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.BCmsContent;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.BCmsVideo;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.media.CmsVideoDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import cn.iocoder.yudao.module.cms.dal.dto.content.VideoAlbumDTO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentAssignMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.media.BCmsVideoMapper;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import cn.iocoder.yudao.module.cms.service.content.IContentType;
import cn.iocoder.yudao.module.cms.service.content.media.CmsVideoService;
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
 * @date 2025/3/5 11:31
 **/
@Component(IContentType.BEAN_NAME_PREFIX + VideoContentType.ID)
@RequiredArgsConstructor
public class VideoContentType implements IContentType {

    public final static String ID = "video";

    private final static String NAME = "视频";

    private final CmsContentService contentService;

    private final CmsVideoService videoService;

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
        return 4;
    }

    @Override
    public String getComponent() {
        return "cms/videoAlbum/editor";
    }

    @Override
    public IContent<?> newContent() {
        return new VideoContent();
    }

    @Override
    public IContent<?> loadContent(CmsContentDO xContent) {
        List<CmsContentAssignDO> classifications = cmsContentAssignMapper
                .selectList(CmsContentAssignDO::getInfoId, xContent.getId());
        xContent.setClassifications(BeanUtils.toBean(classifications, CmsClassificationsReqVO.class));

        VideoContent videoContent = new VideoContent();
        videoContent.setContentEntity(xContent);

        List<CmsVideoDO> list = videoService.dao().lambdaQuery()
                .eq(CmsVideoDO::getContentId, xContent.getId())
                .orderByAsc(CmsVideoDO::getSortFlag)
                .list();
        videoContent.setExtendEntity(list);
        return videoContent;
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
        List<CmsVideoDO> videos = this.videoService.dao().lambdaQuery()
                .in(CmsVideoDO::getContentId, contentIds)
                .list();

        // 构建 contentId -> List<CmsVideoDO> 映射，便于快速查找
        Map<Long, List<CmsVideoDO>> audioMap = videos.stream()
                .collect(Collectors.groupingBy(CmsVideoDO::getContentId));
        // 封装结果
        return xContentList.stream().map(content -> {
            List<CmsContentAssignDO> assigns = classificationMap.getOrDefault(content.getId(), Collections.emptyList());
            content.setClassifications(BeanUtils.toBean(assigns, CmsClassificationsReqVO.class));

            VideoContent videoContent = new VideoContent();
            videoContent.setOperator(operator);
            videoContent.setContentEntity(content);
            videoContent.setExtendEntity(audioMap.get(content.getId()));

            return videoContent;
        }).collect(Collectors.toList());
    }


    @Override
    public IContent<?> readFrom(InputStream is) {
        VideoAlbumDTO dto = JsonUtils.parseInputStream(is, VideoAlbumDTO.class);
        return readFrom0(dto);
    }

    private VideoContent readFrom0(VideoAlbumDTO dto) {
        // 内容基础信息
        CmsContentDO contentEntity = dto.convertToContentEntity(this.contentService);
        // 视频扩展信息
        List<CmsVideoDO> videoList = dto.getVideoList();

        VideoContent content = new VideoContent();
        content.setContentEntity(contentEntity);
        content.setExtendEntity(videoList);
        content.setParams(dto.getParams());
        return content;
    }

    @Override
    public ContentVO initEditor(Long catalogId, Long contentId) {
        VideoAlbumVO vo;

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
            List<CmsVideoDO> list = this.videoService.dao().lambdaQuery().eq(CmsVideoDO::getContentId, contentId)
                    .orderByAsc(CmsVideoDO::getSortFlag).list();
            list.forEach(video -> {
                video.setSrc(InternalUrlUtils.getActualPreviewUrl(video.getPath()));
                video.setFileSizeName(FileUtils.byteCountToDisplaySize(video.getFileSize()));
                if (StrUtils.isNotEmpty(video.getCover())) {
                    video.setCover(InternalUrlUtils.getActualPreviewUrl(video.getCover()));
                }
            });
            vo = VideoAlbumVO.newInstance(contentEntity, list);
            props = contentEntity.getPublishPipeProps();
            classifications = this.contentService.getClassifications(contentId);
        } else {
            vo = new VideoAlbumVO();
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
            BCmsVideoMapper backupMapper = this.videoService.dao().getBackupMapper();
            List<BCmsVideo> backups = backupMapper.selectList(new LambdaQueryWrapper<BCmsVideo>()
                    .eq(BCmsVideo::getContentId, backupContent.getId())
                    .eq(BCmsVideo::getBackupRemark, DataSourceEnum.BACKUP_REMARK_DELETE));

            backups.forEach(backupImage -> this.videoService.dao().recover(backupImage));
        }
    }

    @Override
    public void deleteBackups(Long contentId) {
        this.contentService.dao().deleteBackups(new LambdaQueryWrapper<BCmsContent>()
                .eq(BCmsContent::getId, contentId)
                .eq(BCmsContent::getBackupRemark, DataSourceEnum.BACKUP_REMARK_DELETE));
        this.videoService.dao().deleteBackups(new LambdaQueryWrapper<BCmsVideo>()
                .eq(BCmsVideo::getContentId, contentId)
                .eq(BCmsVideo::getBackupRemark, DataSourceEnum.BACKUP_REMARK_DELETE));
    }

    @Override
    public void deleteBatch(List<IContent<?>> contentEntityList) {
        String operatorUName = contentEntityList.getFirst().getOperatorUName();
        // 提取主表实体
        List<CmsContentDO> contentEntities = contentEntityList.stream()
                .map(IContent::getContentEntity).toList();

        // 提取扩展表实体，并安全转换为 CmsApplicationDO
        List<Long> videoIds = contentEntityList.stream()
                .filter(e -> e instanceof VideoContent)
                .map(e -> (VideoContent) e)
                .flatMap(qc -> qc.getExtendEntity().stream())
                .map(CmsVideoDO::getId)
                .toList();

        this.contentService.dao().deleteByIdsAndBackup(contentEntities);
        this.videoService.dao().deleteByContentIdAndBackup(videoIds, operatorUName);
    }
}
