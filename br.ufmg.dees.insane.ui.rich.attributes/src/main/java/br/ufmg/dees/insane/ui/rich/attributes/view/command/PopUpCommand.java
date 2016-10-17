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

package br.ufmg.dees.insane.ui.rich.attributes.view.command;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.RedrawCommand;
import br.ufmg.dees.insane.commons.command.SetMoveMouseCommand;
import br.ufmg.dees.insane.commons.command.SetRotationMouseCommand;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.ui.rich.attributes.GeneralInternalInterfaceAttributes;
import br.ufmg.dees.insane.ui.rich.attributes.InternalInterfaceAttributes;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;

/**
 * Command to initialialize This class is a implementation of the interface
 * Command.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @see br.ufmg.dees.insane.commons.command.Command
 */
public class PopUpCommand implements Command {

  private InternalInterfaceAttributes parent;

  /**
   * The Constructor method for this class.
   * 
   * @param parent The parent interface.
   */
  public PopUpCommand(InternalInterfaceAttributes parent) {
    this.parent = parent;
    PopupMenu demo = new PopupMenu();
    demo.createPopupMenu();

  }

  /** {@inheritDoc} */
  public void execute() {

  }

  /** {@inheritDoc} */
  public void undo() {

  }

  /** {@inheritDoc} */
  public void redo() {

  }

  /**
   * This inner class creates the PopUpMenu. This class is a implementation of
   * the interface Command.
   * 
   * @author Samuel Penna, Roque Pitangueira
   * @see br.ufmg.dees.insane.commons.command.Command
   */
  public class PopupMenu {
    private JMenuItem menuItem1;
    private JMenuItem menuItem2;
    private JMenuItem menuItem3;
    private JMenuItem menuItem4;
    private JMenuItem menuItem5;

    /**
     * Create and initialize the popupmenu.
     */
    public void createPopupMenu() {
      // Create the popup menu.
      JPopupMenu popup = new JPopupMenu();

      menuItem1 = new JMenuItem("Reset");
      menuItem1.addActionListener(new ActionListener() {

        public void actionPerformed(ActionEvent event) {
          RedrawCommand cmd = new RedrawCommand((parent));
          cmd.execute();
        }
      });

      popup.add(menuItem1);

      menuItem2 = new JMenuItem("Information");
      menuItem2.addActionListener(new ActionListener() {

        public void actionPerformed(ActionEvent event) {
          InformationCommand cmd = new InformationCommand((parent));
          cmd.execute();
        }
      });

      popup.add(menuItem2);

      popup.addSeparator();

      menuItem3 = new JMenuItem("Move");
      menuItem3.addActionListener(new ActionListener() {

        public void actionPerformed(ActionEvent event) {
          SetMoveMouseCommand cmd = new SetMoveMouseCommand((parent));
          cmd.execute();
        }
      });

      popup.add(menuItem3);

      menuItem4 = new JMenuItem("Spin");
      menuItem4.addActionListener(new ActionListener() {

        public void actionPerformed(ActionEvent event) {
          // SetSpinMouseCommand cmd = new SetSpinMouseCommand((parent));
          // cmd.execute();
        }
      });

      popup.add(menuItem4);

      menuItem5 = new JMenuItem("Rotate");
      menuItem5.addActionListener(new ActionListener() {

        public void actionPerformed(ActionEvent event) {
          SetRotationMouseCommand cmd = new SetRotationMouseCommand((parent));
          cmd.execute();
        }
      });

      popup.add(menuItem5);

      // menuItem2 = new JMenuItem("Another popup menu item");
      // menuItem2.addActionListener(
      // new ActionListener(){
      // public void actionPerformed(ActionEvent event){
      // }
      // });
      // popup.add(menuItem2);

      MouseListener popupListener = new PopupListener(popup);
      ((IView) parent.getView()).getDrawingArea().addMouseListener(popupListener);
    }

    /**
     * Listener the mouse event to call the pop up menu. This class is a
     * implementation of the interface Command.
     * 
     * @author Samuel Penna, Roque Pitangueira
     * @see br.ufmg.dees.insane.commons.command.Command
     */
    class PopupListener extends MouseAdapter {

      private JPopupMenu popup;

      /**
       * The Constructor method for this class.
       * 
       * @param popupMenu The pop up menu.
       */
      public PopupListener(JPopupMenu popupMenu) {
        popup = popupMenu;
      }

      /** {@inheritDoc} */
      @Override
      public void mousePressed(MouseEvent e) {
        maybeShowPopup(e);
      }

      /** {@inheritDoc} */
      @Override
      public void mouseReleased(MouseEvent e) {
        maybeShowPopup(e);
      }

      /**
       * @param e Mouse event.
       */
      private void maybeShowPopup(MouseEvent e) {
        if (e.isPopupTrigger()) {
          popup.show(e.getComponent(), e.getX() + 5, e.getY() - 15);
        }
      }

      /**
       * @return the popup
       */
      public JPopupMenu getPopup() {
        return popup;
      }

      /**
       * @param popup the popup to set
       */
      public void setPopup(JPopupMenu popup) {
        this.popup = popup;
      }
    }

  }

  /**
   * The method return the getParent.
   * 
   * @return the parent
   */
  public InternalInterfaceAttributes getParent() {
    return parent;
  }

  /**
   * The method sets the InternalInterfacePostp.
   * 
   * @param parent the parent to set
   */
  public void setParent(GeneralInternalInterfaceAttributes parent) {
    this.parent = parent;
  }

}
