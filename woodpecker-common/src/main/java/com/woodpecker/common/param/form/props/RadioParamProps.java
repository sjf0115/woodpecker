package com.woodpecker.common.param.form.props;


import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * front-end radio component props attributes
 */
public class RadioParamProps {

    /**
     * the color of the text when Radio is activated in the form of a button
     */
    private String textColor;

    /**
     * the fill color and border color of the button form of Radio when activated
     */
    private String fill;

    @JsonProperty("textColor")
    public String getTextColor() {
        return textColor;
    }

    public void setTextColor(String textColor) {
        this.textColor = textColor;
    }

    @JsonProperty("fill")
    public String getFill() {
        return fill;
    }

    public void setFill(String fill) {
        this.fill = fill;
    }
}
