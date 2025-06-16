package cn.iocoder.yudao.module.cms.service.internal.impl;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsQuestionAssignMapper;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.internal.IInternalDataType;
import cn.iocoder.yudao.module.cms.service.internal.InternalURL;
import cn.iocoder.yudao.module.cms.service.publish.CmsPublishService;
import freemarker.template.TemplateException;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.DATA_NOT_FOUND_BY_ID;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/26 17:39
 **/
@RequiredArgsConstructor
@Component(IInternalDataType.BEAN_NAME_PREFIX + InternalDataType_Content.ID)
public class InternalDataType_Content implements IInternalDataType {

    public final static String ID = "content";

    private final CmsContentService contentService;

    private final CmsPublishService publishService;

    private final CmsQuestionAssignMapper questionAssignMapper;

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getPageData(RequestData requestData) throws IOException, TemplateException {
        CmsContentDO content = contentService.dao().getById(requestData.getDataId());
        if(Objects.isNull(content)){
            throw exception(DATA_NOT_FOUND_BY_ID, "contentId", requestData.getDataId());
        }
        return publishService.getContentPageData(content, requestData);
    }

    @Override
    public String getLink(InternalURL internalUrl, int pageIndex, String publishPipeCode, boolean isPreview) {
        CmsContentDO content = contentService.dao().getById(internalUrl.getId());
        if(content == null){
            throw exception(DATA_NOT_FOUND_BY_ID, "contentId", internalUrl.getId());
        }
        List<Long> catalogIds = questionAssignMapper.getCategoryIdsByContentId(content.getId());
        if(CollUtil.isEmpty(catalogIds)){
            return "该信息尚未分配栏目";
        }
        Long catalogId = catalogIds.getFirst();
        return this.contentService.getContentLink(content, 1, publishPipeCode, isPreview, catalogId);
    }

    @Override
    public boolean isLinkData(Long id) {
        CmsContentDO content = contentService.dao().getById(id);
        if (Objects.isNull(content)) {
            return false;
        }
        return content.isLinkContent();
    }
}
