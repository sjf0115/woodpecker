package com.woodpecker.core.enums;

import org.springframework.context.i18n.LocaleContextHolder;

import java.util.Locale;
import java.util.Optional;

/**
 * 服务端错误码枚举。
 * 注意：与 com.woodpecker.common.enums.Status(ENABLE/DISABLE 业务状态)语义不同，
 * 故独立放置于 core.enums 包，避免冲突。
 *
 * 编码规则 xx-xx-xxxx：
 * 10 系统内置(01 系统 / 02 用户)、11 工作空间、12 数据源、13 任务、
 * 14 SLA 告警、15 租户、16 运行环境、17 错误数据存储、18 SLA、22 配置
 */
public enum Status {

    SUCCESS(200, "success", "成功"),
    FAIL(400, "Bad Request", "错误的请求"),
    REQUEST_ERROR(10010001, "Request Error", "请求错误"),
    INVALID_TOKEN(10010002, "Invalid Token ：{0}", "无效的Token ：{0}"),
    TOKEN_IS_NULL_ERROR(10010003, "Token is Null Error", "Token为空错误"),
    PLEASE_LOGIN(10010004, "Please login", "请登录"),
    USERNAME_HAS_BEEN_REGISTERED_ERROR(10020001, "The username {0} has been registered", "用户名 {0} 已被注册过"),
    REGISTER_USER_ERROR(10020002, "Register User {0} Error", "注册用户{0}失败"),
    USERNAME_OR_PASSWORD_ERROR(10020003, "Username or Email Error", "用户名或者密码错误"),
    USER_IS_NOT_EXIST_ERROR(10020004, "User is not exist", "用户不存在错误"),
    CREATE_VERIFICATION_IMAGE_ERROR(10020005, "create verification image error", "创建验证码错误"),
    EXPIRED_VERIFICATION_CODE(10020006, "expired verification code", "验证码已过期，请重新刷新"),
    INVALID_VERIFICATION_CODE(10020007, "invalid verification code", "错误的验证码，请重新输入"),
    OLD_PASSWORD_IS_INCORRECT_ERROR(10020008, "Old Password is Incorrect", "旧密码错误"),
    NEW_PASSWORD_CONFIRM_IS_INCORRECT_ERROR(10020009, "New Password Confirm is Incorrect", "新密码确认错误"),

    WORKSPACE_EXIST_ERROR(11010001, "WorkSpace {0} is Exist error", "工作空间 {0} 已存在错误"),
    CREATE_WORKSPACE_ERROR(11010002, "Create WorkSpace {0} Error", "创建工作空间 {0} 错误"),
    WORKSPACE_NOT_EXIST_ERROR(11010003, "WorkSpace {0} is Not Exist Error", "工作空间 {0} 不存在错误"),
    UPDATE_WORKSPACE_ERROR(11010004, "Update WorkSpace {0} Error", "更新工作空间 {0} 错误"),
    USER_IS_IN_WORKSPACE_ERROR(11010005, "User is in Workspace", "用户已经在工作空间错误"),
    USER_HAS_NO_AUTHORIZE_TO_REMOVE(11010006, "User has no authorize to remove", "用户没有权限移除错误"),
    USER_HAS_ONLY_ONE_WORKSPACE(11010007, "User has only one Workspace, can not exist", "用户只有一个工作空间，无法移除或退出"),

    DATASOURCE_EXIST_ERROR(12010001, "DataSource {0} is Exist error", "数据源 {0} 已存在错误"),
    CREATE_DATASOURCE_ERROR(12010002, "Create DataSource {0} Error", "创建数据源 {0} 错误"),
    DATASOURCE_NOT_EXIST_ERROR(12010003, "DataSource {0} is Not Exist Error", "数据源 {0} 不存在错误"),
    UPDATE_DATASOURCE_ERROR(12010004, "Update DataSource {0} Error", "更新数据源 {0} 错误"),
    GET_DATABASE_LIST_ERROR(12010005, "Get DataSource {0} Database List Error", "获取数据源 {0} 数据库列表错误"),
    GET_TABLE_LIST_ERROR(12010006, "Get DataSource {0} Database {1} Table List Error", "获取数据源 {0} 数据库 {1} 表列表错误"),
    GET_COLUMN_LIST_ERROR(12010007, "Get DataSource {0} Database {1} Table {2} Column List Error", "获取数据源 {0} 数据库 {1} 表 {2} 字段列表错误"),
    EXECUTE_SCRIPT_ERROR(12010008, "Execute Script {0} Error", "执行脚本 {0} 错误"),

    TASK_NOT_EXIST_ERROR(13010001, "Task {0} Not Exist Error", "任务{0}不存在错误"),
    TASK_LOG_PATH_NOT_EXIST_ERROR(13010002, "Task {0} Log Path  Not Exist Error", "任务 {0} 的日志路径不存在错误"),
    TASK_EXECUTE_HOST_NOT_EXIST_ERROR(13010003, "Task Execute Host {0} Not Exist Error", "任务 {0} 的执行服务地址不存在错误"),
    TASK_EXECUTE_NOT_RUNNING(13010004, "Taskt {0} has not running", "任务 {0} 还没有开始运行，请稍后重试"),

