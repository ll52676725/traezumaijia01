package com.zumaiji.common;

public class Constants {

    public static final String AUTH_HEADER = "Authorization";
    public static final String TOKEN_PREFIX = "Bearer ";

    public static final String REDIS_USER_KEY = "user:";
    public static final String REDIS_FAMILY_KEY = "family:";
    public static final String REDIS_FAMILY_TREE_KEY = ":tree";
    public static final String REDIS_POSTS_KEY = ":posts:page:";
    public static final String REDIS_GUIDE_QUESTION_KEY = "guide:question:current";
    public static final String REDIS_FAMILY_CODE_KEY = "family:code:";
    public static final String REDIS_NOTIFICATION_UNREAD_KEY = ":notification:unread";

    public static final int STATUS_ACTIVE = 1;
    public static final int STATUS_INACTIVE = 0;
    public static final int STATUS_DELETED = 2;

    public static final int VISIBILITY_PUBLIC = 1;
    public static final int VISIBILITY_FAMILY = 2;
    public static final int VISIBILITY_PRIVATE = 3;

    public static final int ROLE_CREATOR = 1;
    public static final int ROLE_ADMIN = 2;
    public static final int ROLE_MEMBER = 3;
    public static final int ROLE_GUARDIAN = 4;
    public static final int ROLE_PENDING = 5;

    public static final int RELATION_TYPE_BLOOD = 1;
    public static final int RELATION_TYPE_SPOUSE = 2;
    public static final int RELATION_TYPE_SWORN = 3;
    public static final int RELATION_TYPE_ADOPTIVE = 4;

    public static final int APPLY_STATUS_PENDING = 1;
    public static final int APPLY_STATUS_PASSED = 2;
    public static final int APPLY_STATUS_REJECTED = 3;

    public static final int EVENT_STATUS_ONGOING = 1;
    public static final int EVENT_STATUS_COMPLETED = 2;
    public static final int EVENT_STATUS_CANCELLED = 0;

    public static final int REMINDER_TYPE_TOMB = 1;
    public static final int REMINDER_TYPE_PERIODIC = 2;
    public static final int REMINDER_TYPE_CUSTOM = 3;

    public static final int NOTIFICATION_TYPE_APPLY = 1;
    public static final int NOTIFICATION_TYPE_APPLY_PASSED = 2;
    public static final int NOTIFICATION_TYPE_APPLY_REJECTED = 3;
    public static final int NOTIFICATION_TYPE_EVENT = 4;
    public static final int NOTIFICATION_TYPE_TOMB = 5;
    public static final int NOTIFICATION_TYPE_PERIODIC = 6;
    public static final int NOTIFICATION_TYPE_INHERIT = 7;
    public static final int NOTIFICATION_TYPE_MEMORY = 8;

    public static final int GENDER_UNKNOWN = 0;
    public static final int GENDER_MALE = 1;
    public static final int GENDER_FEMALE = 2;
}
