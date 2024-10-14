package cn.iocoder.yudao.module.infra.dal.mysql.file;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.infra.controller.admin.file.vo.file.FilePageReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.file.FileMgrDO;
import org.apache.ibatis.annotations.Mapper;


/**
 * 文件表（去重） Mapper
 *
 * @author 叶福东
 */
@Mapper
public interface FileMgrMapper extends BaseMapperX<FileMgrDO> {

    default PageResult<FileMgrDO> selectPage(FilePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<FileMgrDO>()
                .eqIfPresent(FileMgrDO::getPath, reqVO.getPath())
                .eqIfPresent(FileMgrDO::getType, reqVO.getType())
                .betweenIfPresent(FileMgrDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(FileMgrDO::getId));
    }

    default FileMgrDO selectByMd5(String md5){
        return selectOne(new LambdaQueryWrapperX<FileMgrDO>()
                .eq(FileMgrDO::getMd5, md5));
    };


}