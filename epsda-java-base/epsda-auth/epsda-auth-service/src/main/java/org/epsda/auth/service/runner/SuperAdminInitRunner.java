package org.epsda.auth.service.runner;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.epsda.auth.api.constants.AuthConstants;
import org.epsda.auth.api.enums.AccountType;
import org.epsda.auth.api.enums.EnableStatus;
import org.epsda.auth.service.config.AuthServiceProperties;
import org.epsda.auth.service.entity.AuthAccountRole;
import org.epsda.auth.service.entity.AuthAdmin;
import org.epsda.auth.service.entity.AuthRole;
import org.epsda.auth.service.mapper.AuthAccountRoleMapper;
import org.epsda.auth.service.mapper.AuthAdminMapper;
import org.epsda.auth.service.mapper.AuthRoleMapper;
import org.epsda.auth.service.service.SystemParamService;
import org.epsda.auth.service.service.VerifyCodeService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 服务启动时自动检测是否存在超级管理员，仅在缺失时通过环境变量幂等初始化
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:08
 * Package Name: org.epsda.auth.service.runner
 * Project Name: epsda-java-base
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SuperAdminInitRunner implements ApplicationRunner {

    private final AuthServiceProperties properties;
    private final AuthAdminMapper authAdminMapper;
    private final AuthRoleMapper authRoleMapper;
    private final AuthAccountRoleMapper authAccountRoleMapper;
    private final VerifyCodeService verifyCodeService;
    private final PasswordEncoder passwordEncoder;
    private final SystemParamService systemParamService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(ApplicationArguments args) {
        AuthRole superAdminRole = authRoleMapper.selectOne(
                new LambdaQueryWrapper<AuthRole>()
                        .eq(AuthRole::getAccountType, AccountType.ADMIN.getCode())
                        .eq(AuthRole::getRoleCode, AuthConstants.SUPER_ADMIN_ROLE_CODE)
        );
        if (superAdminRole == null) {
            log.warn("未找到内置角色 {}，跳过超级管理员自动初始化", AuthConstants.SUPER_ADMIN_ROLE_CODE);
            return;
        }

        if (hasExistingSuperAdmin(superAdminRole.getId())) {
            return;
        }

        AuthServiceProperties.InitAdminProperties initConfig = properties.getInitAdmin();
        if (!StringUtils.hasText(initConfig.getEmail())
                || !StringUtils.hasText(initConfig.getUsername())
                || !StringUtils.hasText(initConfig.getPassword())) {
            log.info("当前数据库尚无超级管理员，且未配置完整的初始超管环境变量（INIT_ADMIN_EMAIL / INIT_ADMIN_USERNAME / INIT_ADMIN_PASSWORD），跳过自动初始化");
            return;
        }

        String email = verifyCodeService.normalizeEmail(initConfig.getEmail());
        AuthAdmin existingAdmin = authAdminMapper.selectOne(
                new LambdaQueryWrapper<AuthAdmin>().eq(AuthAdmin::getEmail, email)
        );

        Long adminId;
        if (existingAdmin == null) {
            AuthAdmin admin = new AuthAdmin();
            admin.setEmail(email);
            admin.setUsername(initConfig.getUsername().trim());
            admin.setPassword(passwordEncoder.encode(initConfig.getPassword()));
            admin.setNickname(initConfig.getNickname());
            admin.setAvatar(systemParamService.getDefaultAvatarUrl());
            admin.setStatus(EnableStatus.ENABLED.getCode());
            authAdminMapper.insert(admin);
            adminId = admin.getId();
            log.info("检测到系统无超级管理员，已根据环境变量自动初始化超管账号，邮箱：{}", email);
        } else {
            adminId = existingAdmin.getId();
        }

        AuthAccountRole binding = new AuthAccountRole();
        binding.setAccountType(AccountType.ADMIN.getCode());
        binding.setAccountId(adminId);
        binding.setRoleId(superAdminRole.getId());
        authAccountRoleMapper.insert(binding);
    }

    private boolean hasExistingSuperAdmin(Long superAdminRoleId) {
        List<AuthAccountRole> bindings = authAccountRoleMapper.selectList(
                new LambdaQueryWrapper<AuthAccountRole>()
                        .select(AuthAccountRole::getAccountId)
                        .eq(AuthAccountRole::getAccountType, AccountType.ADMIN.getCode())
                        .eq(AuthAccountRole::getRoleId, superAdminRoleId)
        );
        if (bindings.isEmpty()) {
            return false;
        }
        List<Long> accountIds = bindings.stream().map(AuthAccountRole::getAccountId).distinct().toList();
        Long activeAdminCount = authAdminMapper.selectCount(
                new LambdaQueryWrapper<AuthAdmin>().in(AuthAdmin::getId, accountIds)
        );
        return activeAdminCount != null && activeAdminCount > 0L;
    }
}
