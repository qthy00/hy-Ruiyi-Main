package cn.iocoder.yudao.module.cms.dal.dataobject.content.media;

import cn.iocoder.yudao.framework.datasource.domain.IBackupable;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import cn.iocoder.yudao.framework.mybatis.core.type.StringListTypeHandler;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import org.springframework.beans.BeanUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 图片 DO
 *
 * @author Lilia
 */
@TableName(value = CmsImageDO.TABLE_NAME, autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsImageDO extends BaseDO implements IBackupable<BCmsImage> {

    public static final String TABLE_NAME = "cms_models_image";

    /**
     * 主键ID
     */
    @TableId
    private Long id;
    /**
     * 所属站点ID
     */
    private Long siteId;
    /**
     * 所属内容ID
     */
    private Long contentId;
    /**
     * 图片标题
     */
    private String imageName;
    /**
     * 格式
     */
    private String format;
    /**
     * 图片文件大小
     */
    private Long fileSize;


    @TableField(exist = false)
    private String fileSizeName;
    /**
     * 文件MD5
     */
    private String md5;
    /**
     * 图片宽度
     */
    private Integer width;
    /**
     * 图片高度
     */
    private Integer height;
    /**
     * 图片摘要
     */
    private String description;
    /**
     * 图片原文件名
     */
    private String fileName;
    /**
     * 图片路径
     */
    private String path;
    /**
     * 分辨率（如300dpi、72dpi，印刷素材关键参数）
     */
    private String resolution;
    /**
     * 图层数量
     */
    private String layerCount;
    /**
     * 色彩模式
     */
    private String colorMode;
    /**
     * 主色调
     */
    @TableField(typeHandler = StringListTypeHandler.class)
    private List<String> colors;
    /**
     * 版权归属,单独管理,int 单选
     */
    private Integer copyright;
    /**
     * 授权范围
     */
    private String copyrightScope;
    /**
     * 发布日期
     */
    private LocalDateTime releaseDate;
    /**
     * 作者
     */
    private String author;
    /**
     * 预览地址(缩略图地址）
     */
    private String preview;

    @TableField(exist = false)
    private String src;
    /**
     * 是否下载远程图片
     */
    private Boolean downloadRemoteImage;
    /**
     * 收费模式：0-免费，1-会员免费，2-积分，3-收费
     */
    private Integer payMode;
    /**
     * 下载所需金额（单位：分）
     */
    private Integer downloadPrice;
    /**
     * 下载次数
     */
    private Integer downloadCount;
    /**
     * 下载所需积分
     */
    private Integer downloadPoint;
    /**
     * 下载地址：站内
     */
    private String downloadUrl;
    /**
     * 下载地址：网盘
     */
    private String downloadUrlWp;
    /**
     * 下载地址：采集
     */
    private String downloadUrlCj;
    /**
     * 解压密码
     */
    private String extractPassword;

    /**
     * 排序字段
     */
    private Long sortFlag;
    /**
     * 备注
     */
    private String remark;

    @Override
    public BCmsImage toBackupEntity() {
        BCmsImage backupEntity = new BCmsImage();
        BeanUtils.copyProperties(this, backupEntity);
        return backupEntity;
    }

}