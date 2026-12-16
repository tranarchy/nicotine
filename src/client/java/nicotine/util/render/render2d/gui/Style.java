package nicotine.util.render.render2d.gui;

import nicotine.util.ColorUtil;

public class Style {
    public int color;
    public int bgColor;
    public int borderColor;
    public int underLineColor;
    public int hoverColor;
    public int hoverBgColor;
    public int hoverBorderColor;
    public int hoverUnderLineColor;
    public String hoverString;
    public int padding;
    public int indent;
    public int height;
    public int attributes;
    public String id;

    public Style() {
        this.color = ColorUtil.FOREGROUND_COLOR;
        this.bgColor = -1;
        this.borderColor = -1;
        this.underLineColor = -1;
        this.hoverColor = -1;
        this.hoverBgColor = -1;
        this.hoverBorderColor = -1;
        this.hoverUnderLineColor = -1;
        this.hoverString = "";
        this.padding = 5;
        this.indent = 0;
        this.height = -1;
        this.attributes = Attributes.ALIGN_CENTER_Y.get();
        this.id = "";
    }

    public Style(Style s) {
        this.color = s.color;
        this.bgColor = s.bgColor;
        this.borderColor = s.borderColor;
        this.hoverColor = s.hoverColor;
        this.hoverBgColor = s.hoverBgColor;
        this.hoverBorderColor = s.hoverBorderColor;
        this.hoverString = s.hoverString;
        this.padding = s.padding;
        this.indent = s.indent;
        this.height = s.height;
        this.attributes = s.attributes;
        this.id = s.id;
    }

    public Style color(int color) {
        this.color = color;
        return this;
    }

    public Style bgColor(int bgColor) {
        this.bgColor = bgColor;
        return this;
    }

    public Style borderColor(int borderColor) {
        this.borderColor = borderColor;
        return this;
    }

    public Style underLineColor(int underLineColor) {
        this.underLineColor = underLineColor;
        return this;
    }

    public Style hoverColor(int hoverColor) {
        this.hoverColor = hoverColor;
        return this;
    }

    public Style hoverBgColor(int hoverBgColor) {
        this.hoverBgColor = hoverBgColor;
        return this;
    }

    public Style hoverBorderColor(int hoverBorderColor) {
        this.hoverBorderColor = hoverBorderColor;
        return  this;
    }

    public Style hoverUnderLineColor(int hoverUnderLineColor) {
        this.hoverUnderLineColor = hoverUnderLineColor;
        return this;
    }

    public Style hoverString(String hoverString) {
        this.hoverString = hoverString;
        return  this;
    }

    public Style padding(int padding) {
        this.padding = padding;
        return this;
    }

    public Style indent(int indent) {
        this.indent = indent;
        return  this;
    }

    public Style height(int height) {
        this.height = height;
        return this;
    }

    public Style attributes(int attributes) {
        this.attributes = attributes;
        return this;
    }

    public Style attributesAdd(int attributes) {
        this.attributes |= attributes;
        return this;
    }

    public Style id(String id) {
        this.id = id;
        return this;
    }
}
