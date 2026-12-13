package com.etnet.newsscreen;

import java.util.Enumeration;

import javax.swing.JTree;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;

/**
 * @classname : CenterTree.java
 * @author : chris
 * @version :
 * @data : 2010-5-21
 */
public class CenterTree extends JTree {

    public CenterTree() {
        TreeCellRender render = new TreeCellRender();
        this.setCellRenderer(render);
    }

    public void expandTree() {
        TreeNode root = (TreeNode) this.getModel().getRoot();
        if (root != null)
            expandAll(this, new TreePath(root), true);
    }

    private void expandAll(JTree tree, TreePath parent, boolean expand) {
        // Traverse children
        TreeNode node = (TreeNode) parent.getLastPathComponent();
        if (node.getChildCount() >= 0) {
            for (Enumeration e = node.children(); e.hasMoreElements();) {
                TreeNode n = (TreeNode) e.nextElement();
                TreePath path = parent.pathByAddingChild(n);
                expandAll(tree, path, expand);
            }
        }

        // Expansion or collapse must be done bottom-up
        if (expand) {
            tree.expandPath(parent);
        } else {
            tree.collapsePath(parent);
        }
    }

}
