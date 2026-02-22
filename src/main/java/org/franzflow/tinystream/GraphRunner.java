package org.franzflow.tinystream;

import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@RequiredArgsConstructor
public class GraphRunner {
    private final List<Operator> operators;

    private boolean started = false;
    private boolean stopped = false;
    private List<OperatorRunner> runners;

    public synchronized List<CompletableFuture<?>> start() {
        if (started) {
            throw new IllegalStateException();
        }

        started = true;
        final var connections = buildConnections();
        final var runners = buildRunners(connections);
        final var result = startRunners(runners);

        this.runners = runners;
        return result;
    }

    private List<List<Connection<?, ?>>> buildConnections() {
        final var connectionsForInputs = new HashSet<>();
        final var connectionToOutput = new HashMap<Object, Output<?, ?>>();
        final var result = new ArrayList<List<Connection<?, ?>>>();

        for (Operator operator: operators) {
            for (Input<?, ?> input: operator.getInputs()) {
                connectionsForInputs.add(input.getConnectionInfo());
            }

            for (Output<?, ?> output: operator.getOutputs()) {
                if (connectionToOutput.containsKey(output.getConnectionInfo())) {
                    // Only one output for a particular connection allowed
                    // Multiple inputs can consume the same output
                    throw new IllegalStateException();
                }

                connectionToOutput.put(output.getConnectionInfo(), output);
            }
        }

        if (!(connectionsForInputs.containsAll(connectionToOutput.keySet()) &&
              connectionToOutput.keySet().containsAll(connectionsForInputs))) {
            throw new IllegalStateException();
        }

        for (Operator operator: operators) {
            final var connections = new ArrayList<Connection<?, ?>>();

            for (Input<?, ?> input: operator.getInputs()) {
                final var output = connectionToOutput.get(input.getConnectionInfo());
                final var connection = new Connection(input, output);
                connections.add(connection);
            }

            result.add(connections);
        }

        return result;
    }

    private List<OperatorRunner> buildRunners(List<List<Connection<?, ?>>> connections) {
        final var result = new ArrayList<OperatorRunner>();

        for (int i = 0; i < operators.size(); i++) {
            final var operator = operators.get(i);
            final var list = connections.get(i);
            final var runner = new OperatorRunner(operator, list);
            result.add(runner);
        }

        return result;
    }

    private List<CompletableFuture<?>> startRunners(List<OperatorRunner> runners) {
        final var futures = new ArrayList<CompletableFuture<?>>();

        for (OperatorRunner runner: runners) {
            futures.add(runner.start());
        }

        return futures;
    }

    public synchronized void stop() {
        if (!started) {
            throw new IllegalStateException();
        }

        if (stopped) {
            throw new IllegalStateException();
        }

        stopped = true;

        for (OperatorRunner runner: runners) {
            runner.stop();
        }
    }
}
