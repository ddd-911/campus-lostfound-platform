package com.lostfound.android.network;

/**
 * API 接口地址
 * HttpUtil 的 BASE_URL 已含 /api 前缀，这里路径以 / 开头即可
 */
public class ApiService {

    // ====== 用户模块 ======
    public static final String USER_LOGIN = "/user/login";              // POST
    public static final String USER_REGISTER = "/user/register";        // POST
    public static final String USER_INFO = "/user/info/";               // GET + id
    public static final String USER_UPDATE = "/user/update";            // PUT

    // ====== 失物模块 ======
    public static final String LOST_LIST = "/lost/list";                // GET ?page,size,typeId,keyword,address
    public static final String LOST_DETAIL = "/lost/detail/";           // GET + id
    public static final String LOST_PUBLISH = "/lost/publish";          // POST
    public static final String LOST_DELETE = "/lost/delete/";           // DELETE + id
    public static final String LOST_MY = "/lost/my/";                   // GET + userId

    // ====== 拾物模块 ======
    public static final String FIND_LIST = "/find/list";                // GET ?page,size,typeId,keyword,address
    public static final String FIND_DETAIL = "/find/detail/";           // GET + id
    public static final String FIND_PUBLISH = "/find/publish";          // POST
    public static final String FIND_DELETE = "/find/delete/";           // DELETE + id
    public static final String FIND_MY = "/find/my/";                   // GET + userId

    // ====== 留言模块 ======
    public static final String MESSAGE_LIST = "/message/list";          // GET ?publishType,publishId
    public static final String MESSAGE_ADD = "/message/add";            // POST

    // ====== 认领模块 ======
    public static final String CLAIM_SUBMIT = "/claim/submit";          // POST
    public static final String CLAIM_MY = "/claim/my/";                 // GET + userId
    public static final String CLAIM_RECEIVED = "/claim/received/";     // GET + userId
    public static final String CLAIM_AUDIT = "/claim/audit";            // PUT ?id,status

    // ====== 分类 & 匹配 ======
    public static final String TYPE_LIST = "/type/list";                // GET
    public static final String MATCH_RECOMMEND = "/match/recommend";    // GET
}
