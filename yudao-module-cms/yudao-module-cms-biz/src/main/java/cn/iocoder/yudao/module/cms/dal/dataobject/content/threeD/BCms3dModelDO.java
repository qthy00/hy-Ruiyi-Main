package cn.iocoder.yudao.module.cms.dal.dataobject.content.threeD;

import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.framework.datasource.domain.BackupBaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.time.LocalDateTime;

/**
 * 三维模型 备份 DO
 *
 * @author Lilia
 */
@TableName(value = BCms3dModelDO.TABLE_NAME, autoResultMap = true)
@Data
public class BCms3dModelDO extends BackupBaseEntity<Cms3dModelDO> {

    public static final String TABLE_NAME = DataSourceEnum.BACKUP_TABLE_PREFIX + Cms3dModelDO.TABLE_NAME;

    /**
     * 编号
     */
    private Long id;
    /**
     * 所属主表id
     */
    private Long contentId;
    /**
     * 所属站点id
     */
    private Long siteId;
    /**
     * 模型名称
     */
    private String modelName;
    /**
     * 文件格式
     */
    private String format;
    /**
     * 文件大小-保存字节数后转对应M,G等单位
     */
    private Long fileSize;

    @TableField(exist = false)
    private String fileSizeName;
    /**
     * 文件MD5值
     */
    private String md5;
    /**
     * 面数量，如10000=1万面，影响性能
     */
    private Integer polyCount;
    /**
     * 顶点数量（模型精细度参考）
     */
    private Integer vertexCount;
    /**
     * 是否包含纹理：0=否，1=是
     */
    private Boolean texture;
    /**
     * 纹理分辨率
     */
    private String textureResolution;
    /**
     * 材质类型（如PBR物理渲染、标准材质、卡通材质）
     */
    private String materialType;
    /**
     * 兼容软件
     */
    private String compatibleSoftware;
    /**
     * 支持渲染器
     */
    private String rendererSupport;
    /**
     * 是否带骨骼绑定：0=否，1=是
     */
    private Boolean rigged;
    /**
     * 是否包含动画：0=否，1=是
     */
    private Boolean animated;
    /**
     * 模型作者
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
     * 预览视频（展示模型旋转/动画效果，无则为空）
     */
    private String previewVideo;
    /**
     * 预览图，缩略图
     */
    private String previewImage;
    /**
     * 高清预览图
     */
    private String previewImageHigh;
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

    @Override
    public Cms3dModelDO toSourceEntity() {
        Cms3dModelDO entity = new Cms3dModelDO();
        BeanUtils.copyProperties(this, entity);
        return entity;
    }

}