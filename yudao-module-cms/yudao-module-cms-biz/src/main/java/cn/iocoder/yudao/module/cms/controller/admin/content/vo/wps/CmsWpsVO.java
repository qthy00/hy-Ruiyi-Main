package cn.iocoder.yudao.module.cms.controller.admin.content.vo.wps;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.wps.CmsWpsDO;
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
public class CmsWpsVO extends ContentVO {

    /**
     * 文档名称
     */
    private String fileName;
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
     * 文档版式，横版，竖版，方版
     */
    private Integer layout;
    /**
     * 主色调，如#FF0000
     */
    private String colors;
    /**
     * 作者
     */
    private String author;
    /**
     * 版权信息
     */
    private String copyright;
    /**
     * 版权授权范围：个人非商用、企业商用
     */
    private String copyrightScope;
    /**
     * 发布日期
     */
    private LocalDateTime releaseDate;
    /**
     * 封面图
     */
    private String cover;
    /**
     * 预览缩略图
     */
    private String preview;
    /**
     * 原图封面（无压缩，用于详情页展示）
     */
    private String originalImage;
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
    public static CmsWpsVO newInstance(CmsContentDO content, CmsWpsDO wps) {
        CmsWpsVO vo = new CmsWpsVO();
        vo.initByContent(content, true);
        if (Objects.nonNull(wps)) {
            vo.setFileName(wps.getFileName());
            vo.setFormat(wps.getFormat());
            vo.setLanguage(wps.getLanguage());
            vo.setFileSize(wps.getFileSize());
            vo.setFileSizeName(wps.getFileSizeName());
            vo.setMd5(wps.getMd5());
            vo.setWordCount(wps.getWordCount());
            vo.setPageCount(wps.getPageCount());
            vo.setLayout(wps.getLayout());
            vo.setColors(wps.getColors());
            vo.setAuthor(wps.getAuthor());
            vo.setCopyright(wps.getCopyright());
            vo.setCopyrightScope(wps.getCopyrightScope());
            vo.setReleaseDate(wps.getReleaseDate());
            vo.setCover(wps.getCover());
            vo.setPreview(wps.getPreview());
            vo.setOriginalImage(wps.getOriginalImage());
            vo.setImageSet(wps.getImageSet());
            vo.setDetail(wps.getDetail());
            vo.setDownloadRemoteImage(wps.getDownloadRemoteImage());
            vo.setPayMode(wps.getPayMode());
            vo.setDownloadPrice(wps.getDownloadPrice());
            vo.setDownloadCount(wps.getDownloadCount());
            vo.setDownloadPoint(wps.getDownloadPoint());
            vo.setDownloadUrl(wps.getDownloadUrl());
            vo.setDownloadUrlWp(wps.getDownloadUrlWp());
            vo.setDownloadUrlCj(wps.getDownloadUrlCj());
            vo.setExtractPassword(wps.getExtractPassword());
        }
        return vo;
    }
}
