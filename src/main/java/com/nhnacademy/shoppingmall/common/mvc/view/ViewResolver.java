package com.nhnacademy.shoppingmall.common.mvc.view;

public class ViewResolver {

    public static final String DEFAULT_PREFIX = "/WEB-INF/views/";
    public static final String DEFAULT_POSTFIX = ".jsp";
    public static final String REDIRECT_PREFIX = "redirect:";
    public static final String DEFAULT_SHOP_LAYOUT = "/WEB-INF/views/layout/shop.jsp";
    public static final String DEFAULT_ADMIN_LAYOUT = "/WEB-INF/views/layout/admin.jsp";
    public static final String LAYOUT_CONTENT_HOLDER = "layout_content_holder";

    private final String prefix;
    private final String postfix;

    public ViewResolver() {
        this(DEFAULT_PREFIX, DEFAULT_POSTFIX);
    }

    public ViewResolver(String prefix, String postfix) {
        this.prefix = prefix;
        this.postfix = postfix;
    }

    public String getPath(String viewName) {
        // postfix+viewName+postfix 반환 합니다.
        if (viewName.startsWith("/")) {
            viewName = viewName.substring(1);
        }

        return prefix + viewName + postfix;
    }

    public boolean isRedirect(String viewName) {
        // REDIRECT_PREFIX가 포함되어 있는지 체크 합니다.
        String redirectSubstring = viewName.substring(0, REDIRECT_PREFIX.length());

        return redirectSubstring.compareToIgnoreCase(REDIRECT_PREFIX) == 0;
    }

    public String getRedirectUrl(String viewName) {
        // REDIRECT_PREFIX를 제외한 url을 반환 합니다.
        // redirect가 없는 view면 빈 문자열 return
        if (!isRedirect(viewName)) {
            return "";
        }

        return viewName.substring(REDIRECT_PREFIX.length());
    }

    public String getLayOut(String viewName) {

        /* viewName에
           /admin/경로가 포함되었다면 DEFAULT_ADMIN_LAYOUT 반환 합니다.
           /admin/경로가 포함되어 있지않다면 DEFAULT_SHOP_LAYOUT 반환 합니다.
        */

        return viewName.contains("/admin") ? DEFAULT_ADMIN_LAYOUT : DEFAULT_SHOP_LAYOUT;
    }
}
