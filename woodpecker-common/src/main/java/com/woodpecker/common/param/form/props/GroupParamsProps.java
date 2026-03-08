package com.woodpecker.common.param.form.props;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.woodpecker.common.param.form.PluginParams;

import java.util.List;

/**
 * the props field in form-create`s json rule
 */
public class GroupParamsProps {

    private List<PluginParams> rules;

    private int fontSize;

    @JsonProperty("rules")
    public List<PluginParams> getRules() {
        return rules;
    }

    public GroupParamsProps setRules(List<PluginParams> rules) {
        this.rules = rules;
        return this;
    }

    @JsonProperty("fontSize")
    public int getFontSize() {
        return fontSize;
    }

    public GroupParamsProps setFontSize(int fontSize) {
        this.fontSize = fontSize;
        return this;
    }
}
