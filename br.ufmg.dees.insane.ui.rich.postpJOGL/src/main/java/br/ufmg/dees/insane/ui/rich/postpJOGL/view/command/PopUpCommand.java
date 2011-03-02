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
package br.ufmg.dees.insane.ui.rich.postpJOGL.view.command;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.commons.command.SetSpinMouseCommand;
import br.ufmg.dees.insane.drawingAreaJOGL.command.RedrawCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetMoveMouseCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SetRotationMouseCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.ui.rich.postpJOGL.GeneralInternalInterfacePostpJOGL;

/**
 * Command to initialialize This class is a implementation of the interface Command.
 * @author Samuel Penna, Roque Pitangueira
 * @see br.ufmg.dees.insane.commons.command.Command
 */
public class PopUpCommand implements Command {

	private GeneralInternalInterfacePostpJOGL parent;

	/**
	 * The Constructor method for this class.
	 * @param parent The parent interface.
	 */
	public PopUpCommand(GeneralInternalInterfacePostpJOGL parent) {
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
	 * This inner class creates the PopUpMenu. This class is a implementation of the interface
	 * Command.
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
					RedrawCommandJOGL cmd = new RedrawCommandJOGL((parent));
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
					SetMoveMouseCommandJOGL cmd = new SetMoveMouseCommandJOGL((parent));
					cmd.execute();
				}
			});

			popup.add(menuItem3);

			menuItem4 = new JMenuItem("Spin");
			menuItem4.addActionListener(new ActionListener() {

				public void actionPerformed(ActionEvent event) {
					SetSpinMouseCommand cmd = new SetSpinMouseCommand((parent));
					cmd.execute();
				}
			});

			popup.add(menuItem4);

			menuItem5 = new JMenuItem("Rotate");
			menuItem5.addActionListener(new ActionListener() {

				public void actionPerformed(ActionEvent event) {
					SetRotationMouseCommandJOGL cmd = new SetRotationMouseCommandJOGL((parent));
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
			((IViewJOGL) parent.getView()).getDrawingAreaJOGL().addMouseListener(popupListener);
		}

		/**
		 * Listener the mouse event to call the pop up menu. This class is a implementation of the
		 * interface Command.
		 * @author Samuel Penna, Roque Pitangueira
		 * @see br.ufmg.dees.insane.commons.command.Command
		 */
		class PopupListener extends MouseAdapter {

			private JPopupMenu popup;

			/**
			 * The Constructor method for this class.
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
	 * @return the parent
	 */
	public GeneralInternalInterfacePostpJOGL getParent() {
		return parent;
	}

	/**
	 * The method sets the InternalInterfacePostp.
	 * @param parent the parent to set
	 */
	public void setParent(GeneralInternalInterfacePostpJOGL parent) {
		this.parent = parent;
	}

}
