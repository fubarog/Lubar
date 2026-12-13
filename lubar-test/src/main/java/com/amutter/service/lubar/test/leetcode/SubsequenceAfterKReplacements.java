package com.amutter.service.lubar.test.leetcode;

import java.util.Arrays;
import java.util.Random;

/**
 * https://leetcode.cn/problems/subsequence-after-one-replacement/description/?envType=daily-question&envId=2026-12-13
 * 3983. 一次替换后的子序列（每日一题）的推广：s 至多替换 k 个字符后，能否成为 t 的子序列。
 *
 * <p>关键转化：替换让「s[i] 是否等于 t[j]」变得不重要，因为换成什么都行。
 * 于是问题等价于：在 t 中按下标递增给 s 的每个字符挑一个位置，
 * 使「字符不相等」的位置个数不超过 k（不相等就花一次替换）。
 *
 * <p>状态定义（这是整套 DP 的关键）：
 * dp[r][i] = 用「至多 r 次替换」匹配完 s[0..i) 后，t 中需要消耗的最少字符数（即结尾下标 + 1）。
 * 之所以一个标量就能刻画状态，是因为「最小结尾」具有支配性：
 * 结尾越靠前，可用的 t 越多，任何更大的结尾能完成的事它都能完成。
 *
 * <p>转移（nxt[p][c] 表示 t 中下标 >= p 的第一个字符 c，不存在记作 n）：
 * <pre>
 *   s[i-1] 不替换：dp[r][i] = nxt[dp[r][i-1]][s[i-1]] + 1
 *   s[i-1] 替换：  dp[r][i] = dp[r-1][i-1] + 1     // 换成 t 当前位置的字符，直接吞掉一个字符
 *   取 min
 * </pre>
 * 边界 dp[r][0] = 0；答案：dp[k][m] <= n（dp 对 r 单调，实际算到 r=k 即可）。
 *
 * <p>复杂度：时间 O(26n + k*m)，空间 O(26n + m)（两行滚动）。
 * 对比教科书二维 DP 的 O(m*n) 时间，k 较小时优势明显；k >= m 时直接退化为 m <= n。
 */
public class SubsequenceAfterKReplacements {

    private static final int ALPHABET = 26;

    /** 主解法：最小结尾位置 DP + 后缀下一个字符位置表。 */
    public boolean canBeSubsequence(String s, String t, int k) {
        int m = s.length();
        int n = t.length();
        if (m == 0) {
            return true;
        }
        if (m > n || k < 0) {
            return false;
        }
        if (k >= m) {                       // 每个字符都能换，只要长度够就行
            return true;
        }

        int inf = n + 1;                    // 大于 n 一律视为不可达
        int[][] nxt = buildNext(t);

        // r = 0：一次都不换，退化成纯贪心的精确匹配
        int[] prev = new int[m + 1];
        for (int i = 1; i <= m; i++) {
            prev[i] = step(nxt, n, prev[i - 1], s.charAt(i - 1));
        }
        if (prev[m] <= n) {
            return true;
        }

        int[] cur = new int[m + 1];
        for (int r = 1; r <= k; r++) {
            cur[0] = 0;
            for (int i = 1; i <= m; i++) {
                // 不替换：跳到 s[i-1] 在 t 中的下一个出现位置
                int keep = step(nxt, n, cur[i - 1], s.charAt(i - 1));
                // 替换：前缀用至多 r-1 次，第 i 个字符直接吃掉 t 的下一个字符
                int replace = prev[i - 1] < n ? prev[i - 1] + 1 : inf;
                cur[i] = Math.min(keep, replace);
            }
            if (cur[m] <= n) {
                return true;
            }
            int[] tmp = prev;
            prev = cur;
            cur = tmp;
        }
        return false;
    }

    /** 教科书版 DP：dp[i][j] = 把 s[0..i) 塞进 t[0..j) 最少要几次替换。O(m*n) 时间，O(n) 空间。 */
    public boolean canBeSubsequence2D(String s, String t, int k) {
        int m = s.length();
        int n = t.length();
        if (m == 0) {
            return true;
        }
        if (m > n) {
            return false;
        }

        int inf = m + 1;
        int[] dp = new int[n + 1];          // i = 0：空串，代价 0
        int[] next = new int[n + 1];
        for (int i = 1; i <= m; i++) {
            next[0] = inf;                  // s 前缀非空但没用 t 的任何字符，不可能
            char c = s.charAt(i - 1);
            for (int j = 1; j <= n; j++) {
                int diff = c == t.charAt(j - 1) ? 0 : 1;
                next[j] = Math.min(next[j - 1], dp[j - 1] + diff);
            }
            int[] tmp = dp;
            dp = next;
            next = tmp;
        }
        return dp[n] <= k;
    }

