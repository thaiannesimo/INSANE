/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.commons.dialogs;

import br.ufmg.dees.insane.commons.view.InternalInterface;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dialog;
import java.awt.Frame;
import java.awt.event.ContainerAdapter;
import java.awt.event.ContainerEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JComboBox;
import javax.swing.JDialog;

/**
 * A dialog box that handles window closing, the ENTER key and the ESCAPE key
 * for you. All you have to do is implement ok() (called when Enter is pressed)
 * and cancel() (called when Escape is pressed, or window is closed). Adapted
 * from JEdit source code (http://www.jedit.org)
 * 
 * @author Slava Pestov
 */
public abstract class EnhancedDialog extends JDialog {

  private static final long serialVersionUID = 1L;

  private KeyHandler keyHandler;

  /**
   * Creates new EnhancedDialog.
   * 
   * @param parent The parent InternalInterface
   * @param title The dialog title
   * @param modal sets if it is a modal dialog
   */
  public EnhancedDialog(InternalInterface parent, String title, boolean modal) {
    this(parent.getOwner(), title, modal);
  }

  /**
   * Creates new EnhancedDialog.
   * 
   * @param parent The parent Frame
   * @param title The dialog title
   * @param modal sets if it is a modal dialog
   */
  public EnhancedDialog(Frame parent, String title, boolean modal) {
    super(parent, title, modal);
    init();
  }

  /**
   * Creates new EnhancedDialog.
   * 
   * @param parent The parent Dialog
   * @param title The dialog title
   * @param modal sets if it is a modal dialog
   */
  public EnhancedDialog(Dialog parent, String title, boolean modal) {
    super(parent, title, modal);
    init();
  }

  /** {@inheritDoc} */
  public abstract void ok();

  /** {@inheritDoc} */
  public abstract void cancel();

  /**
   * A private method thats initializes the dialog.
   */
  private void init() {
    ((Container) getLayeredPane()).addContainerListener(new ContainerHandler());
    getContentPane().addContainerListener(new ContainerHandler());

    keyHandler = new KeyHandler();
    addKeyListener(keyHandler);
    addWindowListener(new WindowHandler());

    setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
  }

  /**
   * A class that Recursively adds our key listener to sub-components.
   * 
   */
  class ContainerHandler extends ContainerAdapter {

    /** {@inheritDoc} */
    public void componentAdded(ContainerEvent evt) {
      componentAdded(evt.getChild());
    }

    /** {@inheritDoc} */
    public void componentRemoved(ContainerEvent evt) {
      componentRemoved(evt.getChild());
    }

    /**
     * Private method to add a Component.
     * 
     * @param comp The Component to be added
     */
    private void componentAdded(Component comp) {
      comp.addKeyListener(keyHandler);
      if (comp instanceof Container) {
        Container cont = (Container) comp;
        cont.addContainerListener(this);
        Component[] comps = cont.getComponents();
        for (int i = 0; i < comps.length; i++) {
          componentAdded(comps[i]);
        }
      }
    }

    /**
     * Private method to remove a Component.
     * 
     * @param comp The Component to be removed
     */
    private void componentRemoved(Component comp) {
      comp.removeKeyListener(keyHandler);
      if (comp instanceof Container) {
        Container cont = (Container) comp;
        cont.removeContainerListener(this);
        Component[] comps = cont.getComponents();
        for (int i = 0; i < comps.length; i++) {
          componentRemoved(comps[i]);
        }
      }
    }
  }

  /**
   * An implementation of KeyAdapter.
   * 
   */
  class KeyHandler extends KeyAdapter {

    /** {@inheritDoc} */
    @SuppressWarnings("unchecked")
    public void keyPressed(KeyEvent evt) {
      if (evt.isConsumed()) {
        return;
      }
      if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
        // crusty workaround
        Component comp = getFocusOwner();
        while (comp != null) {
          if (comp instanceof JComboBox) {
            JComboBox<Object> combo = (JComboBox<Object>) comp;
            if (combo.isEditable()) {
              Object selected = combo.getEditor().getItem();
              if (selected != null) {
                combo.setSelectedItem(selected);
              }
            }
            break;
          }
          comp = comp.getParent();
        }
        ok();
        evt.consume();
      } else if (evt.getKeyCode() == KeyEvent.VK_ESCAPE) {
        cancel();
        evt.consume();
      }
    }
  }

  /**
   * An implementation of WindowAdapter.
   * 
   */
  class WindowHandler extends WindowAdapter {

    /** {@inheritDoc} */
    public void windowClosing(WindowEvent evt) {
      cancel();
    }
  }

}
