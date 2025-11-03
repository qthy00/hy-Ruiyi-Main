package cn.iocoder.yudao.module.cms.dal.dataobject.content.download;

import cn.iocoder.yudao.framework.datasource.core.enums.DataSourceEnum;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.BaseBackupContentDO;
import cn.iocoder.yudao.module.cms.enums.CopyrightScopeEnum;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.springframework.beans.BeanUtils;

/**
 * 通用下载模型 备份 DO
 *
 * @author Lilia
 */
@TableName(value = BCmsCommonDownloadDO.TABLE_NAME, autoResultMap = true)
@Data
public class BCmsCommonDownloadDO extends BaseBackupContentDO<CmsCommonDownloadDO> {

    public static final String TABLE_NAME = DataSourceEnum.BACKUP_TABLE_PREFIX + CmsCommonDownloadDO.TABLE_NAME;


    /**
     * 文件名称
     */
    private String fileName;
    /**
     * 版权授权范围：个人非商用、企业商用
     */
    private CopyrightScopeEnum copyrightScope;


    @Override
    public CmsCommonDownloadDO toSourceEntity() {
        CmsCommonDownloadDO entity = new CmsCommonDownloadDO();
        BeanUtils.copyProperties(this, entity);
        return entity;
    }

}