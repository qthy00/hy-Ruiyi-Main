package cn.iocoder.yudao.module.cms.dal.dataobject.content;

import cn.iocoder.yudao.framework.datasource.domain.IBackupEntity;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseNoDelDO;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import org.apache.ibatis.type.JdbcType;

import java.time.LocalDateTime;

/**
 * @author Lilia
 * @Description 内容模型备份表的通用字段
 * @date 2025/11/1 11:11
 **/
@Data
public abstract class BaseBackupContentDO<T> extends BaseNoDelDO implements IBackupEntity<T> {

    /**
     * 备份ID
     */
    @TableId(value = "backup_id", type = IdType.INPUT)
    private Long backupId;

    /**
     * 原索引ID
     */
    private Long id;

    /**
     * 所属内容ID（主表ID）
     */
    private Long contentId;
    /**
     * 所属站点id
     */
    private Long siteId;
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
    @TableField(exist = false)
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

    /**
     * 备份时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime backupTime;

    /**
     * 备份操作人
     */
    @TableField(fill = FieldFill.INSERT, jdbcType = JdbcType.VARCHAR)
    private String backupBy;

    /**
     * 备注
     */
    private String backupRemark;

    @Override
    public void setBackupRemark(String remark){
        this.backupRemark = remark;
    }

    @Override
    public void setBackupId(Long backupId){
        this.backupId = backupId;
    }

}
