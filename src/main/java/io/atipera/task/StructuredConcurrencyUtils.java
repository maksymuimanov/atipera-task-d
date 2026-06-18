package io.atipera.task;

import lombok.experimental.UtilityClass;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.ThreadFactory;
import java.util.function.Function;

import static java.util.concurrent.StructuredTaskScope.Joiner;
import static java.util.concurrent.StructuredTaskScope.Subtask;

@SuppressWarnings("preview")
@UtilityClass
public class StructuredConcurrencyUtils {
    public static <T, R> List<R> processItems(
            final ThreadFactory threadFactory,
            final Collection<T> items,
            final Function<T, R> itemMapper
    ) {
        try (final var taskScope = createTaskScope(threadFactory)) {
            return processItems(taskScope, items, itemMapper);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw ApiException.internalServer("Failed to process items", e);
        }
    }

    public static StructuredTaskScope<Object, Void> createTaskScope(final ThreadFactory threadFactory) {
        return StructuredTaskScope.open(Joiner.awaitAllSuccessfulOrThrow(),
                configuration -> configuration.withThreadFactory(threadFactory));
    }

    public static <T, R> List<R> processItems(
            final StructuredTaskScope<Object, Void> taskScope,
            final Collection<T> items,
            final Function<T, R> itemMapper
    ) throws InterruptedException {
        final var mappedResults = scheduleTasks(items, taskScope, itemMapper);
        taskScope.join();
        return unwrapTasks(mappedResults);
    }

    public static <T, R> List<Subtask<R>> scheduleTasks(
            final Collection<T> items,
            final StructuredTaskScope<Object, Void> taskScope,
            final Function<T, R> itemMapper
    ) {
        return items.stream()
                .map(item -> taskScope.fork(() -> itemMapper.apply(item)))
                .toList();
    }

    public static <T> List<T> unwrapTasks(final Collection<Subtask<T>> tasks) {
        return tasks.stream()
                .map(Subtask::get)
                .toList();
    }
}
