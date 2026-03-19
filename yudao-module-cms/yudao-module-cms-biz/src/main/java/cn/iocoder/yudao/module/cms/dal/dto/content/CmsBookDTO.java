package cn.iocoder.yudao.module.cms.dal.dto.content;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.book.CmsBookDO;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/4/8 17:59
 **/
@Data
public class CmsBookDTO extends BaseContentDTO {
    /**
     * 图书名称
     */
    private String bookName;
    /**
     * 图书语言
     */
    private Integer language;
    /**
     * 总字数
     */
    private Integer wordCount;
    /**
     * 总页数（0表示未知）
     */
    private Integer pageCount;
    /**
     * 作品国籍
     */
    private Integer country;
    /**
     * 图书版本
     */
    private String version;
    /**
     * 出版社
     */
    private String publisher;
    /**
     * 出版社官网，单独管理
     */
    private Integer publisherWebsite;
    /**
     * ISBN编号（无则为空，国际标准书号）
     */
    private String isbn;
    /**
     * 图片集（多张图片URL用逗号分隔）
     */
    private List<String> imageSet;


    public static CmsBookDTO newInstance(CmsContentDO content, CmsBookDO book, boolean preview) {
        CmsBookDTO dto = new CmsBookDTO();
        dto.initByContent(content, preview);
        BeanUtils.copyProperties(book, dto);
        return dto;
    }
}
