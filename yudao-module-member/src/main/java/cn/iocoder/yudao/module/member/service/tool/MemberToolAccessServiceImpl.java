package cn.iocoder.yudao.module.member.service.tool;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.cms.api.content.CmsContentApi;
import cn.iocoder.yudao.module.cms.api.content.dto.CmsToolsDTO;
import cn.iocoder.yudao.module.member.controller.admin.tool.vo.MemberToolAccessPageReqVO;
import cn.iocoder.yudao.module.member.controller.admin.tool.vo.MemberToolAccessRespVO;
import cn.iocoder.yudao.module.member.controller.admin.tool.vo.MemberToolAccessSaveReqVO;
import cn.iocoder.yudao.module.member.dal.dataobject.tool.MemberToolAccessDO;
import cn.iocoder.yudao.module.member.dal.mysql.tool.MemberToolAccessMapper;
import cn.iocoder.yudao.module.member.dal.redis.MemberToolDAO;
import cn.iocoder.yudao.module.member.enums.tool.ToolAccessTypeEnum;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.cms.enums.ErrorCodeConstants.CONTENT_TOOL_NOT_EXISTS;
import static cn.iocoder.yudao.module.member.enums.ErrorCodeConstants.TOOL_ACCESS_NOT_EXISTS;
import static cn.iocoder.yudao.module.member.enums.tool.ToolAccessTypeEnum.LIFETIME;

/**
 * 用户工具访问记录 Service 实现类
 *
 * @author Lilia
 */
@Service
@Validated
public class MemberToolAccessServiceImpl implements MemberToolAccessService {

    @Resource
    private MemberToolAccessMapper toolAccessMapper;

    @Resource
    private CmsContentApi cmsContentApi;

    @Resource
    private MemberToolDAO memberToolDAO;

