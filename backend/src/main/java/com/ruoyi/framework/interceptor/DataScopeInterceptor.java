package com.ruoyi.framework.interceptor;

import com.ruoyi.common.annotation.DataScope;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.SecurityUtils;
import tech.smartboot.feat.cloud.annotation.interceptor.AroundInvoke;
import tech.smartboot.feat.cloud.annotation.interceptor.Interceptor;
import tech.smartboot.feat.cloud.interceptor.InvocationContext;

import java.util.ArrayList;
import java.util.List;

/**
 * 将 {@link DataScope} 转换为 MyBatis 查询参数中的受控 SQL 片段。
 */
@Interceptor
public class DataScopeInterceptor {

    @AroundInvoke
    public Object apply(InvocationContext context) throws Exception {
        DataScope annotation = context.getMethod().getAnnotation(DataScope.class);
        if (annotation != null) {
            BaseEntity entity = findEntity(context.getParameters());
            if (entity != null) {
                entity.getParams().put("dataScope", buildScope(annotation));
            }
        }
        return context.proceed();
    }

    private BaseEntity findEntity(Object[] parameters) {
        for (Object parameter : parameters) {
            if (parameter instanceof BaseEntity) {
                return (BaseEntity) parameter;
            }
        }
        return null;
    }

    private String buildScope(DataScope annotation) {
        LoginUser loginUser;
        try {
            loginUser = SecurityUtils.getLoginUser();
        } catch (RuntimeException ex) {
            return " AND 1 = 0 ";
        }
        if (loginUser == null || loginUser.getUserId() == null) {
            return " AND 1 = 0 ";
        }
        if (SecurityUtils.isAdmin(loginUser.getUserId())) {
            return "";
        }

        List<SysRole> roles = loginUser.getUser() == null ? null : loginUser.getUser().getRoles();
        if (roles == null || roles.isEmpty()) {
            return " AND 1 = 0 ";
        }

        List<String> clauses = new ArrayList<>();
        for (SysRole role : roles) {
            String clause = roleClause(role, annotation, loginUser);
            if (clause == null) {
                return "";
            }
            if (!clause.isEmpty()) {
                clauses.add(clause);
            }
        }
        return clauses.isEmpty() ? " AND 1 = 0 " : " AND (" + String.join(" OR ", clauses) + ") ";
    }

    private String roleClause(SysRole role, DataScope annotation, LoginUser loginUser) {
        String scope = role.getDataScope();
        if (Constants.Dept.DATA_SCOPE_ALL.equals(scope)) {
            return null;
        }
        if (Constants.Dept.DATA_SCOPE_CUSTOM.equals(scope)) {
            if (role.getRoleId() == null || annotation.deptAlias().isEmpty()) {
                return "";
            }
            return annotation.deptAlias() + "." + annotation.deptField()
                    + " IN (SELECT dept_id FROM sys_role_dept WHERE role_id = " + role.getRoleId() + ")";
        }
        if (Constants.Dept.DATA_SCOPE_DEPT.equals(scope)) {
            return deptCondition(annotation, " = " + loginUser.getDeptId());
        }
        if (Constants.Dept.DATA_SCOPE_DEPT_AND_CHILD.equals(scope)) {
            return deptCondition(annotation, " IN (SELECT dept_id FROM sys_dept WHERE dept_id = "
                    + loginUser.getDeptId() + " OR find_in_set(" + loginUser.getDeptId() + ", ancestors))");
        }
        if (Constants.Dept.DATA_SCOPE_SELF.equals(scope)) {
            return annotation.userAlias().isEmpty() ? "" : annotation.userAlias() + "." + annotation.userField()
                    + " = " + loginUser.getUserId();
        }
        return "";
    }

    private String deptCondition(DataScope annotation, String condition) {
        return annotation.deptAlias().isEmpty() ? "" : annotation.deptAlias() + "." + annotation.deptField() + condition;
    }
}
