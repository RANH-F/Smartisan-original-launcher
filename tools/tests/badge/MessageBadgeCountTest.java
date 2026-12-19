package com.smartisanos.launcher.badge;

public final class MessageBadgeCountTest {
    private static void check(int expected, int number, String title, String text, String subText) {
        int actual = MessageBadgeCount.resolve(number, title, text, subText);
        if (expected != actual) throw new AssertionError(expected + " != " + actual);
    }

    public static void main(String[] args) {
        check(1, 0, null, null, null);
        for (int count : new int[] {1, 3, 3, 5, 2}) {
            check(count, 0, "QQ(" + count + "条新消息)", null, null);
            check(count, 1, "微信", "[" + count + "条] 内容", null);
        }
        check(6, 6, "群（3条新消息）", "[3条消息]", null);
        check(8, 1, null, null, "8 條新訊息");
        check(13, 1, "Group (13 new messages)", null, null);
        check(1, 0, "群123", "收到 45 条新消息", null);
        check(1, 1, null, "[2026] 内容", null);
        check(999, 0, "群(1000+条新消息)", null, null);
        System.out.println("MessageBadgeCount PASS");
    }
}
