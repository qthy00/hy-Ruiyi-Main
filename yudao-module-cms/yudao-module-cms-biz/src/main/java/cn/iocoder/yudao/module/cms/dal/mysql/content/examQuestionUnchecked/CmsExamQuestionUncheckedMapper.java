package cn.iocoder.yudao.module.cms.dal.mysql.content.examQuestionUnchecked;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.cms.controller.admin.content.examQuestionUnchecked.vo.CmsExamQuestionUncheckedPageReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.examQuestionUnchecked.CmsExamQuestionUncheckedDO;
import com.google.common.base.CaseFormat;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.lang.reflect.Field;
import java.util.List;

/**
 * 试题-待确认答案表（采集数据） Mapper
 *
 * @author Lilia
 */
@Mapper
public interface CmsExamQuestionUncheckedMapper extends BaseMapperX<CmsExamQuestionUncheckedDO> {

    default PageResult<CmsExamQuestionUncheckedDO> selectPage(CmsExamQuestionUncheckedPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CmsExamQuestionUncheckedDO>()
                .likeIfPresent(CmsExamQuestionUncheckedDO::getCatalog, reqVO.getCatalog())
                .likeIfPresent(CmsExamQuestionUncheckedDO::getCategory, reqVO.getCategory())
                .likeIfPresent(CmsExamQuestionUncheckedDO::getOrigin, reqVO.getOrigin())
                .eqIfPresent(CmsExamQuestionUncheckedDO::getType, reqVO.getType())
                .eqIfPresent(CmsExamQuestionUncheckedDO::getSource, reqVO.getSource())
                .eqIfPresent(CmsExamQuestionUncheckedDO::getContent, reqVO.getContent())
                .eqIfPresent(CmsExamQuestionUncheckedDO::getOptionBox, reqVO.getOptionBox())
                .eqIfPresent(CmsExamQuestionUncheckedDO::getAnswerAcq, reqVO.getAnswerAcq())
                .eqIfPresent(CmsExamQuestionUncheckedDO::getAnswerAnaly, reqVO.getAnswerAnaly())
                .eqIfPresent(CmsExamQuestionUncheckedDO::getAnswerPoint, reqVO.getAnswerPoint())
                .eqIfPresent(CmsExamQuestionUncheckedDO::getAnswerPic, reqVO.getAnswerPic())
                .eqIfPresent(CmsExamQuestionUncheckedDO::getKeyword, reqVO.getKeyword())
                .eqIfPresent(CmsExamQuestionUncheckedDO::getAcqAddress, reqVO.getAcqAddress())
                .eqIfPresent(CmsExamQuestionUncheckedDO::getIsChecked, reqVO.getIsChecked())
                .eqIfPresent(CmsExamQuestionUncheckedDO::getAnswer, reqVO.getAnswer())
                .eqIfPresent(CmsExamQuestionUncheckedDO::getParentId, reqVO.getParentId())
                .orderByDesc(CmsExamQuestionUncheckedDO::getId));
    }

    default void archive(Long id, String tableName) {
        String target = "cms_info_" + tableName + "_archive";
        String source = "cms_info_" + tableName + "_uncertain";
        String insertColumns = buildInsertColumns();
        String insertSql = "INSERT INTO " + target +
                "( " + insertColumns + " )" +
                " SELECT " + insertColumns +
                " FROM " + source +
                " WHERE id = #{id} ";
        archive(insertSql, id);
    }

    ;

    @Insert("${insertSql}")
    void archive(@Param("insertSql") String insertSql, @Param("id") Long id);

    default String buildInsertColumns() {
        Class<? extends CmsExamQuestionUncheckedDO> contentClass = CmsExamQuestionUncheckedDO.class;
        Field[] fields = contentClass.getDeclaredFields();
        StringBuilder columnsBuilder = new StringBuilder();
        for (Field field : fields) {
            // 获取字段名
            String fieldName = field.getName();
            // 将驼峰命名转换为下划线命名
            String columnName = CaseFormat.LOWER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, fieldName);
            // 过滤掉 id 列
            if (!"id".equals(columnName)) {
                columnsBuilder.append(columnName).append(", ");
            }
        }
        // 去除最后一个逗号和空格
        if (!columnsBuilder.isEmpty()) {
            columnsBuilder.delete(columnsBuilder.length() - 2, columnsBuilder.length());
        }
        return "" + columnsBuilder;
    }

    default void deleteCompletelyById(Long id) {
        deleteCompletely(id);
    }

    ;

    @Delete("DELETE FROM cms_info_exam_uncertain WHERE id = #{id}")
    void deleteCompletely(@Param("id") Long id);

    default List<CmsExamQuestionUncheckedDO> selectListByParentId(Long parentId) {
        if (parentId != null && parentId > 0) {
            return selectList(new LambdaQueryWrapperX<CmsExamQuestionUncheckedDO>()
                    .eqIfPresent(CmsExamQuestionUncheckedDO::getParentId, parentId)
                    .orderByAsc(CmsExamQuestionUncheckedDO::getParentSonOrder));
        }
        return null;
    }

    default List<CmsExamQuestionUncheckedDO> selectListWithParentId() {
        return selectList(new LambdaQueryWrapperX<CmsExamQuestionUncheckedDO>()
                .gt(CmsExamQuestionUncheckedDO::getParentId, 0)
                .orderByAsc(CmsExamQuestionUncheckedDO::getParentSonOrder));
    }

    default List<CmsExamQuestionUncheckedDO> selectListAfterId(Long lastId, Integer size, Long parentId){
        return selectList(new LambdaQueryWrapperX<CmsExamQuestionUncheckedDO>()
                .eq(CmsExamQuestionUncheckedDO::getParentId, parentId)
                .gt(CmsExamQuestionUncheckedDO::getId, lastId)
                .orderByAsc(CmsExamQuestionUncheckedDO::getId)
                .last("LIMIT " + size));
    }
}