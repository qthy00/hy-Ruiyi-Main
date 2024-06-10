package cn.iocoder.yudao.module.cms.service.content;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.web.core.util.WebFrameworkUtils;
import cn.iocoder.yudao.module.cms.controller.admin.columnManager.vo.CmsColumnInfoTagRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.columnManager.vo.CmsColumnTagSaveReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.columnManager.vo.CmsTagRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentDeleteReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentNewsSaveReqVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.CmsContentPageReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.columnManager.CmsColumnInfoTagDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.columnManager.CmsTagDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.mysql.columnManager.CmsColumnInfoTagMapper;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsContentMapper;
import cn.iocoder.yudao.module.cms.service.columnManager.CmsTagService;
import cn.iocoder.yudao.module.cms.utils.CmsCommonUtils;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.CONTENT_NOT_EXISTS;

/**
 * 软件类资讯表 - 正常信息 Service 实现类
 *
 * @author 叶福东
 */
@Service
@Validated
public class CmsContentServiceImpl implements CmsContentService {

    @Resource
    private CmsContentMapper cmsContentMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Resource
    private CmsTagService cmsTagService;

    @Resource
    private CmsColumnInfoTagMapper cmsColumnInfoTagMapper;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createContent(CmsContentNewsSaveReqVO createReqVO) throws IllegalAccessException {
        // 插入
        CmsContentDO content = BeanUtils.toBean(createReqVO, CmsContentDO.class);
        Long userId = WebFrameworkUtils.getLoginUserId();
        if (userId != null) {
            content.setCreator(userId.toString());
        }
        content.setTenantId(CmsCommonUtils.getTenantId());
        Long id = insertContent(content, createReqVO.getTableName());
        // 关联栏目和标签
        insertTag(createReqVO.getTags(), id, createReqVO.getSiteId(), createReqVO.getTableName());
        // 返回
        return id;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void  updateContent(CmsContentNewsSaveReqVO updateReqVO) throws IllegalAccessException {
        // 校验存在
        validateInfoNewsSoftPublishExists(updateReqVO.getId(), updateReqVO.getTableName());
        // 更新
        CmsContentDO updateObj = BeanUtils.toBean(updateReqVO, CmsContentDO.class);
        Long userId = WebFrameworkUtils.getLoginUserId();
        if (userId != null) {
            updateObj.setUpdater(userId.toString());
        }
        cmsContentMapper.updateContent(updateObj, updateReqVO.getTableName(), jdbcTemplate);
        //清空原有标签
        cmsColumnInfoTagMapper.deleteByInfoId(updateReqVO.getId(), updateReqVO.getSiteId(), updateReqVO.getTableName());
        //更新标签
        insertTag(updateReqVO.getTags(), updateReqVO.getId(), updateReqVO.getSiteId(), updateReqVO.getTableName());
    }

    @Override
    public void deleteContent(CmsContentDeleteReqVO deleteReqVO) {
        for (Long id : deleteReqVO.getIds()) {
            // 校验存在
            validateInfoNewsSoftPublishExists(id, deleteReqVO.getTableName());
            // 删除
            Long userId = WebFrameworkUtils.getLoginUserId();
            cmsContentMapper.deleteContent(id, deleteReqVO.getTableName(), userId);

        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRecycleContent(CmsContentDeleteReqVO deleteReqVO) {
        for (Long id : deleteReqVO.getIds()) {
            // 校验存在
            validateInfoNewsSoftPublishExists(id, deleteReqVO.getTableName());
            // 删除
            cmsContentMapper.deleteRecycleContent(id, deleteReqVO.getTableName());
            //清空相关标签
            cmsColumnInfoTagMapper.deleteByInfoId(id, deleteReqVO.getSiteId(), deleteReqVO.getTableName());
        }

    }

    private void validateInfoNewsSoftPublishExists(Long id, String tableName) {
        if (cmsContentMapper.getContentDetail(id, tableName) == null) {
            throw exception(CONTENT_NOT_EXISTS);
        }
    }

    @Override
    public CmsContentDO getContentDetail(Long id, String tableName) {
        return cmsContentMapper.getContentDetail(id, tableName);
    }

    @Override
    public PageResult<CmsContentDO> getContentPage(CmsContentPageReqVO pageReqVO) {
        String tableName = "cms_info_" + pageReqVO.getTableName();
        Integer offset = (pageReqVO.getPageNo() - 1) * pageReqVO.getPageSize();
        List<CmsContentDO> records = cmsContentMapper.selectByColumnId(pageReqVO, tableName, offset);
        long total = cmsContentMapper.selectTotalCountByColumnId(pageReqVO, tableName);
        return new PageResult<>(records, total);
        //return cmsContentMapper.selectByColumnId(pageReqVO);
    }

    @Override
    public PageResult<CmsContentDO> getNoTagsPage(CmsContentPageReqVO pageReqVO) {
        String tableName = "cms_info_" + pageReqVO.getTableName();
        Integer offset = (pageReqVO.getPageNo() - 1) * pageReqVO.getPageSize();
        List<CmsContentDO> records = cmsContentMapper.selectByColumnIdWithoutTags(pageReqVO, tableName, offset);
        long total = cmsContentMapper.selectTotalCountByColumnIdWithoutTags(pageReqVO, tableName);
        return new PageResult<>(records, total);
    }

    @Override
    public PageResult<CmsContentDO> getRecycleContent(CmsContentPageReqVO pageReqVO) {
        String tableName = "cms_info_" + pageReqVO.getTableName();
        Integer offset = (pageReqVO.getPageNo() - 1) * pageReqVO.getPageSize();
        List<CmsContentDO> records = cmsContentMapper.selectRecycleContent(pageReqVO, tableName, offset);
        long total = cmsContentMapper.selectTotalCountRecycle(pageReqVO, tableName);
        return new PageResult<>(records, total);
        //return cmsContentMapper.selectRecycleContent(pageReqVO);
    }

    @Override
    public void restoreContent(CmsContentDeleteReqVO updateReqVO) {
        for (Long id : updateReqVO.getIds()) {
            // 校验存在
            validateInfoNewsSoftPublishExists(id, updateReqVO.getTableName());
            // 还原
            Long userId = WebFrameworkUtils.getLoginUserId();
            cmsContentMapper.restoreContent(id, updateReqVO.getTableName(), userId);
        }
    }

    @Override
    public Long insertContent(CmsContentDO content, String tableName) throws IllegalAccessException {
        return cmsContentMapper.insertContent(content, tableName, jdbcTemplate);
    }

    @Override
    public List<CmsColumnInfoTagRespVO> getColumnInfoTag(Long id, String tName, Long siteId) {
        String tableName = "cms_info_" + tName;
        List<CmsColumnInfoTagRespVO> respVO = cmsContentMapper.getColumnInfoTag(id, tableName, siteId);
        for (CmsColumnInfoTagRespVO c : respVO) {
            List<CmsTagRespVO> tagList = cmsTagService.getTagsById(c.getColumnId(), siteId);
            c.setTagList(tagList);
        }
        return respVO;
    }

    @Override
    public void insertTag(List<CmsColumnTagSaveReqVO> tags, Long id, Long siteId, String tableName) {

        for (CmsColumnTagSaveReqVO tag : tags) {

            CmsColumnInfoTagDO columnInfoTagDO = new CmsColumnInfoTagDO();
            columnInfoTagDO.setTagId(tag.getTagId());
            columnInfoTagDO.setColumnId(tag.getColumnId());
            columnInfoTagDO.setTableName(tableName);
            columnInfoTagDO.setSiteId(siteId);
            columnInfoTagDO.setInfoId(id);
            cmsColumnInfoTagMapper.insert(columnInfoTagDO);

        }
    }



}