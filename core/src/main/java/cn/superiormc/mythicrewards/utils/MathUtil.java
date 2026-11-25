package cn.superiormc.mythicrewards.utils;

import cn.superiormc.mythicrewards.managers.ConfigManager;
import cn.superiormc.mythicrewards.managers.ErrorManager;
import redempt.crunch.Crunch;
import redempt.crunch.functional.ExpressionEnv;

import java.util.concurrent.ThreadLocalRandom;

public class MathUtil {

    public static double doCalculate(String mathStr) {
        try {
            if (!ConfigManager.configManager.getBoolean("math.enabled")) {
                return Double.parseDouble(mathStr);
            }
            if (ConfigManager.configManager.getBoolean("math.enable-function", true)) {
                ExpressionEnv env = new ExpressionEnv();
                env.addFunction("piecewise", values -> {
                    if (values.length % 2 == 0) {
                        throw new IllegalArgumentException("piecewise requires condition/value pairs followed by a default value");
                    }
                    for (int i = 0; i < values.length - 1; i += 2) {
                        if (values[i] != 0) {
                            return values[i + 1];
                        }
                    }
                    return values[values.length - 1];
                });
                env.addFunction("sum", d -> {
                    double s = 0;
                    for (double v : d) {
                        s += v;
                    }
                    return s;
                });
                env.addFunction("max", d -> {
                    if (d.length == 0) {
                        return 0;
                    }
                    double m = d[0];
                    for (int i = 1; i < d.length; i++) {
                        m = Math.max(m, d[i]);
                    }
                    return m;
                });
                env.addFunction("min", d -> {
                    if (d.length == 0) return 0;
                    double m = d[0];
                    for (int i = 1; i < d.length; i++) {
                        m = Math.min(m, d[i]);
                    }
                    return m;
                });
                env.addFunction("avg", d -> {
                    if (d.length == 0) {
                        return 0;
                    }
                    double s = 0;
                    for (double v : d) {
                        s += v;
                    }
                    return s / d.length;
                });
                env.addFunction("random", d -> {
                    ThreadLocalRandom random = ThreadLocalRandom.current();

                    // random()：0 到 1
                    if (d.length == 0) {
                        return random.nextDouble();
                    }

                    // random(max)：0 到 max
                    if (d.length == 1) {
                        double min = Math.min(0, d[0]);
                        double max = Math.max(0, d[0]);
                        return min == max ? min : random.nextDouble(min, max);
                    }

                    // random(min, max)
                    double min = Math.min(d[0], d[1]);
                    double max = Math.max(d[0], d[1]);
                    return min == max ? min : random.nextDouble(min, max);
                });
                return Crunch.compileExpression(mathStr, env).evaluate();
            }
            return Crunch.evaluateExpression(mathStr);
        }
        catch (Throwable throwable) {
            if (ConfigManager.configManager.getBoolean("debug")) {
                throwable.printStackTrace();
            }
            ErrorManager.errorManager.sendErrorMessage("§cError: Your number option value " +
                    mathStr + " can not be read as a number, maybe" +
                    "set math.enabled to false in config.yml maybe solve this problem!");
            return 0;
        }
    }

}
