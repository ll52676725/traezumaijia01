package com.zumaiji.common;

import lombok.Getter;

@Getter
public enum ErrorCode {

    SUCCESS(0, "success"),

    TOKEN_MISSING(10001, "Token缺失"),
    TOKEN_INVALID(10002, "Token无效"),
    TOKEN_EXPIRED(10003, "Token已过期"),

    PERMISSION_DENIED(10101, "无访问权限"),
    NO_FAMILY_PERMISSION(10102, "无家族访问权限"),

    PARAM_MISSING(10201, "参数缺失"),
    PARAM_INVALID(10202, "参数格式错误"),
    PARAM_OUT_OF_RANGE(10203, "参数越界"),

    DATA_NOT_FOUND(10301, "数据不存在"),
    FAMILY_CODE_INVALID(10302, "家族码无效"),
    RELATION_CONFLICT(10303, "关系冲突"),
    MEMBER_COUNT_LIMIT(10304, "成员数量超限"),
    USER_ALREADY_EXISTS(10305, "用户已存在"),
    APPLY_ALREADY_PENDING(10306, "申请已提交，请等待审核"),
    FAMILY_NOT_EXISTS(10307, "家族不存在"),
    MEMBER_NOT_EXISTS(10308, "成员不存在"),
    POST_NOT_EXISTS(10309, "动态不存在"),
    EVENT_NOT_EXISTS(10310, "活动不存在"),
    REMINDER_NOT_EXISTS(10311, "提醒不存在"),
    NOTIFICATION_NOT_EXISTS(10312, "通知不存在"),
    CREATOR_CANNOT_LEAVE(10313, "创建者不能直接退出家族，请先转让或解散"),
    ALREADY_IN_FAMILY(10314, "已在该家族中"),
    NOT_IN_FAMILY(10315, "不在该家族中"),
    AUDIT_STATUS_INVALID(10316, "审核状态无效"),

    SYSTEM_ERROR(10401, "系统繁忙，请稍后重试"),
    FILE_UPLOAD_FAILED(10402, "文件上传失败"),
    DATABASE_ERROR(10403, "数据库操作失败"),
    REDIS_ERROR(10404, "Redis操作失败"),

    WECHAT_LOGIN_FAILED(10501, "微信登录失败"),
    WECHAT_API_ERROR(10502, "微信接口调用失败");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
