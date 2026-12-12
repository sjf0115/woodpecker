package com.woodpecker.engine.api.env;

import java.util.List;

import com.woodpecker.engine.api.component.Component;

/**
 * 一次执行的环境抽象（对照 DataVines Execution）：按 source/transform/sink 三段组件编排执行
 */
public interface Execution<SR extends Component, TF extends Component, SK extends Component> {

    void execute(List<SR> sources, List<TF> transforms, List<SK> sinks) throws Exception;

    void stop() throws Exception;

    void prepare() throws Exception;
}
