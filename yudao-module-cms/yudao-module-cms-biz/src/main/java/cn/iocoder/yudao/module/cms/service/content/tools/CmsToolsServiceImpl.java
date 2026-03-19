package cn.iocoder.yudao.module.cms.service.content.tools;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.controller.app.content.vo.CmsToolsReqVO;
import cn.iocoder.yudao.module.cms.dal.dao.BCmsToolsDAO;
import cn.iocoder.yudao.module.cms.dal.dao.CmsToolsDAO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.tools.CmsToolsDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.tools.BCmsToolsMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.tools.CmsToolsMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

/**
 * 工具模型 Service 实现类
 *
 * @author Lilia
 */
@Slf4j
@Service
@Validated
@RequiredArgsConstructor
public class CmsToolsServiceImpl implements CmsToolsService {

    private final BCmsToolsDAO backupDAO;

    private final CmsToolsMapper toolsMapper;

    private final BCmsToolsMapper backupMapper;


    @Override
    public CmsToolsDAO dao() {
        return new CmsToolsDAO(toolsMapper, backupMapper, backupDAO);
    }

    @Override
    public PageResult<CmsToolsDO> getToolsPage(CmsToolsReqVO pageReqVO) {
        return toolsMapper.selectPage(pageReqVO);
    }

    @Override
    public CmsToolsDO getToolsBySeries(Long series) {
        return toolsMapper.selectFirstOne(CmsToolsDO::getSeries, series);
    }

    @Override
    public List<CmsToolsDO> getToolsSimpleList() {
        return toolsMapper.selectList(
                new LambdaQueryWrapperX<CmsToolsDO>()
                        .select(CmsToolsDO::getContentId, CmsToolsDO::getName)
        );
    }

    @Override
    public List<CmsToolsDO> getToolsByIds(List<Long> ids) {
        return toolsMapper.selectByIds(ids);
    }
}