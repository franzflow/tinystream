package org.franzflow.tinystream;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.function.BiConsumer;

@RequiredArgsConstructor
@Getter
public class Input<CONNECTION, DATA> {
    private final CONNECTION connectionInfo;
    private final BiConsumer<CONNECTION, DATA> consumer;
}
