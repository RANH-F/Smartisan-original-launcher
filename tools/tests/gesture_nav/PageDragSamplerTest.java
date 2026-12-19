import com.smartisanos.launcher.gesture.PageDragSampler;

public class PageDragSamplerTest {
    private static void check(float actual, float expected) {
        if (Math.abs(actual - expected) > 0.001f || Float.isNaN(actual)) {
            throw new AssertionError(actual + " != " + expected);
        }
    }

    public static void main(String[] args) {
        PageDragSampler sampler = new PageDragSampler();
        for (int sign : new int[]{1, -1}) {
            check(sampler.move(12 * sign, 100, 100), 12 * sign);
            check(sampler.move(12 * sign, 106, 109), 6 * sign);
            check(sampler.move(12 * sign, 112, 118), 18 * sign);
            check(sampler.finish(), 0);
            check(sampler.move(12 * sign, 200, 200), 12 * sign);
            check(sampler.move(12 * sign, 206, 207), 2 * sign);
            check(sampler.finish(), 10 * sign);
            check(sampler.finish(), 0);
        }
        for (int interval = 1; interval <= 20; interval++) {
            for (int age = 0; age <= 24; age++) {
                float sum = 0;
                long time = 500;
                for (int dx : new int[]{12, 12, 9, -8, -7, 0, 4}) {
                    sum += sampler.move(dx, time, time + age);
                    time += interval;
                }
                check(sum + sampler.finish(), 22);
            }
        }
    }
}
