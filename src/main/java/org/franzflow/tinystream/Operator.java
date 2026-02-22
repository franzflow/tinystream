package org.franzflow.tinystream;

import java.util.List;

public interface Operator {
    void setup();
    void tearDown();
    List<Output<?, ?>> getOutputs();
    List<Input<?, ?>> getInputs();
}
