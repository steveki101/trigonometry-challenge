package com.trigchallenge.math;

import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class TrigAngles {
    private static final double TWO_PI = Math.PI * 2.0;

    // Обычный режим: табличные углы (кратные π/6 и π/4)
    private static final int[] NORMAL_DENOMINATORS = {4, 6};

    // Хардкор: нестандартные дробные углы (кратные π/5, π/8, π/10, π/12)
    private static final int[] HARDCORE_DENOMINATORS = {5, 8, 10, 12};

    public record AngleEntry(double radians, String label) {}

    private TrigAngles() {}

    public static AngleEntry pickRandom(RandomSource random, int maxPiMultiplier, boolean hardcore) {
        int maxPi = Math.max(2, maxPiMultiplier);
        int[] denominators = hardcore ? HARDCORE_DENOMINATORS : NORMAL_DENOMINATORS;

        // Используем Map по строке дроби, чтобы не было дубликатов (например, 2π/4 и 3π/6 -> π/2)
        Map<String, AngleEntry> unique = new LinkedHashMap<>();

        for (int den : denominators) {
            int maxNum = maxPi * den;
            for (int num = 0; num <= maxNum; num++) {
                int g = gcd(num, den);
                int simpNum = num / g;
                int simpDen = den / g;

                // В хардкоре пропускаем слишком простые углы (целые π, π/2, π/3, π/4, π/6),
                // чтобы действительно выпадали дробные значения
                if (hardcore && (simpDen == 1 || simpDen == 2 || simpDen == 3 || simpDen == 4 || simpDen == 6)) {
                    continue;
                }

                String label = formatPiFraction(simpNum, simpDen);
                double rad = (Math.PI * simpNum) / simpDen;
                unique.putIfAbsent(label, new AngleEntry(rad, label));
            }
        }

        List<AngleEntry> pool = new ArrayList<>(unique.values());
        return pool.get(random.nextInt(pool.size()));
    }

    public static boolean isWithinTolerance(double targetRad, double chosenRad, double toleranceDegrees) {
        double normTarget = normalizeAngle(targetRad);
        double normChosen = normalizeAngle(chosenRad);

        double diff = Math.abs(normTarget - normChosen);
        if (diff > Math.PI) {
            diff = TWO_PI - diff;
        }

        return diff <= Math.toRadians(toleranceDegrees);
    }

    private static double normalizeAngle(double rad) {
        double mod = rad % TWO_PI;
        return (mod < 0) ? mod + TWO_PI : mod;
    }

    private static int gcd(int a, int b) {
        while (b != 0) {
            int t = a % b;
            a = b;
            b = t;
        }
        return a == 0 ? 1 : a;
    }

    private static String formatPiFraction(int num, int den) {
        if (num == 0) {
            return "0";
        }
        if (den == 1) {
            return (num == 1) ? "π" : (num + "π");
        }
        String numPart = (num == 1) ? "π" : (num + "π");
        return numPart + "/" + den;
    }
}
