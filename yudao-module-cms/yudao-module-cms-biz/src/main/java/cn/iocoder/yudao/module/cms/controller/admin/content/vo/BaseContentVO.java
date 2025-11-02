package cn.iocoder.yudao.module.cms.controller.admin.content.vo;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author Lilia
 * @Description
 * @date 2025/11/2 16:12
 **/
@Data
public class BaseContentVO extends ContentVO{

    /**
     * 文件格式
     */
    private String format;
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
     * 版权信息
     */
    private String copyright;
    /**
     * 发布日期
     */
    private LocalDateTime releaseDate;
    /**
     * 封面图(缩略图)
     */
    private String cover;
    /**
     * 预览路径
     */
    private String src;
    /**
     * 详情
     */
    private String detail;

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

    // 通用赋值方法：抽取重复的属性拷贝逻辑
    protected <T> void initByBaseDO(T baseDO) {
        if (baseDO == null) return;
        // 利用反射或工具类拷贝属性（避免硬编码）
        BeanUtils.copyProperties(baseDO, this,
                // 排除子类特有的字段（如果有）
                "fileName", "codeName", "osSupport", "environment", "demoUrl",
                "copyrightScope", "licenseType", "repositoryUrl",
                "bookName", "wordCount", "pageCount", "publisher",
                "publisherWebsite", "isbn", "language", "layout",
                "softName", "softLogo", "previewVideo",
                "version", "softDev", "softWebsite", "softType", "softEnv",
                "description", "language", "country", "copyrightScope",
                 "controlType", "sortFlag", "imageSet",
                "modelName", "polyCount", "vertexCount", "texture", "textureResolution",
                "materialType", "compatibleSoftware", "rendererSupport", "rigged", "animated"

        );
    }
}
