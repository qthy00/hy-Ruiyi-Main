package cn.iocoder.yudao.module.cms.dal.dto.resource;

import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/11/12 08:59
 **/
@Data
public class Properties_Wps {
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
     * 封面图(缩略图)
     */
    private String cover;
    /**
     * md5
     */
    private String md5;

}
