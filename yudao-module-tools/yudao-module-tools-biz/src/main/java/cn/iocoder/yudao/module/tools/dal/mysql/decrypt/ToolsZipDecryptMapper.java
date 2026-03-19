package cn.iocoder.yudao.module.tools.dal.mysql.decrypt;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.tools.dal.dataobject.decrypt.ToolsZipDecryptDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * zip压缩包 - md5记录 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface ToolsZipDecryptMapper extends BaseMapperX<ToolsZipDecryptDO> {

    @Update("UPDATE cms_tools_zip_md5_info SET total_passwords = total_passwords + 1 WHERE id = #{id}")
    void incrementPasswordCount(@Param("id") Long id);
}