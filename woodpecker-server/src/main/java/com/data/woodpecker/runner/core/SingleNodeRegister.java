package com.data.woodpecker.runner.core;

import org.springframework.stereotype.Component;

/**
 * 单节点注册实现（本期默认）。
 *
 * 固定 totalSlot=1, slot=0，调度线程拉取全部 START 命令。
 * 多机部署时替换为基于 datavines-registry-mysql 的动态槽位实现。
 */
@Component
public class SingleNodeRegister implements Register {

    @Override
    public int getTotalSlot() {
        return 1;
    }

    @Override
    public int getSlot() {
        return 0;
    }
}
