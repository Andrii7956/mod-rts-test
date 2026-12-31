package com.realmcraft.rts.perf;

public class TickBudgetScheduler {
    private final double budgetNanos;
    private final int baseThrottleTicks;
    private int cursor = 0;

    public TickBudgetScheduler(double budgetMs, int baseThrottleTicks) {
        this.budgetNanos = Math.max(1.0, budgetMs) * 1_000_000.0;
        this.baseThrottleTicks = Math.max(1, baseThrottleTicks);
    }

    public int runWithinBudget(int totalTasks, java.util.function.IntConsumer task) {
        long start = System.nanoTime();
        int executed = 0;
        while (executed < totalTasks) {
            int index = (cursor + executed) % totalTasks;
            task.accept(index);
            executed++;
            if (executed % 8 == 0 && (System.nanoTime() - start) >= budgetNanos) {
                break;
            }
        }
        cursor = (cursor + executed) % Math.max(1, totalTasks);
        return executed;
    }

    public int getBaseThrottleTicks() {
        return baseThrottleTicks;
    }
}
