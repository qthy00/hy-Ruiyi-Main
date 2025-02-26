package cn.iocoder.yudao.framework.datapermission.core.rule.cms;

import cn.iocoder.yudao.framework.common.util.collection.CollectionUtils;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.datapermission.core.rule.DataPermissionRule;
import cn.iocoder.yudao.framework.datapermission.core.rule.dept.DeptDataPermissionRule;
import cn.iocoder.yudao.framework.mybatis.core.util.MyBatisUtils;
import cn.iocoder.yudao.framework.security.core.LoginUser;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.system.api.permission.PermissionApi;
import cn.iocoder.yudao.module.system.api.permission.dto.DeptDataPermissionRespDTO;
import com.google.common.collect.Sets;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.expression.Alias;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import net.sf.jsqlparser.expression.operators.relational.EqualsTo;
import net.sf.jsqlparser.expression.operators.relational.ExpressionList;
import net.sf.jsqlparser.expression.operators.relational.InExpression;
import net.sf.jsqlparser.expression.operators.relational.ParenthesedExpressionList;
import org.springframework.stereotype.Component;


import java.util.Set;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/24 21:21
 **/
@Component
@Slf4j
public class SiteDataPermissionRule implements DataPermissionRule {

    @Resource
    private PermissionApi permissionApi;

    protected static final String CONTEXT_KEY = DeptDataPermissionRule.class.getSimpleName();

    private static final String DEPT_COLUMN_NAME = "dept_id";

    @Override
    public Set<String> getTableNames() {
        return Sets.newHashSet("cms_website");
    }

    @Override
    public Expression getExpression(String tableName, Alias tableAlias) {
        return switch (tableName) {
            case "cms_website" ->
                    new EqualsTo(MyBatisUtils.buildColumn(tableName, tableAlias, DEPT_COLUMN_NAME), new LongValue(100L));
            default -> null;
        };


        // 只有有登陆用户的情况下，才进行数据权限的处理
        //LoginUser loginUser = SecurityFrameworkUtils.getLoginUser();
        //if (loginUser == null) {
        //    return null;
        //}
        //
        //// 获得数据权限
        //DeptDataPermissionRespDTO deptDataPermission = loginUser.getContext(CONTEXT_KEY, DeptDataPermissionRespDTO.class);
        //// 从上下文中拿不到，则调用逻辑进行获取
        //if (deptDataPermission == null) {
        //    deptDataPermission = permissionApi.getDeptDataPermission(loginUser.getId());
        //    if (deptDataPermission == null) {
        //        log.error("[getExpression][LoginUser({}) 获取数据权限为 null]", JsonUtils.toJsonString(loginUser));
        //        throw new NullPointerException(String.format("LoginUser(%d) Table(%s/%s) 未返回数据权限",
        //                loginUser.getId(), tableName, tableAlias.getName()));
        //    }
        //    // 添加到上下文中，避免重复计算
        //    loginUser.setContext(CONTEXT_KEY, deptDataPermission);
        //}
        //
        //Set<Long> deptIds = deptDataPermission.getDeptIds();
        //if(deptIds.isEmpty()){
        //    return null;
        //}
        //
        //return new InExpression(MyBatisUtils.buildColumn(tableName, tableAlias, DEPT_COLUMN_NAME),
        //        // Parenthesis 的目的，是提供 (1,2,3) 的 () 左右括号
        //        new ParenthesedExpressionList(new ExpressionList<LongValue>(CollectionUtils.convertList(deptIds, LongValue::new))));
    }
}
