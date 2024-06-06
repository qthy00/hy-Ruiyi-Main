package cn.iocoder.yudao.module.cms.dal.mysql.content;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.MPJLambdaWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.util.MyBatisUtils;
import cn.iocoder.yudao.module.cms.controller.admin.columnManager.vo.CmsColumnInfoTagRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentPageReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.columnManager.CmsColumnInfoTagDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.base.CaseFormat;
import org.apache.ibatis.annotations.*;
import org.slf4j.Logger;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import java.lang.reflect.Field;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 软件类资讯表 - 正常信息 Mapper
 *
 * @author 叶福东
 */
@Mapper
public interface CmsContentMapper extends BaseMapperX<CmsContentDO> {

    List<CmsContentDO> selectByColumnId(@Param("reqVO") CmsContentPageReqVO reqVO, @Param("tableName") String tableName, @Param("offset") Integer offset);
    long selectTotalCountByColumnId(@Param("reqVO") CmsContentPageReqVO reqVO, @Param("tableName") String tableName);
    List<CmsContentDO> selectByColumnIdWithoutTags(@Param("reqVO") CmsContentPageReqVO reqVO, @Param("tableName") String tableName, @Param("offset") Integer offset);
    long selectTotalCountByColumnIdWithoutTags(@Param("reqVO") CmsContentPageReqVO reqVO, @Param("tableName") String tableName);
    List<CmsContentDO> selectRecycleContent(@Param("reqVO") CmsContentPageReqVO reqVO, @Param("tableName") String tableName, @Param("offset") Integer offset);
    long selectTotalCountRecycle(@Param("reqVO") CmsContentPageReqVO reqVO, @Param("tableName") String tableName);

    List<CmsColumnInfoTagRespVO> getColumnInfoTag(@Param("id") Long id, @Param("tableName") String tableName, @Param("siteId") Long siteId);

    //default PageResult<CmsContentDO> selectByColumnId(CmsContentPageReqVO reqVO) {
    //    String tableName = "cms_info_" + reqVO.getTableName();
    //    Long columnId = reqVO.getClassId();
    //
    //    MPJLambdaWrapperX<CmsContentDO> query = new MPJLambdaWrapperX<CmsContentDO>()
    //            .eq(CmsContentDO::getDeleted, 0)
    //            .eqIfPresent(CmsContentDO::getInfoOriginal, reqVO.getInfoOriginal())
    //            .likeIfPresent(CmsContentDO::getTitle, reqVO.getTitle())
    //            .likeIfPresent(CmsContentDO::getTitleSub, reqVO.getTitleSub())
    //            .likeIfPresent(CmsContentDO::getKeyword, reqVO.getKeyword())
    //            .eqIfPresent(CmsContentDO::getRecommend, reqVO.getRecommend())
    //            .eqIfPresent(CmsContentDO::getComment, reqVO.getComment())
    //            .eqIfPresent(CmsContentDO::getStatus, reqVO.getStatus())
    //            .orderByDesc(CmsContentDO::getId);
    //    query.leftJoin(CmsColumnInfoTagDO.class, CmsColumnInfoTagDO::getInfoId, CmsContentDO::getId)
    //            .eq(CmsColumnInfoTagDO::getColumnId, columnId)
    //            .groupBy(CmsContentDO::getId);
    //    IPage<CmsContentDO> page = MyBatisUtils.buildPage(reqVO);
    //    selectPage(page, query, tableName);
    //    return new PageResult<>(page.getRecords(), page.getTotal());
    //}

    //default PageResult<CmsContentDO> selectRecycleContent(CmsContentPageReqVO reqVO) {
    //    String tableName = "cms_info_" + reqVO.getTableName();
    //    Long columnId = reqVO.getClassId();
    //
    //    MPJLambdaWrapperX<CmsContentDO> queryWrapper = new MPJLambdaWrapperX<CmsContentDO>()
    //            .eq(CmsContentDO::getDeleted, 1)
    //            .likeIfPresent(CmsContentDO::getTitle, reqVO.getTitle())
    //            .eqIfPresent(CmsContentDO::getInfoOriginal, reqVO.getInfoOriginal())
    //            .orderByDesc(CmsContentDO::getId);
    //    queryWrapper.leftJoin(CmsColumnInfoTagDO.class, CmsColumnInfoTagDO::getInfoId, CmsContentDO::getId)
    //            .eq(CmsColumnInfoTagDO::getColumnId, columnId)
    //            .groupBy(CmsContentDO::getId);
    //
    //    IPage<CmsContentDO> page = MyBatisUtils.buildPage(reqVO);
    //    selectPage(page, queryWrapper, tableName);
    //    return new PageResult<>(page.getRecords(), page.getTotal());
    //}

    @Select("SELECT * FROM ${tableName} t " +
            "LEFT JOIN cms_column_info_tag t1 ON t.id = t1.info_id " +
            "${ew.customSqlSegment}")
    Page<CmsContentDO> selectPage(
            @Param("page") IPage<CmsContentDO> page,
            @Param(Constants.WRAPPER) MPJLambdaWrapperX<CmsContentDO> queryWrapper,
            @Param("tableName") String tableName);


