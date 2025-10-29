package cn.iocoder.yudao.module.cms.dal.mysql.content;

import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsClassificationsReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsExamPageReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsExamContentRespVO;
import cn.iocoder.yudao.module.cms.controller.app.content.qBank.vo.AppCmsQuestionReqVO;
import cn.iocoder.yudao.module.cms.controller.app.content.qBank.vo.AppCmsQuestionRespVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsExamDO;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.google.common.base.CaseFormat;
import org.apache.ibatis.annotations.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import java.lang.reflect.Field;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;


/**
 * 软件类资讯表 - 正常信息 Mapper
 *
 * @author 叶福东
 */
@Mapper
public interface CmsExamMapper extends BaseMapperX<CmsExamDO> {

    List<CmsExamDO> selectByCateId(@Param("reqVO") CmsExamPageReqVO reqVO, @Param("tableName") String tableName, @Param("offset") Integer offset);

    long selectTotalCountByCateId(@Param("reqVO") CmsExamPageReqVO reqVO, @Param("tableName") String tableName);

    List<CmsExamDO> selectRecycleContent(@Param("reqVO") CmsExamPageReqVO reqVO, @Param("tableName") String tableName, @Param("offset") Integer offset);

    long selectTotalCountRecycle(@Param("reqVO") CmsExamPageReqVO reqVO, @Param("tableName") String tableName);

    List<CmsClassificationsReqVO> getClassifications(@Param("id") Long id, @Param("tableName") String tableName);

    int selectTotalCountByChapterId(@Param("chapterId") Long chapterId);

    @MapKey("chapterId")
    Map<Long, Object> selectTotalCountByChapterIds(@Param("chapterIds") List<Long> chapterIds);

    @MapKey("sectionId")
    Map<Long, Object> selectTotalCountBySectionIds(@Param("sectionIds") List<Long> sectionIds);

    List<AppCmsQuestionRespVO> selectQuestions(@Param("reqVO") AppCmsQuestionReqVO reqVO);
    List<AppCmsQuestionRespVO> selectAnsweredQuestions(@Param("reqVO") AppCmsQuestionReqVO reqVO);
    List<AppCmsQuestionRespVO> selectUnansweredQuestions(@Param("reqVO") AppCmsQuestionReqVO reqVO);
    List<AppCmsQuestionRespVO> selectWrongAnsweredQuestions(@Param("reqVO") AppCmsQuestionReqVO reqVO);

    List<AppCmsQuestionRespVO> getDayQuestionList(@Param("reqVO") AppCmsQuestionReqVO reqVO);



    default CmsExamDO getContentDetail(Long id, String tableName) {
        String tName = "cms_info_" + tableName;
        LambdaQueryWrapperX<CmsExamDO> queryWrapper = new LambdaQueryWrapperX<>();
        queryWrapper.eq(CmsExamDO::getId, id);
        return selectById(tName, queryWrapper);
    }


    default List<CmsExamDO> getContentDetailByIds(List<Long> ids, String tableName) {
        String tName = "cms_info_" + tableName;
        LambdaQueryWrapperX<CmsExamDO> queryWrapper = new LambdaQueryWrapperX<>();
        queryWrapper.in(CmsExamDO::getId, ids).eq(CmsExamDO::getDeleted, 0);
        return selectByIds(tName, queryWrapper);
    }

    @Select("SELECT * FROM ${tableName} ${ew.customSqlSegment}")
    CmsExamDO selectById(@Param("tableName") String tableName, @Param(Constants.WRAPPER) LambdaQueryWrapperX<CmsExamDO> queryWrapper);

    @Select("SELECT * FROM ${tableName} ${ew.customSqlSegment}")
    List<CmsExamDO> selectByIds(@Param("tableName") String tableName, @Param(Constants.WRAPPER) LambdaQueryWrapperX<CmsExamDO> queryWrapper);


    @Select("SELECT * FROM ${tableName} ORDER BY id ASC LIMIT 1;")
    CmsExamDO selectLastOneContent(@Param("tableName") String tableName);

