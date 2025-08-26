package cn.iocoder.yudao.module.tools.dal.dataobject.decrypt;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * zip压缩包 - 密码列表 DO
 *
 * @author Lilia
 */
@TableName("cms_tools_zip_md5_password_list")
@KeySequence("cms_tools_zip_md5_password_list_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ToolsZipDecryptPasswordDO extends BaseDO {

    /**
     * 索引id
     */
    @TableId
    private Long id;
    /**
     * 压缩包的MD5值（32位字符串），关联到MD5信息表
     */
    private String md5Hash;
    /**
     * 压缩包的解压密码
     */
    private String password;
    /**
     * 标记密码无效的用户数量
     */
    private Integer invalidCount;
    /**
     * 标记密码正确的用户数量
     */
    private Integer validCount;
    /**
     * 密码状态  0-待验证，1-有效，2-无效
     */
    private Integer status;
    /**
     * 备注
     */
    private String remark;

    // 计算有效率
    public double getValidRate() {
        double total = validCount + invalidCount;
        if (total == 0) {
            return 0;
        }
        return validCount / total;
    }

    public void updateStatusByVotes() {
        double validRate = getValidRate();
        if (validCount + invalidCount >= 5) { // 至少5人标记才变更状态
            if (validRate >= 0.6) {
                status = 1; // 有效
            } else if (validRate <= 0.3) {
                status = 2; // 无效
            } else {
                status = 0; // 待验证
            }
        }
    }
}
