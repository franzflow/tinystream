package org.franzflow.tinystream;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.concurrent.BlockingQueue;

@RequiredArgsConstructor
@Getter
public class Output<CONNECTION, DATA> {
    private final CONNECTION connectionInfo;
    private final BlockingQueue<DATA> blockingQueue;
}
