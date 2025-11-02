package cn.iocoder.yudao.module.cms.dal.dto.content;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author Lilia
 * @Description  通用字段的DTO
 * @date 2025/11/2 05:42
 **/
@Data
public class BaseContentDTO extends ContentDTO {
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
     * 作者
     */
    private String author;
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

}
