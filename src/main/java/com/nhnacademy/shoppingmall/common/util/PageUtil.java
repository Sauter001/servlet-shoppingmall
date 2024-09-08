package com.nhnacademy.shoppingmall.common.util;

public class PageUtil {
    public static final int PAGE_SIZE = 12;

    public PageUtil() {
        throw new IllegalStateException("Utility class");
    }

    public static int getPagesByTotalCount(long totalCount) {
        return (totalCount == 0) ? 1 : (int) Math.ceil((double) totalCount / (double) PAGE_SIZE);
    }

    public static int getPagesByTotalCount(long totalCount, int pageSize) {
        return (totalCount == 0) ? 1 : (int) Math.ceil((double) totalCount / (double) pageSize);
    }
}
