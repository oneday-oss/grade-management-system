
package com.jxust.grade.common;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 成绩计算规则：总评 = 平时×r1 + 期中×r2 + 期末×r3（权重为百分数）；
 * 等级：优秀≥90、良好≥80、中等≥70、及格≥60、不及格<60；
 * 绩点：总评≥60 时 (总评-50)/10，否则 0。
 */
public class ScoreCalculator {

    private ScoreCalculator() {
    }

    public static BigDecimal calcTotal(BigDecimal regular, BigDecimal midterm, BigDecimal fin,
                                       BigDecimal regularRatio, BigDecimal midtermRatio, BigDecimal finalRatio) {
        BigDecimal total = BigDecimal.ZERO;
        total = total.add(nvl(regular).multiply(nvl(regularRatio)).divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));
        total = total.add(nvl(midterm).multiply(nvl(midtermRatio)).divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));
        total = total.add(nvl(fin).multiply(nvl(finalRatio)).divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));
        return total.setScale(1, RoundingMode.HALF_UP);
    }

    public static String levelOf(BigDecimal total) {
        if (total == null) {
            return null;
        }
        if (total.compareTo(BigDecimal.valueOf(90)) >= 0) {
            return "优秀";
        }
        if (total.compareTo(BigDecimal.valueOf(80)) >= 0) {
            return "良好";
        }
        if (total.compareTo(BigDecimal.valueOf(70)) >= 0) {
            return "中等";
        }
        if (total.compareTo(BigDecimal.valueOf(60)) >= 0) {
            return "及格";
        }
        return "不及格";
    }

    public static BigDecimal pointOf(BigDecimal total) {
        if (total == null || total.compareTo(BigDecimal.valueOf(60)) < 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal point = total.subtract(BigDecimal.valueOf(50)).divide(BigDecimal.TEN, 2, RoundingMode.HALF_UP);
        BigDecimal max = new BigDecimal("5.00");
        return point.compareTo(max) > 0 ? max : point;
    }

    public static String statusName(Integer status) {
        if (status == null) {
            return "草稿";
        }
        return switch (status) {
            case 1 -> "待审核";
            case 2 -> "已通过";
            case 3 -> "已退回";
            default -> "草稿";
        };
    }

    private static BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
