package cn.iocoder.yudao.module.cms.service.content.impl;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.book.CmsBookVO;
import cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo.CmsPublishPipePropVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.BCmsContent;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.book.BCmsBookDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.book.CmsBookDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.dto.CmsBookDTO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentAssignMapper;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.fixed.dict.ContentOpType;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import cn.iocoder.yudao.module.cms.service.content.IContentType;
import cn.iocoder.yudao.module.cms.service.content.book.CmsBookService;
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
 * @date 2025/10/28 18:40
 **/
@Component(IContentType.BEAN_NAME_PREFIX + BookContentType.ID)
@RequiredArgsConstructor
public class BookContentType implements IContentType {

    public final static String ID = "book";

    private final static String NAME = "电子书";

    private final CmsSiteService siteService;

    private final CmsColumnService catalogService;

    private final CmsPublishPipeService publishPipeService;

    private final CmsBookService bookService;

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
        return "cms/book/editor";
    }

    @Override
    public IContent<?> newContent() {
        return new BookContent();
    }

    @Override
    public IContent<?> loadContent(CmsContentDO xContent) {
        List<CmsContentAssignDO> classifications = cmsContentAssignMapper
                .selectList(CmsContentAssignDO::getInfoId, xContent.getId());
        xContent.setClassifications(BeanUtils.toBean(classifications, CmsClassificationsReqVO.class));

        BookContent bookContent = new BookContent();
        bookContent.setContentEntity(xContent);
        CmsBookDO book = this.bookService.dao().getById(xContent.getId());
        bookContent.setExtendEntity(book);
        return bookContent;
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

        // 查询扩展应用数据并构建映射
        Map<Long, CmsBookDO> appMap = bookService.dao()
                .listByIds(ids)
                .stream()
                .collect(Collectors.toMap(CmsBookDO::getContentId, Function.identity()));

        // 构建结果列表
        return xContentList.stream().map(content -> {
            List<CmsContentAssignDO> assigns = classificationMap.getOrDefault(content.getId(), Collections.emptyList());
            content.setClassifications(BeanUtils.toBean(assigns, CmsClassificationsReqVO.class));

            BookContent contentWrapper = new BookContent();
            contentWrapper.setOperator(operator);
            contentWrapper.setContentEntity(content);
            contentWrapper.setExtendEntity(appMap.get(content.getId())); // 可能为 null，无需判断
            return contentWrapper;
        }).collect(Collectors.toList());
    }

    @Override
    public IContent<?> readFrom(InputStream is) {
        CmsBookDTO dto = JsonUtils.parseInputStream(is, CmsBookDTO.class);
        return readFrom0(dto);
    }

    private BookContent readFrom0(CmsBookDTO dto) {
        // 内容基础信息
        CmsContentDO contentEntity = dto.convertToContentEntity(this.contentService);
        // 文章扩展信息
        CmsBookDO extendEntity = new CmsBookDO();
        if (ContentOpType.UPDATE.equals(dto.getOpType())) {
            Optional<CmsBookDO> opt = this.bookService.dao().getOptById(contentEntity.getId());
            if (opt.isPresent()) {
                extendEntity = opt.get();
            }
        }

        BeanUtils.copyProperties(dto, extendEntity);
        extendEntity.setContentId(contentEntity.getId());
        BookContent content = new BookContent();
        content.setContentEntity(contentEntity);
        content.setExtendEntity(extendEntity);
        content.setParams(dto.getParams());
        if (content.hasExtendEntity() && StringUtils.isEmpty(extendEntity.getDetail())) {
            throw exception(PARAMS_NOT_EXISTS, "contentHtml");
        }
        return content;
    }

    @Override
    public ContentVO initEditor(Long catalogId, Long contentId) {
        CmsBookVO vo;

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
            CmsBookDO extendEntity = this.bookService.dao().getById(contentId);
            vo = CmsBookVO.newInstance(contentEntity, extendEntity);
            props = contentEntity.getPublishPipeProps();
            classifications = this.contentService.getClassifications(contentId);
        } else {
            vo = new CmsBookVO();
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
            BCmsBookDO backupArticle = this.bookService.dao()
                    .getOneBackup(new LambdaQueryWrapper<BCmsBookDO>()
                    .eq(BCmsBookDO::getContentId, backupContent.getId())
                    .eq(BCmsBookDO::getBackupRemark, DataSourceEnum.BACKUP_REMARK_DELETE));
            this.bookService.dao().recover(backupArticle);
        }
    }

    @Override
    public void deleteBackups(Long contentId) {
        this.contentService.dao().deleteBackups(new LambdaQueryWrapper<BCmsContent>()
                .eq(BCmsContent::getId, contentId)
                .eq(BCmsContent::getBackupRemark, DataSourceEnum.BACKUP_REMARK_DELETE));
        this.bookService.dao().deleteBackups(new LambdaQueryWrapper<BCmsBookDO>()
                .eq(BCmsBookDO::getContentId, contentId)
                .eq(BCmsBookDO::getBackupRemark, DataSourceEnum.BACKUP_REMARK_DELETE));
    }

    @Override
    public void deleteBatch(List<IContent<?>> contentEntityList) {
        // 提取主表实体
        List<CmsContentDO> contentEntities = contentEntityList.stream()
                .map(IContent::getContentEntity).toList();
        // 提取扩展表实体，并安全转换为 CmsBookDO
        List<CmsBookDO> extendEntities = contentEntityList.stream()
                .map(IContent::getExtendEntity)
                .filter(e -> e instanceof CmsBookDO)
                .map(e -> (CmsBookDO) e)
                .toList();

        this.contentService.dao().deleteByIdsAndBackup(contentEntities);
        this.bookService.dao().deleteByIdsAndBackup(extendEntities);
    }

}