    @Select("SELECT * FROM ${tableName}")
    List<CmsExamDO> selectAll(@Param("tableName") String tableName);





    default Long insertContent(CmsExamDO content, String tableName, JdbcTemplate jdbcTemplate) throws IllegalAccessException {
        String tName = "cms_info_" + tableName;
        String[] insertColumnsAndValues = buildInsertColumnsAndValues(content);
        //String insertSql = "INSERT INTO " + tName + insertColumnsAndValues;
        String insertSql = "INSERT INTO " + tName + insertColumnsAndValues[0] + " VALUES " + insertColumnsAndValues[1];
        KeyHolder keyHolder = new GeneratedKeyHolder();
        //jdbcTemplate.update(connection -> connection.prepareStatement(insertSql, new String[]{"id"}), keyHolder);
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(insertSql, new String[]{"id"});
            try {
                setPreparedStatementParameters(ps, content, true);
            } catch (IllegalAccessException | NoSuchFieldException e) {
                throw new RuntimeException(e);
            }
            return ps;
        }, keyHolder);
        return Objects.requireNonNull(keyHolder.getKey()).longValue();
    }

    @Insert("${insertSql}")
    void insert(@Param("insertSql") String insertSql);

    default void updateContent(CmsExamDO content, String tableName, JdbcTemplate jdbcTemplate) throws IllegalAccessException {
        String tName = "cms_info_" + tableName;
        String updateColumnsAndValues = buildUpdateColumnsAndValues(content);
        //String updateSql = "UPDATE " + tName + " SET " + updateColumnsAndValues + " WHERE id = " + content.getId();
        String updateSql = "UPDATE " + tName + " SET " + updateColumnsAndValues + " WHERE id = ?";
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(updateSql);
            try {
                setPreparedStatementParameters(ps, content,false);
                ps.setObject(ps.getParameterMetaData().getParameterCount(), content.getId());
            } catch (IllegalAccessException  | NoSuchFieldException e) {
                throw new RuntimeException(e);
            }
            return ps;
        });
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

    @Delete("DELETE FROM ${tableName} WHERE id = #{id}")
    void delete(@Param("tableName") String tableName, @Param("id") Long id);


    default void restoreContent(Long id, String tableName, Long updater) {
        String tName = "cms_info_" + tableName;
        restore(tName, id, updater);
    }

    @Update("UPDATE ${tableName} SET deleted = 0, updater =#{updater}  WHERE id =  #{id}")
    void restore(@Param("tableName") String tableName, @Param("id") Long id, @Param("updater") Long updater);

    // 动态生成insert值部分
    default String[] buildInsertColumnsAndValues(CmsExamDO content) throws IllegalAccessException {
        Field[] fields = content.getClass().getDeclaredFields();
        StringBuilder columnsBuilder = new StringBuilder();
        StringBuilder placeholdersBuilder = new StringBuilder();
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
            placeholdersBuilder.append("?, ");
        }
        // 去除最后一个逗号和空格
        if (!columnsBuilder.isEmpty() && !placeholdersBuilder.isEmpty()) {
            columnsBuilder.setLength(columnsBuilder.length() - 2);
            placeholdersBuilder.setLength(placeholdersBuilder.length() - 2);
        }
        return new String[]{"(" + columnsBuilder + ")", "(" + placeholdersBuilder + ")"};
    }

    // 动态生成SET字段和值部分
    default String buildUpdateColumnsAndValues(CmsExamDO content) throws IllegalAccessException {
        Field[] fields = content.getClass().getDeclaredFields();
        StringBuilder columnsAndValuesBuilder = new StringBuilder();
        for (Field field : fields) {
            field.setAccessible(true);
            Object value = field.get(content);
            if (value == null || "id".equals(field.getName())) {
                continue;
            }

            // 获取字段名
            String fieldName = field.getName();
            // 将驼峰命名转换为下划线命名
            String columnName = CaseFormat.LOWER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, fieldName);
            // 处理值为字符串的情况，需要加上单引号
            //if (value instanceof String) {
            //    columnsAndValuesBuilder.append(columnName).append(" = '").append(value).append("', ");
            //} else {
            //    columnsAndValuesBuilder.append(columnName).append(" = ").append(value).append(", ");
            //}
            columnsAndValuesBuilder.append(columnName).append(" = ?, ");
        }
        // 去除最后一个逗号和空格
        if (!columnsAndValuesBuilder.isEmpty()) {
            columnsAndValuesBuilder.setLength(columnsAndValuesBuilder.length() - 2);
        }
        return columnsAndValuesBuilder.toString();
    }

    default void setPreparedStatementParameters(PreparedStatement ps, CmsExamDO content, boolean isInsert) throws IllegalAccessException, SQLException, NoSuchFieldException {
        Field[] fields = content.getClass().getDeclaredFields();
        int parameterIndex = 1;
        for (Field field : fields) {
            field.setAccessible(true);
            Object value = field.get(content);
            if (value == null || (!isInsert && "id".equals(field.getName()))) {
                continue;
            }

            setPreparedStatementValue(ps, parameterIndex, value);
            parameterIndex++;
        }
        if (!isInsert) {
            Field idField = content.getClass().getDeclaredField("id");
            idField.setAccessible(true);
            setPreparedStatementValue(ps, parameterIndex, idField.get(content));
        }

    }

    default void setPreparedStatementValue(PreparedStatement ps, int parameterIndex, Object value) throws SQLException {
        if (value instanceof String) {
            ps.setString(parameterIndex, (String) value);
        } else if (value instanceof Integer) {
            ps.setInt(parameterIndex, (Integer) value);
        } else if (value instanceof Long) {
            ps.setLong(parameterIndex, (Long) value);
        } else if (value instanceof Boolean) {
            ps.setBoolean(parameterIndex, (Boolean) value);
        } else if (value instanceof Double) {
            ps.setDouble(parameterIndex, (Double) value);
        } else if (value instanceof Float) {
            ps.setFloat(parameterIndex, (Float) value);
        } else if (value instanceof Date) {
            ps.setDate(parameterIndex, new java.sql.Date(((Date) value).getTime()));
        } else {
            ps.setObject(parameterIndex, value);
        }
    }

    @Update("UPDATE cms_info_exam_assign SET section_name = #{name} WHERE cms_info_exam_assign.section_id = #{id}")
    void updateSectionName(@Param("id") Long id, @Param("name") String name);

    @Update("UPDATE cms_info_exam_assign SET chapter_name = #{name} WHERE cms_info_exam_assign.chapter_id = #{id}")
    void updateChapterName(@Param("id") Long id, @Param("name") String name);

    void updateSubjectedStatus(@Param("ids") List<Long> ids, @Param("subjected") int subjected);

    void updateDuplicationStatus(@Param("ids") List<Long> ids, @Param("duplicated") int duplicated);

    List<Integer> selectListForType(@Param("reqVO") AppCmsQuestionReqVO reqVO);

    List<CmsExamContentRespVO> selectListByParentId(@Param("parentId") Long parentId);

    List<CmsExamDO> selectQuestionsByPage(@Param("offset") int offset, @Param("limit") int limit);

    /**
     * 更新文档的 fingerprint 字段
     *
     * @param documents          文档列表
     */
    void updateFingerprints(@Param("documents") List<CmsExamDO> documents);

    void updateFingerprint(@Param("id") long id, @Param("fingerprint") long fingerprint);

    Set<Long> getChapterIds();

    Set<Long> getSectionIds();

    Set<Long> getSubjectIds();

    Set<Long> getInfoIds();


    List<CmsExamDO> selectListWithParentId();

    void updateParentId(@Param("id")Long id, @Param("parentId")Long parentId);

    CmsExamDO queryContentById();

    @Select("SELECT * FROM cms_info_exam c LEFT JOIN cms_info_exam_assign_copy1 j ON c.id = j.info_id WHERE c.content LIKE '%${content}%' AND c.pattern = #{type}")
    List<CmsExamDO> selectCustom(@Param("content") String content, @Param("type") int type);
}