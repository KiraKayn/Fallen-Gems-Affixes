package net.kayn.fallen_gems_affixes.adventure.set.bonus;

import java.util.List;

public class ThresholdTester {
    List<Integer> thresholds;

    public ThresholdTester(List<Integer> thresholds) {
        this.thresholds = thresholds.stream().sorted().toList();
    }

    public int diff(int a, int b) {
        if (a == b) return 0;
        int ta = 0;
        int tb = 0;
        for (int threshold : thresholds) {
            if (threshold <= a) ta++;
            if (threshold <= b) tb++;
        }
        return tb - ta;
    }

    // Note if the thresholds field is not sorted by natural sequence,
    // this could be a wrong result
    public int test(int a) {
        int finalThreshold = 0;
        for (int threshold : thresholds) {
            if (threshold <= a) finalThreshold++;
            else break;
        }
        return finalThreshold;
    }
}
