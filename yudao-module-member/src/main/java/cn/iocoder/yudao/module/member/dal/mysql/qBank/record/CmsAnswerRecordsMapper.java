package cn.iocoder.yudao.module.member.dal.mysql.qBank.record;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.member.dal.dataobject.qBank.record.CmsAnswerRecordsDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户答题记录 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsAnswerRecordsMapper extends BaseMapperX<CmsAnswerRecordsDO> {


    Long selectCountByCategoryId(@Param("categoryId") Long categoryId,
                                       @Param("userId") Long userId);

}