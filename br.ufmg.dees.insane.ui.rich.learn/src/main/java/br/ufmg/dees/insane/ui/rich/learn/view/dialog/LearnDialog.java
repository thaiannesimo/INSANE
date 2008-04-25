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

package br.ufmg.dees.insane.ui.rich.learn.view.dialog;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.ResourceBundle;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.ToolTipManager;

import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;

/**
 * LearnDialog is a interface for Learn's dialogs.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public abstract class LearnDialog implements ActionListener, MouseListener, WindowListener {
	
	private InternalInterfaceLearn parent;
	private ResourceBundle bundle;
	private int selectionElemsNumber = 0;
	private int selectionPointsNumber = 0;
	public static final int OK_OPTION = 0;
	public static final int CANCEL_OPTION = 1;
	private JTabbedPane tabbedPane = new JTabbedPane();
	private JDialog dlg;
	private JPanel confirmationPane = new JPanel();
	private JButton ok = new JButton("OK");
	private JButton cancel = new JButton("Cancel");
	
	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public LearnDialog(InternalInterfaceLearn parent) {
		this.parent = parent;
		this.dlg = new JDialog(parent.getOwner());
		this.getParent().getView().getDrawingArea().addMouseListener(this);
		InternalInterfaceLearn.getbtnSolution().addActionListener(this);
		this.getDialog().addWindowListener(this);
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());
		ToolTipManager.sharedInstance().setInitialDelay(0);
	}
	
	/**
	 * The method that executes and prepares the dialog to be shown.
	 */
	protected abstract void execute();
	
	/**
	 * The method that shows the dialog.
	 * @param title The title.
	 */
	protected void showDialog(String title) {
		dlg.setTitle(bundle.getString(title));
		dlg.setModal(false);
		dlg.setMaximumSize(new Dimension(400, 300));
		dlg.setLocationRelativeTo(parent);
		dlg.getContentPane().setLayout(new BorderLayout());
		dlg.getContentPane().add(tabbedPane, BorderLayout.CENTER);
		dlg.getContentPane().add(confirmationPane, BorderLayout.SOUTH);
		dlg.getRootPane().setDefaultButton(ok);

		//Sets up confirmation pane
		confirmationPane.add(ok);
		ok.addActionListener(this);

		cancel.setMnemonic(KeyEvent.VK_C);
		confirmationPane.add(cancel);
		cancel.addActionListener(this);
		dlg.pack();
		dlg.setVisible(true);
	}
	
	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {
		JButton btn = (JButton) e.getSource();
		if (btn.getActionCommand() == "OK") {
			approvedPerform(OK_OPTION);
		} else {
			approvedPerform(CANCEL_OPTION);
		}
		dlg.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		dlg.dispose();
		dlg.setVisible(false);
	}
	
	/** {@inheritDoc} */
	protected void approvedPerform(int command) {
		this.getParent().getView().getDrawingArea().removeMouseListener(this);
		InternalInterfaceLearn.getbtnSolution().removeMouseListener(this);
	}

	/**
	 * The method return a NumberFormat.
	 * @return fmt The Number Format.
	 */
	public NumberFormat formatNumber() {
		DecimalFormat fmt = new DecimalFormat();
		DecimalFormatSymbols fsym = new DecimalFormatSymbols();
		fsym.setDecimalSeparator('.');
		fmt.setDecimalFormatSymbols(fsym);
		fmt.applyPattern("0.000E00");
		return fmt;
	}

	/**
	 * The method that return the number of tabs in the dialog.
	 * @return The number of tabs in the dialog.
	 */
	public int getNumberOfTabs() {
		if (!(this.tabbedPane.getTabCount() > 0)) {
			this.getParent().getView().getDrawingArea().removeMouseListener(this);
			InternalInterfaceLearn.getbtnSolution().removeMouseListener(this);
			dlg.dispose();
		}
		return this.tabbedPane.getTabCount();
	}
	
	/**
	 * Return the parent.
	 * @return parent The parent.
	 */
	public InternalInterfaceLearn getParent() {
		return parent;
	}

	/**
	 * Set the parent.
	 * @param parent The parent
	 */
	public void setParent(InternalInterfaceLearn parent) {
		this.parent = parent;
	}

	/**
	 * Return the dialog.
	 * @return dlg The dialog.
	 */
	public JDialog getDialog() {
		return dlg;
	}
	
	/**
	 * Return the tabbedPane.
	 * @return tabbedPane The tabbedPane.
	 */
	public JTabbedPane getTabbedPane() {
		return tabbedPane;
	}

	/**
	 * Return the bundle.
	 * @return bundle The bundle.
	 */
	public ResourceBundle getBundle() {
		return bundle;
	}

	/**
	 * Set the bundle.
	 * @param bundle The bundle
	 */
	public void setBundle(ResourceBundle bundle) {
		this.bundle = bundle;
	}

	/**
	 * Return the selectionElemsNumber.
	 * @return selectionElemsNumber The selectionElemsNumber.
	 */
	public int getSelectionElemsNumber() {
		return selectionElemsNumber;
	}

	/**
	 * Set the selectionElemsNumber.
	 * @param selectionElemsNumber The selectionElemsNumber
	 */
	public void setSelectionElemsNumber(int selectionElemsNumber) {
		this.selectionElemsNumber = selectionElemsNumber;
	}

	/**
	 * Return the selectionPointsNumber.
	 * @return selectionPointsNumber The selectionPointsNumber.
	 */
	public int getSelectionPointsNumber() {
		return selectionPointsNumber;
	}

	/**
	 * Set the selectionPointsNumber.
	 * @param selectionPointsNumber The selectionPointsNumber
	 */
	public void setSelectionPointsNumber(int selectionPointsNumber) {
		this.selectionPointsNumber = selectionPointsNumber;
	}
	
	/** {@inheritDoc} */
	public void mouseEntered(MouseEvent e) {
	}

	/** {@inheritDoc} */
	public void mouseExited(MouseEvent e) {
	}

	/** {@inheritDoc} */
	public void mousePressed(MouseEvent e) {
	}

	/** {@inheritDoc} */
	public void mouseReleased(MouseEvent arg0) {
	}
	
	/** {@inheritDoc} */
	public void windowActivated(WindowEvent e) {
	}

	/** {@inheritDoc} */
	public void windowClosed(WindowEvent e) {
	}

	/** {@inheritDoc} */
	public void windowClosing(WindowEvent e) {
		this.getParent().getView().getDrawingArea().removeMouseListener(this);
		InternalInterfaceLearn.getbtnSolution().removeMouseListener(this);
		dlg.dispose();
	}

	/** {@inheritDoc} */
	public void windowDeactivated(WindowEvent e) {
	}

	/** {@inheritDoc} */
	public void windowDeiconified(WindowEvent e) {
	}

	/** {@inheritDoc} */
	public void windowIconified(WindowEvent e) {
	}

	/** {@inheritDoc} */
	public void windowOpened(WindowEvent e) {
	}
}
