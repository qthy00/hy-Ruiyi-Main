package cn.iocoder.yudao.module.cms.dal.dto.content;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.wps.CmsWpsDO;
import lombok.Data;
import org.springframework.beans.BeanUtils;

/**
 * @author Lilia
 * @Description
 * @date 2025/4/8 17:59
 **/
@Data
public class CmsWpsDTO extends ContentDTO {

    private CmsWpsDO wpsInfo;

//    /**
//     * 文档名称
//     */
//    private String fileName;
//    /**
//     * 文档语言
//     */
//    private Integer language;
//    /**
//     * 总字数
//     */
//    private Integer wordCount;
//    /**
//     * 总页数（0表示未知）
//     */
//    private Integer pageCount;
//    /**
//     * 文档版式，横版 1 ，竖版 0 ，方版 2
//     */
//    private Integer layout;
//    /**
//     * 主色调，如#FF0000
//     */
//    private List<String> colors;
//    /**
//     * 版权授权范围：个人非商用、企业商用
//     */
//    private CopyrightScopeEnum copyrightScope;
//    /**
//     * 图片集（多张图片URL用逗号分隔）
//     */
//    private List<String> imageSet;


    public static CmsWpsDTO newInstance(CmsContentDO content, CmsWpsDO wps, boolean preview) {
        CmsWpsDTO dto = new CmsWpsDTO();
        dto.initByContent(content, preview);
        BeanUtils.copyProperties(wps, dto);
        return dto;
    }
}
