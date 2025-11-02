package cn.iocoder.yudao.module.cms.dal.mysql.content.download;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.download.BCmsCommonDownloadDO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Qualifier;

/**
 * 通用下载模型 备份 Mapper
 *
 * @author Lilia
 */
@Mapper
@Qualifier("bCmsCommonDownloadMapper")
public interface BCmsCommonDownloadMapper extends BaseMapperX<BCmsCommonDownloadDO> {



}