    default CmsContentDO getContentDetail(Long id, String tableName) {
        String tName = "cms_info_" + tableName;
        LambdaQueryWrapperX<CmsContentDO> queryWrapper = new LambdaQueryWrapperX<>();
        queryWrapper.eq(CmsContentDO::getId, id);
        return selectById(tName, queryWrapper);
    }

    @Select("SELECT * FROM ${tableName} ${ew.customSqlSegment}")
    CmsContentDO selectById(@Param("tableName") String tableName, @Param(Constants.WRAPPER) LambdaQueryWrapperX<CmsContentDO> queryWrapper);

    default Long insertContent(CmsContentDO content, String tableName, JdbcTemplate jdbcTemplate) throws IllegalAccessException {
        String tName = "cms_info_" + tableName;
        String insertColumnsAndValues = buildInsertColumnsAndValues(content);
        String insertSql = "INSERT INTO " + tName + insertColumnsAndValues;

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> connection.prepareStatement(insertSql, new String[]{"id"}), keyHolder);

        return Objects.requireNonNull(keyHolder.getKey()).longValue();
    }

    @Insert("${insertSql}")
    void insert(@Param("insertSql") String insertSql);

    default void updateContent(CmsContentDO content, String tableName) throws IllegalAccessException {
        String tName = "cms_info_" + tableName;
        String updateColumnsAndValues = buildUpdateColumnsAndValues(content);
        String updateSql = "UPDATE " + tName + " SET " + updateColumnsAndValues + " WHERE id = " + content.getId();
        update(updateSql);
    }

    @Update("${updateSql}")
    void update(@Param("updateSql") String updateSql);

    default void deleteContent(Long id, String tableName, Long updater) {
        String tName = "cms_info_" + tableName;
        logicDelete(tName, id, updater);
    }

    @Update("UPDATE ${tableName} SET deleted = 1, updater =#{updater} WHERE id =  #{id}")
    void logicDelete(@Param("tableName") String tableName, @Param("id") Long id, @Param("updater") Long updater);


    default void deleteRecycleContent(Long id, String tableName) {
        String tName = "cms_info_" + tableName;
        delete(tName, id);
    }

    ;

    @Delete("DELETE FROM ${tableName} WHERE id = #{id}")
    void delete(@Param("tableName") String tableName, @Param("id") Long id);


    default void restoreContent(Long id, String tableName, Long updater) {
        String tName = "cms_info_" + tableName;
        restore(tName, id, updater);
    }

    ;

    @Update("UPDATE ${tableName} SET deleted = 0, updater =#{updater}  WHERE id =  #{id}")
    void restore(@Param("tableName") String tableName, @Param("id") Long id, @Param("updater") Long updater);

    // 动态生成insert值部分
    default String buildInsertColumnsAndValues(CmsContentDO content) throws IllegalAccessException {
        Class<? extends CmsContentDO> contentClass = content.getClass();
        Field[] fields = contentClass.getDeclaredFields();
        StringBuilder columnsBuilder = new StringBuilder();
        StringBuilder valuesBuilder = new StringBuilder();
        for (Field field : fields) {
            // 获取字段值
            field.setAccessible(true);
            Object value = field.get(content);
            if (value == null) {
                continue;
            }
            // 获取字段名
            String fieldName = field.getName();
            // 将驼峰命名转换为下划线命名
            String columnName = CaseFormat.LOWER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, fieldName);
            columnsBuilder.append(columnName).append(", ");
            // 处理值为字符串的情况，需要加上单引号
            if (value instanceof String) {
                valuesBuilder.append("'").append(value).append("'");
            } else {
                valuesBuilder.append(value);
            }
            valuesBuilder.append(", ");
        }
        // 去除最后一个逗号和空格
        if (!columnsBuilder.isEmpty() && !valuesBuilder.isEmpty()) {
            columnsBuilder.delete(columnsBuilder.length() - 2, columnsBuilder.length());
            valuesBuilder.delete(valuesBuilder.length() - 2, valuesBuilder.length());
        }
        return "(" + columnsBuilder + ") VALUES (" + valuesBuilder + ")";
    }

    // 动态生成SET字段和值部分
    default String buildUpdateColumnsAndValues(CmsContentDO content) throws IllegalAccessException {
        Class<? extends CmsContentDO> contentClass = content.getClass();
        Field[] fields = contentClass.getDeclaredFields();
        StringBuilder columnsAndValuesBuilder = new StringBuilder();
        for (Field field : fields) {
            field.setAccessible(true);
            Object value = field.get(content);
            if (value == null) {
                continue;
            }
            // 排除主键 id
            if (!"id".equals(field.getName())) {
                // 获取字段名
                String fieldName = field.getName();
                // 将驼峰命名转换为下划线命名
                String columnName = CaseFormat.LOWER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, fieldName);
                // 处理值为字符串的情况，需要加上单引号
                if (value instanceof String) {
                    columnsAndValuesBuilder.append(columnName).append(" = '").append(value).append("', ");
                } else {
                    columnsAndValuesBuilder.append(columnName).append(" = ").append(value).append(", ");
                }
            }
        }
        // 去除最后一个逗号和空格
        if (!columnsAndValuesBuilder.isEmpty()) {
            columnsAndValuesBuilder.delete(columnsAndValuesBuilder.length() - 2, columnsAndValuesBuilder.length());
        }
        return columnsAndValuesBuilder.toString();
    }

}