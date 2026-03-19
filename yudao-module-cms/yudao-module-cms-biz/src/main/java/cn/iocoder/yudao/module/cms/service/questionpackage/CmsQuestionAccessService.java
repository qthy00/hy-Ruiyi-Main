package cn.iocoder.yudao.module.cms.service.questionpackage;

import cn.iocoder.yudao.module.member.controller.admin.tool.vo.MemberToolAccessRespVO;
import cn.iocoder.yudao.module.member.service.tool.MemberToolAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 题库权限校验Service
 */
@Service
@RequiredArgsConstructor
public class CmsQuestionAccessService {

    private final CmsQuestionPackageService questionPackageService;
    private final MemberToolAccessService memberToolAccessService;

    /**
     * 检查用户是否有栏目的题库访问权限
     *
     * @param userId   用户ID
     * @param columnId 栏目ID（证书分类）
     * @param siteId   站点ID
     * @return 权限信息，如果有权限返回权限详情，否则返回null
     */
    public MemberToolAccessRespVO checkQuestionAccess(Long userId, Long columnId, Long siteId) {
        // 1. 根据栏目ID获取题库套餐
        var packageDO = questionPackageService.getQuestionPackageByColumnId(columnId);
        if (packageDO == null) {
            // 该栏目没有题库套餐，无需校验
            return MemberToolAccessRespVO.free();
        }

        // 2. 检查用户是否有该套餐的使用权限
        MemberToolAccessRespVO access = memberToolAccessService.getToolAccess(packageDO.getId(), userId, siteId);
        if (access == null) {
            return null;
        }

        // 3. 检查是否过期
        if (access.getExpiredAt() != null && access.getExpiredAt().isBefore(LocalDateTime.now())) {
            return null;
        }

        return access;
    }

    /**
     * 检查用户是否可以查看题目答案
     *
     * @param userId   用户ID
     * @param columnId 栏目ID
     * @param siteId   站点ID
     * @return true表示可以查看答案
     */
    public boolean canViewAnswer(Long userId, Long columnId, Long siteId) {
        MemberToolAccessRespVO access = checkQuestionAccess(userId, columnId, siteId);
        if (access == null) {
            return false;
        }

        // 如果是免费套餐或永久有效，都可以查看答案
        if (access.getType() == null || "lifetime".equals(access.getType())) {
            return true;
        }

        // 如果有剩余次数，也可以查看
        return access.getRemainingUses() != null && access.getRemainingUses() > 0;
    }

}