package org.jfree.chart.plot.component;

import java.awt.Shape;

import org.jfree.chart.entity.ChartEntity;

public class ButtonEntity extends ChartEntity {

    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    private ChartButton button;

    public ButtonEntity(Shape area, int rendererIndex, ChartButton button) {
        super(area, button.getTooltip(), null);
        this.button = button;
    }

    public ChartButton getButton() {
        return this.button;
    }

}
