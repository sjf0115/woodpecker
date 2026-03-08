package com.woodpecker.common.param.form.props;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * SelectParamsProps
 */
public class SelectParamsProps {

    private boolean multiple;

    private boolean disabled;

    private String placeholder;

    private String size;

    @JsonProperty("multiple")
    public boolean getMultiple() {
        return multiple;
    }

    public SelectParamsProps setMultiple(boolean multiple) {
        this.multiple = multiple;
        return this;
    }

    @JsonProperty("placeholder")
    public String getPlaceholder() {
        return placeholder;
    }

    public SelectParamsProps setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
        return this;
    }

    @JsonProperty("disabled")
    public boolean getDisabled() {
        return disabled;
    }

    public SelectParamsProps setDisabled(boolean disabled) {
        this.disabled = disabled;
        return this;
    }

    @JsonProperty("size")
    public String getSize() {
        return size;
    }

    public SelectParamsProps setSize(String size) {
        this.size = size;
        return this;
    }
}
