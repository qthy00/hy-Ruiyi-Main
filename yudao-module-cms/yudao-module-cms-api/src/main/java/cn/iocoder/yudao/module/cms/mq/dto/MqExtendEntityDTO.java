package cn.iocoder.yudao.module.cms.mq.dto;

import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/12 15:54
 **/
@Data
public class MqExtendEntityDTO {
    /**
     * 文章正文（html格式）
     */
    private String contentHtml;

    /**
     * 是否下载远程图片
     */
    private Boolean downloadRemoteImage;

    /**
     * 分页标题
     */
    private String pageTitles;

    /**
     * 文档格式
     */
    private String format;
}
