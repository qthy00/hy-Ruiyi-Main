package cn.iocoder.yudao.module.infra.dal.mysql.file;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.infra.controller.admin.file.vo.file.FilePageReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.file.FileMgrDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;


/**
 * 文件表（去重） Mapper
 *
 * @author 叶福东
 */
@Mapper
public interface FileMgrMapper extends BaseMapperX<FileMgrDO> {

    default PageResult<FileMgrDO> selectPage(FilePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<FileMgrDO>()
                .likeIfPresent(FileMgrDO::getName, reqVO.getName())
                .likeIfPresent(FileMgrDO::getPath, reqVO.getPath())
                .likeIfPresent(FileMgrDO::getType, reqVO.getType())
                .betweenIfPresent(FileMgrDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(FileMgrDO::getUpdateTime));
    }

    //default FileMgrDO selectByMd5(String md5){
    //    return selectOne(new LambdaQueryWrapperX<FileMgrDO>()
    //            .eq(FileMgrDO::getMd5, md5));
    //};

    @Select("select * from infra_file_mgr where md5 = #{md5} LIMIT 1")
    FileMgrDO selectByMd5(@Param("md5") String md5);

    @Update("update infra_file_mgr set deleted = 0 where id = #{id}")
    void updateByIdRecycle(Long id);
}