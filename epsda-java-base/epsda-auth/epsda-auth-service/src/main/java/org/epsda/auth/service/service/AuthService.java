package org.epsda.auth.service.service;

import org.epsda.auth.api.dto.ChangePasswordRequest;
import org.epsda.auth.api.dto.EmailLoginRequest;
import org.epsda.auth.api.dto.UserRegisterRequest;
import org.epsda.auth.api.dto.UserResetPasswordRequest;
import org.epsda.auth.api.enums.AccountType;
import org.epsda.auth.api.vo.AdminProfileVO;
import org.epsda.auth.api.vo.LoginResponse;
import org.epsda.auth.api.vo.UserProfileVO;
import org.springframework.web.multipart.MultipartFile;

/**
 * Created with IntelliJ IDEA.
 * Description: 管理员与普通用户注册、登录、登出及个人会话服务接口
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:40
 * Package Name: org.epsda.auth.service.service
 * Project Name: epsda-java-base
 */
public interface AuthService {

    /**
     * 普通用户邮箱注册（强制校验邮箱唯一性、注册验证码与非空密码）
     *
     * @param request 注册请求
     */
    void registerUser(UserRegisterRequest request);

    /**
     * 普通用户通过邮箱验证码自助重置密码（生成随机字母与数字组合密码并发送至邮箱）
     *
     * @param request 重置密码请求
     */
    void resetUserPassword(UserResetPasswordRequest request);

    /**
     * 管理员登录（支持邮箱 + 密码或邮箱 + 验证码）
     *
     * @param request 登录请求
     * @return 登录令牌与管理员摘要信息
     */
    LoginResponse loginAdmin(EmailLoginRequest request);

    /**
     * 普通用户登录（支持邮箱 + 密码或邮箱 + 验证码）
     *
     * @param request 登录请求
     * @return 登录令牌与用户摘要信息
     */
    LoginResponse loginUser(EmailLoginRequest request);

    /**
     * 当前账号退出登录
     *
     * @param accountType 账号体系
     */
    void logout(AccountType accountType);

    /**
     * 获取当前登录管理员的资料、角色、权限标识与可见菜单树
     *
     * @return 管理员资料视图
     */
    AdminProfileVO getCurrentAdminProfile();

    /**
     * 获取当前登录普通用户的资料、角色与权限标识
     *
     * @return 普通用户资料视图
     */
    UserProfileVO getCurrentUserProfile();

    /**
     * 当前管理员修改自身密码
     *
     * @param request 密码修改请求
     */
    void changeAdminPassword(ChangePasswordRequest request);

    /**
     * 当前普通用户修改自身密码
     *
     * @param request 密码修改请求
     */
    void changeUserPassword(ChangePasswordRequest request);

    /**
     * 当前管理员上传并更新自身头像
     *
     * @param file 头像图片文件
     * @return 更新后的 OSS 头像访问地址
     */
    String updateAdminAvatar(MultipartFile file);

    /**
     * 当前普通用户上传并更新自身头像
     *
     * @param file 头像图片文件
     * @return 更新后的 OSS 头像访问地址
     */
    String updateUserAvatar(MultipartFile file);
}
