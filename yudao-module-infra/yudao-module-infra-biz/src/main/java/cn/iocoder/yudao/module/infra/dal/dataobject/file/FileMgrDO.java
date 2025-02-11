package cn.iocoder.yudao.module.infra.dal.dataobject.file;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 文件表（去重） DO
 *
 * @author 叶福东
 */
@TableName("infra_file_mgr")
@KeySequence("infra_file_mgr_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileMgrDO extends BaseDO {

    /**
     * 文件编号
     */
    @TableId
    private Long id;
    /**
     * 配置编号
     *
     * 关联 {@link FileConfigDO#getId()}
     *
     */
    private Long configId;
    /**
     * 初始文件名
     */
    private String name;
    /**
     * 初始文件md5
     */
    private String md5;
    /**
     * 初始文件大小
     */
    private Integer size;
    /**
     * 文件路径（服务器保存路径）
     */
    private String path;
    /**
     * 文件 URL（文件访问地址）
     */
    private String url;
    /**
     * 文件类型
     */
    private String type;
    /**
     * 修改后文件md5
     */
    private String mMd5;
    /**
     * 修改后文件大小
     */
    private Integer mSize;
    /**
     * 修改后文件路径（服务器保存路径）
     */
    private String mPath;
    /**
     * 修改后文件 URL（文件访问地址）
     */
    private String mUrl;
    /**
     * 文件类型
     */
    private String mType;
    /**
     * 文件类目
     */
    private String category;

}