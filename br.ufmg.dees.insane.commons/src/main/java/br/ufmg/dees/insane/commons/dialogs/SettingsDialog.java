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

import java.awt.BorderLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.SettingsPanel;

/**
 * A class representing the standard settings dialog of the INSANE Graphical System.
 * @author Fennadez, Luiz Henrique
 * @since november 2007
 */
public class SettingsDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;

	private final InternalInterface parent;
	private final ResourceBundle bundle;
	private ArrayList<SettingsPanel> settingsPanel = new ArrayList<SettingsPanel>();

	/** 
	 * Creates new SettingsDialog.
	 * @param parent The parent InternalInterface
	 */
	public SettingsDialog(InternalInterface parent) {
		this.parent = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.Commons", parent.getOwner().getLocale());
	}

	/**
	 * Initializes the dialog.
	 */
	private void init() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);
		JTabbedPane tabbedPane = new JTabbedPane();
		tabbedPane.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
		for (int i = 0; i < settingsPanel.size(); i++) {
			tabbedPane.add(settingsPanel.get(i).getLabel(), settingsPanel.get(i));
		}

		JPanel buttonsPanel = new JPanel();
		JButton okButton = new JButton(bundle.getString("btnOk"));
		okButton.addActionListener(this);
		JButton cancelButton = new JButton(bundle.getString("btnCancel"));
		cancelButton.addActionListener(this);
		JButton applyButton = new JButton(bundle.getString("btnApply"));
		applyButton.addActionListener(this);
		buttonsPanel.add(okButton);
		buttonsPanel.add(cancelButton);
		buttonsPanel.add(applyButton);

		this.getContentPane().add(tabbedPane, BorderLayout.CENTER);
		this.getContentPane().add(buttonsPanel, BorderLayout.SOUTH);
	}

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {
		JButton btn = (JButton) e.getSource();
		if (btn.getActionCommand() == bundle.getString("btnOk")) {
			for (int i = 0; i < settingsPanel.size(); i++) {
				settingsPanel.get(i).approvedPerform();
			}
			this.dispose();
		}
		if (btn.getActionCommand() == bundle.getString("btnCancel")) {
			this.dispose();
		}
		if (btn.getActionCommand() == bundle.getString("btnApply")) {
			for (int i = 0; i < settingsPanel.size(); i++) {
				settingsPanel.get(i).approvedPerform();
			}
		}
		parent.getView().getController().compose();
		parent.getView().getDrawingArea().repaint();
	}

	/** {@inheritDoc} */
	public void showDialog() {
		init();
		this.setTitle(bundle.getString("uiSettingsDialog"));
		this.setLocationRelativeTo(parent.getOwner());
		this.setSize(370, 350);
		this.setResizable(false);
		this.setModal(true);
		this.validate();
		this.setVisible(true);
	}

	/** {@inheritDoc} */
	public ArrayList<SettingsPanel> getSettingsPanel() {
		return settingsPanel;
	}

	/** {@inheritDoc} */
	public void setSettingsPanel(ArrayList<SettingsPanel> settingsPanel) {
		this.settingsPanel = settingsPanel;
	}

	/** {@inheritDoc} */
	public void addSettingsPanel(SettingsPanel settingsPanel) {
		this.settingsPanel.add(settingsPanel);
	}

	/** {@inheritDoc} */
	public void removeSettingsPanel(SettingsPanel settingsPanel) {
		this.settingsPanel.remove(settingsPanel);
	}
}
