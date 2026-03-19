package cn.iocoder.yudao.module.tools.dal.mysql.decrypt;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.tools.dal.dataobject.decrypt.ToolsZipDecryptPasswordDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * zip压缩包 - 密码列表 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface ToolsZipDecryptPasswordMapper extends BaseMapperX<ToolsZipDecryptPasswordDO> {

    default List<ToolsZipDecryptPasswordDO> selectList(String md5) {
        return selectList(new LambdaQueryWrapperX<ToolsZipDecryptPasswordDO>()
                .eq(ToolsZipDecryptPasswordDO::getMd5Hash, md5)
                .orderByDesc(ToolsZipDecryptPasswordDO::getValidCount, ToolsZipDecryptPasswordDO::getCreateTime));
    }



}