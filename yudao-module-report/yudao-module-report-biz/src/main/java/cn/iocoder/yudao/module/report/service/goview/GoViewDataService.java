package cn.iocoder.yudao.module.report.service.goview;

import cn.iocoder.yudao.module.report.controller.admin.goview.vo.data.GoViewDataRespVO;

/**
 * @author 好游-叶福东
 * @date 2024年04月12日 13:51
 *
 *  代码说明：
 *      1.GoView 数据 Service 接口
 *      2.
 */

public interface GoViewDataService {

    /**
     * 使用 SQL 查询数据
     *
     * @param sql SQL 语句
     * @return 数据
     */
    GoViewDataRespVO getDataBySQL(String sql);

}
