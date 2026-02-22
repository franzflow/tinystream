package org.franzflow.tinystream;

import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.concurrent.*;

@RequiredArgsConstructor
final class OperatorRunner {
    private final Operator operator;
    private final List<Connection<?, ?>> connections;

    private boolean stopped = false;

    public synchronized CompletableFuture<?> start() {
        final var executor = Executors.newSingleThreadExecutor();
        return CompletableFuture.runAsync(this::run, executor);
    }

    private synchronized void run() {
        operator.setup();

        while (!stopped) {
            if (operator instanceof Source) {
                // Emit events for sources
                final var source = (Source) operator;
                source.emit();
            }

            for (Connection connection: connections) {
                final var output = connection.getOutput();
                final var input = connection.getInput();
                final var info = input.getConnectionInfo();
                final var data = output.getBlockingQueue().poll();

                if (data == null) {
                    continue;
                }

                input.getConsumer().accept(info, data);
            }
        }

        operator.tearDown();
    }

    public synchronized void stop() {
        stopped = true;
    }
}
