package com.smartisanos.launcher.badge;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** QQ and WeChat can replace a single notification with a localized unread summary. */
final class MessageBadgeCount {
    private static final String TOTAL = "([0-9]{1,6})\\+?\\s*(?:[条條](?:新|未读|未讀)?(?:消息|訊息)|(?:new |unread )?messages?)";
    private static final Pattern SUMMARY = Pattern.compile(
            "(?:^|[（(【\\[])\\s*" + TOTAL + "\\s*[）)】\\]]?\\s*$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PREFIX = Pattern.compile(
            "^\\s*[【\\[]\\s*([0-9]{1,6})\\+?\\s*(?:[条條](?:(?:新|未读|未讀)?(?:消息|訊息))?|(?:new |unread )?messages?)\\s*[】\\]]",
            Pattern.CASE_INSENSITIVE);

    private MessageBadgeCount() {}

    static int resolve(int number, CharSequence title, CharSequence text, CharSequence subText) {
        int result = Math.max(1, number);
        result = Math.max(result, read(SUMMARY, title));
        result = Math.max(result, read(SUMMARY, subText));
        result = Math.max(result, read(PREFIX, text));
        return Math.min(999, result);
    }

    private static int read(Pattern pattern, CharSequence value) {
        if (value == null) return 0;
        Matcher match = pattern.matcher(value);
        return match.find() ? Integer.parseInt(match.group(1)) : 0;
    }
}
