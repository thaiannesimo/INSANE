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

package br.ufmg.dees.insane.ui.rich.crossSection.view.dialog;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.InsaneConstants;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.parser.combinations.Combinable;

/**
 * This dialog allows the user to choose different materials for each face by giving it's label.
 * @author Débora Cordeiro
 * @since 2009
 */
public class ChooseCombinableDialog extends JDialog {
		
	private static final long serialVersionUID = 1L;
	private ResourceBundle bundle;
	private ResourceBundle bundle2;
	
	//lists
	private JList combinablesList;
	
	//scrollPanes
	private JScrollPane combinablesListScrollPane;
	
	//panels
	private JPanel combinablesPanel;
			
	//buttons 
	private JButton cancelButton;
	private JButton okButton;
			
	private InternalInterface intFrame;
	
	private String[] combinablesLabelList;
	private Combinable combinable;

	/**
	 * The Constructor method for this class.
	 * @param parent the parent interface
	 * @param modal the modal
	 */
	public ChooseCombinableDialog(InternalInterface parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichCrossSection", intFrame.getOwner().getLocale());
		this.bundle2 = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		
		this.combinablesLabelList = Combinable.getInstanciables();
		initComponents();
	}

	/**
	 * This method initializes the dialog. It's called by the constructor.
	 * 
	 */
	private void initComponents() {
				
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		this.setSize(new Dimension(400, 400));
		this.setPreferredSize(new Dimension(400, 400));
		this.setMaximumSize(new Dimension(400, 400));
		this.setMinimumSize(new Dimension(400, 400));

		this.setResizable(false);
		this.setTitle("Combinable");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);

		//combinablesPanel
		combinablesPanel = new JPanel();
		combinablesPanel.setLayout(new GridLayout());
		combinablesPanel.setBorder(BorderFactory.createTitledBorder(null, "", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		combinablesPanel.setBounds(25, 10, 350, 300);
		getContentPane().add(combinablesPanel);
		
		//combinablesList
		combinablesList = new JList(combinablesLabelList);
		combinablesList.setBackground(new Color(0, 0, 0));
		combinablesList.setForeground(new Color(0, 255, 0));
		combinablesListScrollPane = new JScrollPane();
		combinablesListScrollPane.setViewportView(combinablesList);
		combinablesList.setSelectionMode(1);
		combinablesList.setSelectedIndex(0);
		combinablesPanel.add(combinablesListScrollPane);
				
		// OK button
		okButton = new JButton();
		okButton.setText(bundle.getString("dlgCFMBtnOk"));
		okButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(okButton);
		okButton.setBounds(100, 330, 80, 25);
		okButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				if ((String) combinablesList.getSelectedValue() != null) {
					combinable = Combinable.getInstance((String) combinablesList.getSelectedValue());
				}								
					if (combinable == null) {
						JOptionPane.showMessageDialog(intFrame, "Choose another combinable type, the chosen one is not valid!", "Invalid Combinable", JOptionPane.WARNING_MESSAGE);
					} else {						
																	
						close();
					}
					
			}
		});
	
		// cancel button
		cancelButton = new JButton();
		cancelButton.setText(bundle.getString("dlgCFMBtnCancel"));
		cancelButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(cancelButton);
		cancelButton.setBounds(220, 330, 80, 25);
		cancelButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
			
				((InsaneInterface) intFrame.getOwner()).getStatusBar().addText("Cancel");
				((InsaneInterface) intFrame.getOwner()).getStatusBar().setModuleButtons(InsaneConstants.MODULE_GEOMETRY);
			
				close();
				
			}
		});
				
	} //end of initComponents
	
	/**
	 * @return the combinable
	 */
	public Combinable getCombinable() {
		return combinable;
	}

	/**
	 * @param combinable the combinable to set
	 */
	public void setCombinable(Combinable combinable) {
		this.combinable = combinable;
	}

	/**
	 * The method disposes this dialog. 
	 */
	private void close() {
		this.dispose();
			
	}
	

} 


