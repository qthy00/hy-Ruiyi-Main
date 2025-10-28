package cn.iocoder.yudao.module.cms.controller.admin.content.vo.book;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.book.CmsBookDO;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 23:20
 **/
@Getter
@Setter
public class CmsBookVO extends ContentVO {

    /**
     * 图书名称
     */
    private String bookName;
    /**
     * 文件格式
     */
    private String format;
    /**
     * 图书语言
     */
    private Integer language;
    /**
     * 文件大小-保存字节数后转对应M,G等单位
     */
    private Long fileSize;

    private String fileSizeName;
    /**
     * 文件MD5值
     */
    private String md5;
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
     * 作者
     */
    private String author;
    /**
     * 版权信息
     */
    private String copyright;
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
     * 发布日期
     */
    private LocalDateTime releaseDate;
    /**
     * 封面图
     */
    private String cover;
    /**
     * 图片集（多张图片URL用逗号分隔）
     */
    private String imageSet;
    /**
     * 详情
     */
    private String detail;
    /**
     * 是否下载远程图片
     */
    private Boolean downloadRemoteImage;
    /**
     * 下载收费模式开关（0=免费，1=会员免费，2=积分下载，3=金额下载）
     */
    private Integer payMode;
    /**
     * 下载所需金额（单位：分）
     */
    private Integer downloadPrice;
    /**
     * 累计下载次数
     */
    private Long downloadCount;
    /**
     * 下载消耗积分
     */
    private Integer downloadPoint;
    /**
     * 下载地址-站内
     */
    private String downloadUrl;
    /**
     * 下载地址-网盘
     */
    private String downloadUrlWp;
    /**
     * 下载地址-采集
     */
    private String downloadUrlCj;
    /**
     * 解压密码（仅压缩包资源，无则为空）
     */
    private String extractPassword;

    public static CmsBookVO newInstance(CmsContentDO content, CmsBookDO book) {
        CmsBookVO vo = new CmsBookVO();
        vo.initByContent(content, true);
        if (Objects.nonNull(book)) {
            vo.setBookName(book.getBookName());
            vo.setFormat(book.getFormat());
            vo.setLanguage(book.getLanguage());
            vo.setFileSize(book.getFileSize());
            vo.setFileSizeName(book.getFileSizeName());
            vo.setMd5(book.getMd5());
            vo.setWordCount(book.getWordCount());
            vo.setPageCount(book.getPageCount());
            vo.setCountry(book.getCountry());
            vo.setPublisher(book.getPublisher());
            vo.setVersion(book.getVersion());
            vo.setAuthor(book.getAuthor());
            vo.setCopyright(book.getCopyright());
            vo.setPublisherWebsite(book.getPublisherWebsite());
            vo.setIsbn(book.getIsbn());
            vo.setReleaseDate(book.getReleaseDate());
            vo.setCover(book.getCover());
            vo.setImageSet(book.getImageSet());
            vo.setDetail(book.getDetail());
            vo.setDownloadRemoteImage(book.getDownloadRemoteImage());
            vo.setPayMode(book.getPayMode());
            vo.setDownloadPrice(book.getDownloadPrice());
            vo.setDownloadCount(book.getDownloadCount());
            vo.setDownloadPoint(book.getDownloadPoint());
            vo.setDownloadUrl(book.getDownloadUrl());
            vo.setDownloadUrlWp(book.getDownloadUrlWp());
            vo.setDownloadUrlCj(book.getDownloadUrlCj());
            vo.setExtractPassword(book.getExtractPassword());
        }
        return vo;
    }
}
