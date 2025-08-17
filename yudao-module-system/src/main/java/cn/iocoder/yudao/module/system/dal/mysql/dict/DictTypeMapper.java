package cn.iocoder.yudao.module.system.dal.mysql.dict;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.controller.admin.dict.vo.type.DictTypePageReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.dict.DictTypeDO;
import cn.iocoder.yudao.module.system.enums.DictModuleEnum;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;

@Mapper
public interface DictTypeMapper extends BaseMapperX<DictTypeDO> {

    default PageResult<DictTypeDO> selectPage(DictTypePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<DictTypeDO>()
                .likeIfPresent(DictTypeDO::getName, reqVO.getName())
                .likeIfPresent(DictTypeDO::getType, reqVO.getType())
                .eqIfPresent(DictTypeDO::getStatus, reqVO.getStatus())
                .eqIfPresent(DictTypeDO::getModule, reqVO.getModule())
                .inIfPresent(DictTypeDO::getSiteId, reqVO.getSiteId())
                .betweenIfPresent(DictTypeDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(DictTypeDO::getId));
    }
    default Long selectForValidateUnique(Long id, String name, String type, DictModuleEnum module, Long siteId) {
        LambdaQueryWrapper<DictTypeDO> queryWrapper = new LambdaQueryWrapperX<DictTypeDO>()
                .neIfPresent(DictTypeDO::getId, id)
                .eqIfPresent(DictTypeDO::getSiteId, siteId)
                .and(q -> q
                        .eq(DictTypeDO::getName, name)
                        .or()
                        .eq(DictTypeDO::getType, type));
        if(module != null) {
            queryWrapper.eq(DictTypeDO::getModule, module.getStatus());
        }
        return selectCount(queryWrapper);
    }


    @Update("UPDATE system_dict_type SET deleted = 1, deleted_time = #{deletedTime} WHERE id = #{id}")
    void updateToDelete(@Param("id") Long id, @Param("deletedTime") LocalDateTime deletedTime);

}
