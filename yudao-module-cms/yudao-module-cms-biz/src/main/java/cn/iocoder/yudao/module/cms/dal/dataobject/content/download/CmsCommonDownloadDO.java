package cn.iocoder.yudao.module.cms.dal.dataobject.content.download;

import cn.iocoder.yudao.framework.datasource.domain.IBackupable;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.BaseContentDO;
import cn.iocoder.yudao.module.cms.enums.CopyrightScopeEnum;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import org.springframework.beans.BeanUtils;

/**
 * 通用下载模型 DO
 *
 * @author Lilia
 */
@TableName(value = CmsCommonDownloadDO.TABLE_NAME, autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsCommonDownloadDO extends BaseContentDO implements IBackupable<BCmsCommonDownloadDO> {

    public static final String TABLE_NAME = "cms_models_download";


    /**
     * 文件名称
     */
    private String fileName;
    /**
     * 版权授权范围：个人非商用、企业商用
     */
    private CopyrightScopeEnum copyrightScope;



    @Override
    public BCmsCommonDownloadDO toBackupEntity() {
        BCmsCommonDownloadDO backupEntity = new BCmsCommonDownloadDO();
        BeanUtils.copyProperties(this, backupEntity);
        return backupEntity;
    }

}
