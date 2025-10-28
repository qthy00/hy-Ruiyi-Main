package cn.iocoder.yudao.module.cms.controller.admin.content.vo.code;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.code.CmsCodeDO;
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
public class CmsCodeVO extends ContentVO {

    /**
     * 代码名称
     */
    private String codeName;
    /**
     * 文件格式
     */
    private String format;
    /**
     * 开发语言，如Java，Python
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
     * 源码版本，如v2.1.0
     */
    private String version;
    /**
     * 支持操作系统
     */
    private Integer osSupport;
    /**
     * 运行环境要求
     */
    private String environment;
    /**
     * 演示地址
     */
    private String demoUrl;
    /**
     * 开源协议
     */
    private String licenseType;
    /**
     * 作者/厂商
     */
    private String author;
    /**
     * 版权归属,单独管理,int 单选
     */
    private Integer copyright;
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
     * 预览图，缩略图
     */
    private String previewImage;
    /**
     * 原图封面（无压缩）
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
     * 代码仓库地址
     */
    private String repositoryUrl;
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

    public static CmsCodeVO newInstance(CmsContentDO content, CmsCodeDO code) {
        CmsCodeVO vo = new CmsCodeVO();
        vo.initByContent(content, true);
        if (Objects.nonNull(code)) {
            vo.setCodeName(code.getCodeName());
            vo.setFormat(code.getFormat());
            vo.setLanguage(code.getLanguage());
            vo.setFileSize(code.getFileSize());
            vo.setFileSizeName(code.getFileSizeName());
            vo.setMd5(code.getMd5());
            vo.setVersion(code.getVersion());
            vo.setOsSupport(code.getOsSupport());
            vo.setEnvironment(code.getEnvironment());
            vo.setDemoUrl(code.getDemoUrl());
            vo.setLicenseType(code.getLicenseType());
            vo.setAuthor(code.getAuthor());
            vo.setCopyright(code.getCopyright());
            vo.setCopyrightScope(code.getCopyrightScope());
            vo.setReleaseDate(code.getReleaseDate());
            vo.setCover(code.getCover());
            vo.setPreviewImage(code.getPreviewImage());
            vo.setOriginalImage(code.getOriginalImage());
            vo.setImageSet(code.getImageSet());
            vo.setDetail(code.getDetail());
            vo.setRepositoryUrl(code.getRepositoryUrl());
            vo.setDownloadRemoteImage(code.getDownloadRemoteImage());
            vo.setPayMode(code.getPayMode());
            vo.setDownloadPrice(code.getDownloadPrice());
            vo.setDownloadCount(code.getDownloadCount());
            vo.setDownloadPoint(code.getDownloadPoint());
            vo.setDownloadUrl(code.getDownloadUrl());
            vo.setDownloadUrlWp(code.getDownloadUrlWp());
            vo.setDownloadUrlCj(code.getDownloadUrlCj());
            vo.setExtractPassword(code.getExtractPassword());
        }
        return vo;
    }
}
