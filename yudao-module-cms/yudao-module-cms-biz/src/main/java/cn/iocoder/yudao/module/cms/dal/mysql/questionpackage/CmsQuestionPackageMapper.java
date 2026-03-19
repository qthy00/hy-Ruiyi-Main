package cn.iocoder.yudao.module.cms.dal.mysql.questionpackage;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dal.dataobject.questionpackage.CmsQuestionPackageDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 题库套餐 Mapper
 *
 * @author 系统生成
 */
@Mapper
public interface CmsQuestionPackageMapper extends BaseMapperX<CmsQuestionPackageDO> {

    default List<CmsQuestionPackageDO> selectListByColumnId(Long columnId) {
        return selectList(new LambdaQueryWrapperX<CmsQuestionPackageDO>()
                .eq(CmsQuestionPackageDO::getColumnId, columnId)
                .eq(CmsQuestionPackageDO::getStatus, 0)
                .orderByAsc(CmsQuestionPackageDO::getSort));
    }

    default CmsQuestionPackageDO selectByColumnIdAndStatus(Long columnId) {
        return selectOne(new LambdaQueryWrapperX<CmsQuestionPackageDO>()
                .eq(CmsQuestionPackageDO::getColumnId, columnId)
                .eq(CmsQuestionPackageDO::getStatus, 0)
                .orderByAsc(CmsQuestionPackageDO::getSort)
                .last("LIMIT 1"));
    }

}