    JOB_PARAMETER_IS_NULL_ERROR(14010001, "Job {0} Parameter is Null Error", "作业 {0} 参数为空错误"),
    CREATE_JOB_ERROR(14010002, "Create Job {0} Error", "创建作业 {0} 错误"),
    JOB_NOT_EXIST_ERROR(14010003, "Job {0} Not Exist Error", "作业 {0} 不存在错误"),
    JOB_EXIST_ERROR(14010004, "Job {0} is Exist error", "作业 {0} 已存在错误"),
    UPDATE_JOB_ERROR(14010005, "Update Job {0} Error", "更新作业 {0} 错误"),

    CREATE_TENANT_ERROR(15010001, "Create Tenant {0} Error", "创建 Linux 用户 {0} 错误"),
    TENANT_NOT_EXIST_ERROR(15010002, "Tenant {0} Not Exist Error", "Linux 用户 {0} 不存在错误"),
    TENANT_EXIST_ERROR(15010003, "Tenant {0} is Exist error", "Linux 用户 {0} 已存在错误"),
    UPDATE_TENANT_ERROR(15010004, "Update Tenant {0} Error", "更新 Linux 用户 {0} 错误"),

    CREATE_ENV_ERROR(16010001, "Create Env {0} Error", "创建运行环境参数 {0} 错误"),
    ENV_NOT_EXIST_ERROR(16010002, "Env {0} Not Exist Error", "运行环境参数 {0} 不存在错误"),
    ENV_EXIST_ERROR(16010003, "Env {0} is Exist error", "运行环境参数 {0} 已存在错误"),
    UPDATE_ENV_ERROR(16010004, "Update Env {0} Error", "更新运行环境参数 {0} 错误"),

    CREATE_ERROR_DATA_STORAGE_ERROR(17010001, "Create Error Data Storage {0} Error", "创建错误数据存储 {0} 错误"),
    ERROR_DATA_STORAGE_NOT_EXIST_ERROR(17010002, "Error Data Storage {0} Not Exist Error", "错误数据存储 {0} 不存在"),
    ERROR_DATA_STORAGE_EXIST_ERROR(17010003, "Error Data Storage {0} is Exist error", "错误数据存储 {0} 已存在"),
    UPDATE_ERROR_DATA_STORAGE_ERROR(17010004, "Update Error Data Storage {0} Error", "更新 错误数据存储 {0} 错误"),

    SLA_ALREADY_EXIST_ERROR(18010001, "SLA {0} Already exist", "SLA {0} 已经存在"),
    SLA_SENDER_ALREADY_EXIST_ERROR(18020001, "SLA Sender {0}  Already exist", "SLA 发送器 {0} 已经存在"),
    SLA_JOB_IS_NOT_EXIST_ERROR(18010003, "SLA job {0} is not exist", "SLA job {0} 存在"),
    SLA_SENDER_NOT_EXIST_ERROR(18020002, "SLA Sender {0} Not Exist Error", "通知发送器 {0} 不存在错误"),
    CREATE_SLA_SENDER_ERROR(18020003, "Create SLA Sender {0} Error", "创建通知发送器 {0} 错误"),
    UPDATE_SLA_SENDER_ERROR(18020004, "Update SLA Sender {0} Error", "更新通知发送器 {0} 错误"),
    SLA_RECEIVER_NOT_EXIST_ERROR(18030001, "SLA Receiver {0} Not Exist Error", "通知接收器 {0} 不存在错误"),
    CREATE_SLA_RECEIVER_ERROR(18030002, "Create SLA Receiver {0} Error", "创建通知接收器 {0} 错误"),
    UPDATE_SLA_RECEIVER_ERROR(18030003, "Update SLA Receiver {0} Error", "更新通知接收器 {0} 错误"),

    CREATE_CONFIG_ERROR(22010001, "Create Config {0} Error", "创建参数 {0} 错误"),
    CONFIG_NOT_EXIST_ERROR(22010002, "Config {0} Not Exist Error", "参数 {0} 不存在错误"),
    CONFIG_EXIST_ERROR(22010003, "Config {0} is Exist error", "参数 {0} 已存在错误"),
    UPDATE_CONFIG_ERROR(22010004, "Update Config {0} Error", "更新参数 {0} 错误"),
    CAN_NOT_DELETE_DEFAULT_CONFIG_ERROR(22010005, "Can Not Delete Default Config {0} Error", "不能删除默认参数 {0} 错误"),
    ;

    private final int code;
    private final String enMsg;
    private final String zhMsg;

    Status(int code, String enMsg, String zhMsg) {
        this.code = code;
        this.enMsg = enMsg;
        this.zhMsg = zhMsg;
    }

    public int getCode() {
        return this.code;
    }

    public String getMsg() {
        if (Locale.SIMPLIFIED_CHINESE.getLanguage().equals(LocaleContextHolder.getLocale().getLanguage())) {
            return this.zhMsg;
        } else {
            return this.enMsg;
        }
    }

    /**
     * Retrieve Status enum entity by status code.
     */
    public static Optional<Status> findStatusBy(int code) {
        for (Status status : Status.values()) {
            if (code == status.getCode()) {
                return Optional.of(status);
            }
        }
        return Optional.empty();
    }
}
