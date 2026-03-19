package cn.iocoder.yudao.module.cms.service.content;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.spring.SpringUtils;
import cn.iocoder.yudao.module.cms.controller.admin.words.vo.CmsTagsRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsTagWordDO;
import cn.iocoder.yudao.module.cms.service.words.CmsTagWordService;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/6/5 07:35
 **/
@Component
public class ContentTagConvert {

    private static final CmsTagWordService tagWordService = SpringUtils.getBean(CmsTagWordService.class);


    public static List<CmsTagsRespVO> convertTag(List<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return List.of();
        }
        List<CmsTagWordDO> words = tagWordService.getTagWords(tagIds);
        return BeanUtils.toBean(words, CmsTagsRespVO.class);
    }


    public static List<Long> convertTagId(List<CmsTagsRespVO> tags) {
        if (tags == null || tags.isEmpty()) {
            return Collections.emptyList();
        }
        return tags.stream().map(CmsTagsRespVO::getId).toList();
    }
}
