package cn.iocoder.yudao.module.statistic.dal.mysql.ad;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.statistic.dal.dataobject.ad.AdHourStatDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.statistic.controller.admin.ad.vo.*;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 广告小时点击 Mapper
 *
 * @author Lilia
 */
@Mapper
public interface AdHourStatMapper extends BaseMapperX<AdHourStatDO> {

    @Select("""
			<script>
			SELECT advertisement_id, sum(click) click, sum(view) view FROM `cms_ad_hour_stat`
			WHERE site_id = #{siteId}
			<if test='begin != null'> AND hour &gt;= #{begin} </if>
			<if test='end != null'> AND hour &lt;= #{end} </if>
			GROUP BY advertisement_id ORDER BY `click` DESC, `view` DESC
			</script>
			""")
    List<AdHourStatDO> selectGroupByAdvId(@Param("siteId") Long siteId,
                                          @Param("begin") String begin,
                                          @Param("end") String end);
}