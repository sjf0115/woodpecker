package com.data.woodpecker.runner.core;

/**
 * 节点注册抽象（对照 DataVines io.datavines.server.registry.Register 的槽位语义）。
 *
 * DataVines 通过 ZooKeeper/MySQL registry 为多节点分配槽位（slot / totalSlot），
 * 调度线程按 {@code MOD(commandId, totalSlot) == slot} 分片拉取命令，实现多节点负载均衡。
 *
 * woodpecker 本期为单节点部署，用 {@link SingleNodeRegister} 固定 (totalSlot=1, slot=0)；
 * 未来多机部署时，迁移 datavines-registry-mysql 插件替换本接口实现即可，执行框架零改动。
 */
public interface Register {

    /** 总槽位数（参与命令分片的节点总数） */
    int getTotalSlot();

    /** 当前节点槽位号（0-based） */
    int getSlot();
}
