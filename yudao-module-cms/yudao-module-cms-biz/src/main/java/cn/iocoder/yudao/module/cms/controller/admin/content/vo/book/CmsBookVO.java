package cn.iocoder.yudao.module.cms.controller.admin.content.vo.book;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.BaseContentVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.book.CmsBookDO;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 23:20
 **/
@Getter
@Setter
public class CmsBookVO extends BaseContentVO {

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

   

    public static CmsBookVO newInstance(CmsContentDO content, CmsBookDO book) {
        CmsBookVO vo = new CmsBookVO();
        vo.initByContent(content, true);
        if (Objects.nonNull(book)) {
            vo.setBookName(book.getBookName());
            vo.setLanguage(book.getLanguage());
            vo.setWordCount(book.getWordCount());
            vo.setPageCount(book.getPageCount());
            vo.setCountry(book.getCountry());
            vo.setPublisher(book.getPublisher());
            vo.setVersion(book.getVersion());
            vo.setPublisherWebsite(book.getPublisherWebsite());
            vo.setIsbn(book.getIsbn());
            vo.setImageSet(book.getImageSet());
        }
        return vo;
    }
}
