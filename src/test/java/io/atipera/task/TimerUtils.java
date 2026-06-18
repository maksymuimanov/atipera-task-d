package io.atipera.task;

import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;
import org.springframework.util.StopWatch;

import java.time.Duration;
import java.util.concurrent.Callable;

@UtilityClass
class TimerUtils {
    @SneakyThrows
    public static <T> T callWithTimer(StopWatch stopWatch, Callable<T> callable) {
        stopWatch.start();
        T output = callable.call();
        stopWatch.stop();
        return output;
    }

    public static Duration fetchDuration(StopWatch stopWatch) {
        return Duration.ofMillis(stopWatch.getTotalTimeMillis());
    }
}
