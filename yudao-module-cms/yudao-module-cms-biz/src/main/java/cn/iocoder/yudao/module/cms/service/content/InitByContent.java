package cn.iocoder.yudao.module.cms.service.content;

import cn.iocoder.yudao.framework.common.util.string.StrUtils;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.CmsTagsRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import cn.iocoder.yudao.module.cms.fixed.dict.ContentAttribute;
import org.springframework.beans.BeanUtils;

import java.util.List;
import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/26 18:17
 **/
public interface InitByContent {


    void setAttributes(String[] attributes);

    void setLogo(String logo);

    void setImages(List<String> images);

    void setImagesSrc(List<String> imagesSrc);

    void setTags(List<CmsTagsRespVO> tags);

    default void initByContent(CmsContentDO content, boolean preview) {
        BeanUtils.copyProperties(content, this);
        this.setAttributes(ContentAttribute.convertStr(content.getAttributes()));
        if (StrUtils.isNotEmpty(content.getImages())) {
            this.setLogo(content.getImages().get(0));
            if (preview) {
                this.setImagesSrc(content.getImages().stream().map(InternalUrlUtils::getActualPreviewUrl).toList());
            }
        } else {
            this.setImages(List.of());
            this.setImagesSrc(List.of());
        }
        this.setTags(ContentTagConvert.convertTag(content.getTags()));
    }
}
