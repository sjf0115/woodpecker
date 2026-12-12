package com.woodpecker.notification.plugin.email.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.Set;

@Data
@EqualsAndHashCode
@ToString
public class ReceiverConfig {

    private String to;

    private String cc;
}