    /** nxt[p][c]：t 中下标 >= p 的第一个字符 c，不存在记作 n。 */
    private static int[][] buildNext(String t) {
        int n = t.length();
        int[][] nxt = new int[n + 1][ALPHABET];
        Arrays.fill(nxt[n], n);
        for (int p = n - 1; p >= 0; p--) {
            System.arraycopy(nxt[p + 1], 0, nxt[p], 0, ALPHABET);
            nxt[p][t.charAt(p) - 'a'] = p;
        }
        return nxt;
    }

    /** 从 end 开始找字符 c，返回匹配后的结尾位置 + 1；找不到返回 n + 1。 */
    private static int step(int[][] nxt, int n, int end, char c) {
        if (end >= n) {
            return n + 1;
        }
        int p = nxt[end][c - 'a'];
        return p < n ? p + 1 : n + 1;
    }

    /** 指数级暴力：枚举 s 每个字符占用的 t 位置，统计不相等个数。只用于小规模对拍。 */
    static boolean brute(String s, String t, int k) {
        return dfs(s, 0, t, 0, k);
    }

    private static boolean dfs(String s, int i, String t, int j, int budget) {
        if (i == s.length()) {
            return true;
        }
        if (s.length() - i > t.length() - j) {
            return false;
        }
        for (int p = j; p < t.length(); p++) {
            int cost = s.charAt(i) == t.charAt(p) ? 0 : 1;
            if (cost <= budget && dfs(s, i + 1, t, p + 1, budget - cost)) {
                return true;
            }
        }
        return false;
    }

    public static void main(String[] args) {
        SubsequenceAfterKReplacements sol = new SubsequenceAfterKReplacements();

        // 原题两个样例（k = 1）
        check(true, sol.canBeSubsequence("cat", "chat", 1), "cat -> chat, k=1");
        check(false, sol.canBeSubsequence("plane", "apple", 1), "plane -> apple, k=1");
        // 同一个例子放开 k：m == n 只有一种对法，不相等的位置共 4 个
        check(false, sol.canBeSubsequence("plane", "apple", 3), "plane -> apple, k=3");
        check(true, sol.canBeSubsequence("plane", "apple", 4), "plane -> apple, k=4");
        // 边界
        check(true, sol.canBeSubsequence("a", "a", 0), "单字符完全匹配, k=0");
        check(true, sol.canBeSubsequence("z", "a", 1), "单字符换一次, k=1");
        check(false, sol.canBeSubsequence("abc", "ab", 5), "长度不够, k 再大也没用");

        // 随机对拍：最小结尾 DP vs 二维 DP vs 暴力
        Random rnd = new Random(20261213L);
        for (int iter = 0; iter < 20000; iter++) {
            String s = randomString(rnd, 1 + rnd.nextInt(7));
            String t = randomString(rnd, 1 + rnd.nextInt(7));
            int k = rnd.nextInt(4);
            boolean expect = brute(s, t, k);
            boolean fast = sol.canBeSubsequence(s, t, k);
            boolean slow = sol.canBeSubsequence2D(s, t, k);
            if (fast != expect || slow != expect) {
                throw new AssertionError("对拍失败: s=" + s + ", t=" + t + ", k=" + k
                        + ", 暴力=" + expect + ", fast=" + fast + ", 2D=" + slow);
            }
        }
        System.out.println("随机对拍 20000 组通过");

        // 规模测试：m = n = 1e5，k = 1
        String bigS = randomString(rnd, 100_000);
        String bigT = randomString(rnd, 100_000);
        long start = System.nanoTime();
        boolean r = sol.canBeSubsequence(bigS, bigT, 1);
        System.out.printf("1e5 规模 k=1 结果 %b，耗时 %.1f ms%n", r, (System.nanoTime() - start) / 1e6);
    }

    private static void check(boolean expect, boolean actual, String name) {
        if (expect != actual) {
            throw new AssertionError(name + " 期望 " + expect + "，实际 " + actual);
        }
        System.out.println("通过：" + name + " -> " + actual);
    }

    private static String randomString(Random rnd, int len) {
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            sb.append((char) ('a' + rnd.nextInt(26)));
        }
        return sb.toString();
    }
}