    @Override
    public Long createToolAccess(MemberToolAccessSaveReqVO createReqVO) {
        // 插入
        MemberToolAccessDO toolAccess = BeanUtils.toBean(createReqVO, MemberToolAccessDO.class);
        toolAccessMapper.insert(toolAccess);
        // 返回
        return toolAccess.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MemberToolAccessRespVO updateToolAccessDecrement(Long toolId, Long userId, Long siteId) {
        if (toolId == null || userId == null) return null;
        // 查询工具信息
        CmsToolsDTO tool = cmsContentApi.getToolsByContentId(toolId);
        if (tool == null) {
            throw exception(CONTENT_TOOL_NOT_EXISTS);
        }
        // 免费工具，直接返回访问权限
        if (!tool.getPaid()) {
            return MemberToolAccessRespVO.free();
        }
        // 查询是否已有访问权限
        MemberToolAccessDO access = memberToolDAO.get(userId, toolId, siteId);
        if(access == null){
            throw exception(TOOL_ACCESS_NOT_EXISTS);
        }

        boolean valid = switch (access.getAccessType()) {
            case "count", "trial" -> access.getRemainingUses() != null &&
                    access.getRemainingUses() > 0;
            default -> false;
        };

        if (!valid) return MemberToolAccessRespVO.from(access);

        // 仅按次/试用 扣次数
        MemberToolAccessDO update = new MemberToolAccessDO();
        if (Objects.equals(access.getAccessType(), ToolAccessTypeEnum.COUNT.getName()) ||
                Objects.equals(access.getAccessType(), ToolAccessTypeEnum.TRIAL.getName())) {
            BeanUtils.copyProperties(access, update);
            update.setRemainingUses(access.getRemainingUses() - 1);
        }

        toolAccessMapper.updateById(update);
        memberToolDAO.delete(userId, toolId);
        return MemberToolAccessRespVO.from(access);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateToolAccessByPaid(Long toolId, Long userId, Long siteId, Integer quantity) {
        if (toolId == null || userId == null) return;
        memberToolDAO.delete(userId, toolId);
        // 查询工具信息
        CmsToolsDTO tool = cmsContentApi.getToolsByContentId(toolId);
        if (tool == null) {
            throw exception(CONTENT_TOOL_NOT_EXISTS);
        }
        // 免费工具，不用处理
        if (!Boolean.TRUE.equals(tool.getPaid())) return;

        // 查询是否已有访问权限
        MemberToolAccessDO access = toolAccessMapper.selectOne(
                new LambdaQueryWrapperX<MemberToolAccessDO>()
                        .eq(MemberToolAccessDO::getToolId, toolId)
                        .eq(MemberToolAccessDO::getUserId, userId)
                        .eq(MemberToolAccessDO::getSiteId, siteId)
        );
        boolean newer = false;
        // 构建或更新权限信息
        if (access == null) {
            newer = true;
            access = new MemberToolAccessDO().setUserId(userId).setToolId(toolId).setSiteId(siteId);
        }
        applyAccessRights(access, tool, quantity);
        if(Boolean.TRUE.equals(newer)){
            toolAccessMapper.insert(access);
        }else{
            toolAccessMapper.updateById(access);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean updateToolAccessByActivation(Long toolId, Long userId, Long siteId) {
        if (toolId == null || userId == null) return false;
        memberToolDAO.delete(userId, toolId);
        // 查询工具信息
        CmsToolsDTO tool = cmsContentApi.getToolsByContentId(toolId);
        if (tool == null) {
            return false;
        }
        // 查询是否已有访问权限
        MemberToolAccessDO access = toolAccessMapper.selectOne(
                new LambdaQueryWrapperX<MemberToolAccessDO>()
                        .eq(MemberToolAccessDO::getToolId, toolId)
                        .eq(MemberToolAccessDO::getUserId, userId)
                        .eq(MemberToolAccessDO::getSiteId, siteId)
        );
        boolean newer = false;
        boolean success = true;
        // 构建或更新权限信息
        if (access == null) {
            newer = true;
            access = new MemberToolAccessDO().setUserId(userId).setToolId(toolId).setSiteId(siteId);
        }
        if(ToolAccessTypeEnum.LIFETIME.getName().equals(access.getAccessType())) {
            success = false;
        }
        access.setAccessType(ToolAccessTypeEnum.LIFETIME.getName());
        access.setExpiredAt(null);
        if(Boolean.TRUE.equals(newer)){
            toolAccessMapper.insert(access);
        }else{
            toolAccessMapper.updateById(access);
        }
        return success;
    }

    @Override
    public Boolean invalidToolAccessByActivation(Long toolId, Long userId, Long siteId) {
        if (toolId == null || userId == null) return false;
        memberToolDAO.delete(userId, toolId);
        // 查询工具信息
        CmsToolsDTO tool = cmsContentApi.getToolsByContentId(toolId);
        if (tool == null) {
            return false;
        }
        // 查询是否已有访问权限
        MemberToolAccessDO access = toolAccessMapper.selectOne(
                new LambdaQueryWrapperX<MemberToolAccessDO>()
                        .eq(MemberToolAccessDO::getToolId, toolId)
                        .eq(MemberToolAccessDO::getUserId, userId)
                        .eq(MemberToolAccessDO::getSiteId, siteId)
        );
        if (access == null) {
            return true;
        }
        access.setAccessType(ToolAccessTypeEnum.TRIAL.getName());
        access.setExpiredAt(null);
        toolAccessMapper.updateById(access);
        return true;
    }

    private void applyAccessRights(MemberToolAccessDO access, CmsToolsDTO tool, Integer quantity) {
        Integer type = tool.getPaymentType();
        if (type == null) return;

        switch (type) {
            case 1: // 永久买断
                access.setAccessType(LIFETIME.getName());
                access.setExpiredAt(null);
                break;
            case 2: // 按月订阅
                access.setAccessType(ToolAccessTypeEnum.SUBSCRIPTION.getName());
                LocalDateTime now = LocalDateTime.now();
                LocalDateTime existingExpire = access.getExpiredAt();
                if (existingExpire != null && existingExpire.isAfter(now)) {
                    access.setExpiredAt(existingExpire.plusMonths(quantity));
                } else {
                    access.setExpiredAt(now.plusMonths(quantity));
                }
                break;
            case 3: // 按次购买
                access.setAccessType(ToolAccessTypeEnum.COUNT.getName());
                int oldUses = access.getRemainingUses() == null ? 0 : access.getRemainingUses();
                access.setRemainingUses(oldUses + quantity);
                access.setExpiredAt(null);
                break;
            default: // 默认设置为试用权限（防御性处理）
                int trial = tool.getTrialNum() != null ? tool.getTrialNum() : 0;
                access.setAccessType(ToolAccessTypeEnum.TRIAL.getName());
                access.setRemainingUses(trial);
                access.setExpiredAt(null);
        }
    }

    @Override
    public void deleteToolAccess(Long id) {
        // 校验存在
        validateToolAccessExists(id);
        // 删除
        toolAccessMapper.deleteById(id);
    }

    private void validateToolAccessExists(Long id) {
        if (toolAccessMapper.selectById(id) == null) {
            throw exception(TOOL_ACCESS_NOT_EXISTS);
        }
    }

    @Override
    public MemberToolAccessDO getToolAccess(Long id) {
        return toolAccessMapper.selectById(id);
    }

    @Override
    public MemberToolAccessRespVO getToolAccess(Long toolId, Long userId, Long siteId) {
        if (toolId == null || userId == null) {
            return null;
        }
        // 查询工具信息
        CmsToolsDTO tool = cmsContentApi.getToolsByContentId(toolId);
        if (tool == null) {
            throw exception(CONTENT_TOOL_NOT_EXISTS);
        }
        // 免费工具，直接返回访问权限
        if (!tool.getPaid()) {
            return MemberToolAccessRespVO.free();
        }

        // 查询是否已有访问权限
        MemberToolAccessDO existingAccess = memberToolDAO.get(userId, toolId, siteId);
        if (existingAccess != null) {
            return MemberToolAccessRespVO.from(existingAccess);
        }

        // 发放试用权限
        int trialLimit = tool.getTrialNum() != null ? tool.getTrialNum() : 0;
        MemberToolAccessDO trialAccess = new MemberToolAccessDO()
                .setAccessType(ToolAccessTypeEnum.TRIAL.getName())
                .setUserId(userId)
                .setToolId(toolId)
                .setSiteId(siteId)
                .setRemainingUses(trialLimit);

        toolAccessMapper.insert(trialAccess);
        memberToolDAO.delete(userId, toolId);
        return MemberToolAccessRespVO.from(trialAccess);
    }

    @Override
    public PageResult<MemberToolAccessDO> getToolAccessPage(MemberToolAccessPageReqVO pageReqVO) {
        return toolAccessMapper.selectPage(pageReqVO);
    }

    @Override
    public void clearCache(Long toolId, Long userId) {
        memberToolDAO.delete(userId, toolId);
    }

    @Override
    public List<MemberToolAccessRespVO> getUserTools(Long userId, Long siteId) {
        if (userId == null || siteId == null) {
            return List.of();
        }
        // 查询用户的所有权限记录
        List<MemberToolAccessDO> accessList = toolAccessMapper.selectListByUserIdAndSiteId(userId, siteId);
        // 转换为VO列表
        return accessList.stream()
                .map(MemberToolAccessRespVO::from)
                .toList();
    }

}