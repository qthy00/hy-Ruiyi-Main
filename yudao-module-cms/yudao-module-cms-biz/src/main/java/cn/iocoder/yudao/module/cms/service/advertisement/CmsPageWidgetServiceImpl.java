package cn.iocoder.yudao.module.cms.service.advertisement;

import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.dal.redis.PageWidgetMonitoredDAO;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import cn.iocoder.yudao.module.cms.service.pageWidget.IPageWidget;
import cn.iocoder.yudao.module.cms.service.pageWidget.IPageWidgetType;
import cn.iocoder.yudao.module.cms.service.pageWidget.impl.AdSpacePageWidgetType;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo.*;
import cn.iocoder.yudao.module.cms.dal.dataobject.advertisement.CmsPageWidgetDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.cms.dal.mysql.advertisement.CmsPageWidgetMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.*;

/**
 * 页面部件 Service 实现类
 *
 * @author Lilia
 */
@Service
@RequiredArgsConstructor
public class CmsPageWidgetServiceImpl implements CmsPageWidgetService {

    private final CmsPageWidgetMapper pageWidgetMapper;

    private final Map<String, IPageWidgetType> pageWidgetTypes;

    private final PageWidgetMonitoredDAO pageWidgetCache;



    @Override
    public List<IPageWidgetType> getPageWidgetTypes() {
        return new ArrayList<>(this.pageWidgetTypes.values());
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createPageWidget(IPageWidget pw) {
        // 校验编码是否唯一
        checkCodeUnique(pw.getPageWidgetEntity().getSiteId(), pw.getPageWidgetEntity().getCode(), null);
        pw.add();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePageWidget(IPageWidget pw) {
        Long id = pw.getPageWidgetEntity().getId();
        CmsPageWidgetDO pageWidget = this.getPageWidget(id);
        checkCodeUnique(pw.getPageWidgetEntity().getSiteId(), pw.getPageWidgetEntity().getCode(), id);
        pw.save();
        pageWidgetCache.delete(pageWidget.getSiteId(), pageWidget.getCode());
    }


    @Override
    public void savePageWidget(CmsPageWidgetDO pageWidgetEntity) {
        pageWidgetMapper.insert(pageWidgetEntity);
    }


    @Override
    public void editPageWidget(CmsPageWidgetDO pageWidgetEntity) {
        pageWidgetMapper.updateById(pageWidgetEntity);
    }

    @Override
    public void updatePageWidgetBatch(List<CmsPageWidgetDO> pageWidgets) {
        pageWidgetMapper.updateBatch(pageWidgets);
    }


    @Override
    public void deletePageWidget(Long id) {
        pageWidgetMapper.deleteById(id);
    }

    @Override
    public void deletePageWidget(List<Long> pageWidgetIds, String operator) {
        List<CmsPageWidgetDO> pageWidgets = pageWidgetMapper.selectList(CmsPageWidgetDO::getId, pageWidgetIds);
        for (CmsPageWidgetDO pageWidget : pageWidgets) {
            IPageWidgetType pwt = this.getPageWidgetType(pageWidget.getType());
            IPageWidget pw = pwt.loadPageWidget(pageWidget);
            pw.delete();
            pageWidgetCache.delete(pageWidget.getSiteId(), pageWidget.getCode());
        }
    }

    private void validatePageWidgetExists(Long id) {
        if (pageWidgetMapper.selectById(id) == null) {
            throw exception(PAGE_WIDGET_NOT_EXISTS);
        }
    }


    public void checkCodeUnique(Long siteId, String code, Long pageWidgetId) {
        Long count = pageWidgetMapper.selectCount(new LambdaQueryWrapper<CmsPageWidgetDO>()
                .eq(CmsPageWidgetDO::getSiteId, siteId)
                .eq(CmsPageWidgetDO::getCode, code)
                .ne(pageWidgetId != null && pageWidgetId > 0, CmsPageWidgetDO::getId, pageWidgetId));

        if (count > 0) {
            throw exception(PAGE_WIDGET_DATA_CONFLICT, "code: " + code);
        }
    }

    @Override
    public CmsPageWidgetDO getPageWidget(Long id) {
        CmsPageWidgetDO widgetDO = pageWidgetMapper.selectById(id);
        if(widgetDO == null){
            throw exception(PAGE_WIDGET_NOT_EXISTS);
        }
        return widgetDO;
    }

    @Override
    public CmsPageWidgetDO getPageWidget(Long siteId, String code) {
        return pageWidgetCache.get(siteId, code);
    }

    @Override
    public PageResult<CmsPageWidgetDO> getPageWidgetPage(CmsPageWidgetPageReqVO pageReqVO) {
        return pageWidgetMapper.selectPage(pageReqVO);
    }

    @Override
    public IPageWidgetType getPageWidgetType(String type) {
        IPageWidgetType pwt = pageWidgetTypes.get(IPageWidgetType.BEAN_NAME_PREFIX + type);
        if(pwt == null){
            throw exception(UNSUPPORTED_PAGE_WIDGET_TYPE, type);
        }
        return pwt;
    }

    @Override
    public CmsPageWidgetDO getOne(CmsPageWidgetPageReqVO cmsPageWidgetPageReqVO) {
        return pageWidgetMapper.selectOne(new LambdaQueryWrapperX<CmsPageWidgetDO>()
                .eqIfPresent(CmsPageWidgetDO::getSiteId, cmsPageWidgetPageReqVO.getSiteId())
                .eqIfPresent(CmsPageWidgetDO::getCode, cmsPageWidgetPageReqVO.getCode()));
    }

    @Override
    public void deletePageWidgetsByCatalog(String ancestors) {
        List<CmsPageWidgetDO> list = pageWidgetMapper.selectList(new LambdaQueryWrapperX<CmsPageWidgetDO>()
                .likeRight(CmsPageWidgetDO::getCatalogAncestors, ancestors));
        for (int i = 0; i < list.size(); i++) {
            CmsPageWidgetDO pageWidget = list.get(i);
            AsyncTaskManager.setTaskProgressInfo((i * 100) / list.size(), "正在删除页面部件：" + i + " / " + list.size());
            IPageWidgetType pwt = this.getPageWidgetType(pageWidget.getType());
            IPageWidget pw = pwt.loadPageWidget(pageWidget);
            pw.delete();
            this.pageWidgetCache.delete(pageWidget.getSiteId(), pageWidget.getCode());
        }
    }

    @Override
    public void deletePageWidgetBySiteId(Long siteId) {
        pageWidgetMapper.delete(CmsPageWidgetDO::getSiteId, siteId);
    }

    @Override
    public List<CmsPageWidgetDO> selectListByQuery(LambdaQueryWrapperX<CmsPageWidgetDO> query) {
        return pageWidgetMapper.selectList(query);
    }

    @Override
    public void publishPageWidgets(List<Long> pageWidgetId, String operator) {
        List<CmsPageWidgetDO> pageWidgets = pageWidgetMapper.selectList(CmsPageWidgetDO::getId, pageWidgetId);
        for (CmsPageWidgetDO pageWidget : pageWidgets) {
            IPageWidgetType pwt = this.getPageWidgetType(pageWidget.getType());
            IPageWidget pw = pwt.loadPageWidget(pageWidget);
            pw.setOperator(operator);
            pw.publish();
        }
    }


}