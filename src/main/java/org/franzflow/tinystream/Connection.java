package org.franzflow.tinystream;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class Connection<CONNECTION, DATA> {
    private final Input<CONNECTION, DATA> input;
    private final Output<CONNECTION, DATA> output;
}
