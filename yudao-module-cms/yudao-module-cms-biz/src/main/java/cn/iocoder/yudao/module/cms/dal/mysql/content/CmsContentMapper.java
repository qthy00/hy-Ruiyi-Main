package cn.iocoder.yudao.module.cms.dal.mysql.content;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.util.MyBatisUtils;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentPageReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.esotericsoftware.minlog.Log;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 软件类资讯表 - 正常信息 Mapper
 *
 * @author 叶福东
 */
@Mapper
public interface CmsContentMapper extends BaseMapperX<CmsContentDO> {

    default PageResult<CmsContentDO> selectByColumnId(CmsContentPageReqVO reqVO) {
        String tableName = "cms_info_"+reqVO.getTableName();
        Long columnId = reqVO.getClassId();

        LambdaQueryWrapperX<CmsContentDO> queryWrapper = new LambdaQueryWrapperX<>();
        queryWrapper.eq(CmsContentDO::getClassId, columnId)
                .eqIfPresent(CmsContentDO::getInfoOriginal, reqVO.getInfoOriginal())
                .likeIfPresent(CmsContentDO::getTitle, reqVO.getTitle())
                .likeIfPresent(CmsContentDO::getTitleSub, reqVO.getTitleSub())
                .likeIfPresent(CmsContentDO::getKeyword, reqVO.getKeyword())
                .eqIfPresent(CmsContentDO::getPaid, reqVO.getPaid())
                .eqIfPresent(CmsContentDO::getComment, reqVO.getComment())
                .eqIfPresent(CmsContentDO::getStatus, reqVO.getStatus())
                .orderByDesc(CmsContentDO::getId);

        IPage<CmsContentDO> page = MyBatisUtils.buildPage(reqVO);
        selectPage(page, queryWrapper, tableName);
        return new PageResult<>(page.getRecords(), page.getTotal());
    }

    @Select("SELECT * FROM ${tableName} ${ew.customSqlSegment}")
    Page<CmsContentDO> selectPage(@Param("page") IPage<CmsContentDO> page, @Param(Constants.WRAPPER) LambdaQueryWrapperX<CmsContentDO> queryWrapper, @Param("tableName") String tableName);

    default CmsContentDO getContentDetail(Long id, String tableName){
        String tName = "cms_info_" + tableName;
        LambdaQueryWrapperX<CmsContentDO> queryWrapper = new LambdaQueryWrapperX<>();
        queryWrapper.eq(CmsContentDO::getId, id);
        return selectById(tName, queryWrapper);
    }


    @Select("SELECT * FROM ${tableName} ${ew.customSqlSegment}")
    CmsContentDO selectById(@Param("tableName") String tableName, @Param(Constants.WRAPPER) LambdaQueryWrapperX<CmsContentDO> queryWrapper);
}