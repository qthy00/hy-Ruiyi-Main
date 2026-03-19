package cn.iocoder.yudao.module.cms.service.content.tools;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.service.HasDAO;
import cn.iocoder.yudao.module.cms.controller.app.content.vo.CmsToolsReqVO;
import cn.iocoder.yudao.module.cms.dal.dao.CmsToolsDAO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.tools.CmsToolsDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 工具模型 Service 接口
 *
 * @author Lilia
 */
public interface CmsToolsService extends HasDAO<CmsToolsDAO> {

    CmsToolsDAO dao();

    PageResult<CmsToolsDO> getToolsPage(@Valid CmsToolsReqVO pageReqVO);

    CmsToolsDO getToolsBySeries(Long series);

    List<CmsToolsDO> getToolsSimpleList();

    List<CmsToolsDO> getToolsByIds(List<Long> ids);

}