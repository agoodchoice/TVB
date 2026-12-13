package info.clearthought.layout;

import java.awt.Component;
import java.awt.ComponentOrientation;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.util.ListIterator;

import javax.swing.JViewport;

import com.etnet.ui.componets.IQScrollPane;
import com.etnet.ui.componets.IQTable;

public class UnResizableTableLayout extends TableLayout {

    public UnResizableTableLayout() {
        super();
    }

    public UnResizableTableLayout(double[] col, double[] row) {
        super(col, row);
    }

    public UnResizableTableLayout(double[][] size) {
        super(size);
    }

    public void layoutContainer(Container container) {
        // Calculate sizes if container has changed size or components were
        // added
        Dimension d = container.getSize();

        if (dirty || (d.width != oldWidth) || (d.height != oldHeight))
            calculateSize(container);

        // Get component orientation and insets
        ComponentOrientation co = getComponentOrientation(container);
        boolean isRightToLeft = (co != null) && !co.isLeftToRight();
        Insets insets = container.getInsets();

        // Get components
        Component component[] = container.getComponents();

        // Layout components
        for (int counter = 0; counter < component.length; counter++) {
            try {
                // Get the entry for the next component
                ListIterator iterator = list.listIterator(0);
                Entry entry = null;

                while (iterator.hasNext()) {
                    entry = (Entry) iterator.next();

                    if (entry.component == component[counter])
                        break;
                    else
                        entry = null;
                }

                // Skip any components that have not been place in a specific
                // cell,
                // setting the skip component's bounds to zero
                if (entry == null) {
                    component[counter].setBounds(0, 0, 0, 0);
                    continue;
                }

                // The following block of code has been optimized so that the
                // preferred size of the component is only obtained if it is
                // needed. There are components in which the getPreferredSize
                // method is extremely expensive, such as data driven controls
                // with a large amount of data.

                // Get the preferred size of the component
                int preferredWidth = 0;
                int preferredHeight = 0;

                if ((entry.alignment[C] != FULL) || (entry.alignment[R] != FULL)) {
                    Dimension preferredSize = component[counter].getPreferredSize();

                    preferredWidth = preferredSize.width;
                    preferredHeight = preferredSize.height;
                }

                // Calculate the coordinates and size of the component
                int value[] = calculateSizeAndOffset(entry, preferredWidth, true);
                int x = value[0];
                int w = value[1];
                value = calculateSizeAndOffset(entry, preferredHeight, false);
                int y = value[0];
                int h = value[1];

                // Compensate for component orientation.
                if (isRightToLeft)
                    x = d.width - x - w + insets.left - insets.right;

                // Move and resize component
                component[counter].setBounds(x, y, w, h);

                /* add on 2010-07-26 */
                if (component[counter] instanceof IQScrollPane) {
                    IQScrollPane scrollPane = (IQScrollPane) (component[counter]);
                    Component comp = scrollPane.getViewport().getComponent(0);

                    if (comp instanceof IQTable) {
                        IQTable table = (IQTable) (comp);

                        int newHeight = table.getBaseRowHeight();
                        if (newHeight <= 0)
                            newHeight = 1;
                        table.setRowHeight(newHeight);

                        JViewport columnHeaderView = scrollPane.getColumnHeader();
                        if (columnHeaderView != null && columnHeaderView.getComponentCount() != 0) {
                            int oldWidth = columnHeaderView.getWidth();
                            if (table.getBaseHeaderHeight() > 0) {
                                newHeight = table.getBaseHeaderHeight();
                            }
                            if (newHeight <= 0)
                                newHeight = 1;
                            columnHeaderView.setPreferredSize(new Dimension(oldWidth, newHeight));
                        }
                    }
                }
                /* end add */

            } catch (Exception error) {
                // If any error occurs, set the bounds of this component to zero
                // and continue
                component[counter].setBounds(0, 0, 0, 0);
                error.printStackTrace();
                continue;
            }
        }
    }
}
