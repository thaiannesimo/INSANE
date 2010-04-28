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
package br.ufmg.dees.insane.ui.rich.meshJOGL.view.dialog;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.meshJOGL.controller.MeshJOGLController;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.InternalInterfaceAttributes;
import br.ufmg.dees.insane.util.loads.LoadCombinationUtil;
 
/**
 * 
 * @author Debora Coelho Cordeiro
 * @since 26 April 2010
 */
public class ChooseLoadingToShowDialog extends JDialog implements ActionListener { 
	private static final long serialVersionUID = 1L;
	private ResourceBundle bundle;
	
	//lists
	private JList selectedLoadingsList;
	private JList loadingsList;
	
	//scrollPanes
	private JScrollPane selectedListScrollPane;
	private JScrollPane loadingsListScrollPane;
	
	//panels
	private JPanel panel;
	private JPanel loadings;
	private JPanel selected;
	private JPanel loadingsPanel;
	private JPanel selectedLoadingsPanel;
			
	//buttons 
	private JButton selectButton;
	private JButton removeButton;
	private JButton closeButton;
			
	private InternalInterfaceAttributes intFrame;
	private MeshJOGLController controller;
	private Combinable combinable;
		
	private String[] loadingsAvailableLabelList;
	private String[] loadingsSelectedLabelList;
	private InnerListModel listModel = new InnerListModel();
		
	private ArrayList<LoadCombinationUtil> loadingsAvailable;
	
	/**
	 * The Constructor method for this class.
	 * @param parent the parent interface
	 * @param modal the modal
	 */
	public ChooseLoadingToShowDialog(InternalInterfaceAttributes parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.controller = ((MeshJOGLController)((IViewJOGL) intFrame.getView()).getControllerJOGL());
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichCrossSection", intFrame.getOwner().getLocale());
		this.combinable = intFrame.getCombinable();
		this.loadingsAvailable = combinable.getLoadCombinations();
					
		initComponents();
	}

	/**
	 * This method initializes the dialog. It's called by the constructor.
	 * 
	 */
	private void initComponents() {
		Dimension dimButtons = new Dimension(100, 25);
		
		int size1 = loadingsAvailable.size();
		loadingsAvailableLabelList = new String[size1];
		
		for (int i = 0; i < size1; i++) {
			loadingsAvailableLabelList[i] = loadingsAvailable.get(i).getLabel();
		}				
		
		int size2 = controller.getVisibleLoads().size();
		loadingsSelectedLabelList = new String[size2];
		
		for (int i = 0; i < size2; i++) {
		//	loadingsSelectedLabelList[i] = controller.getVisibleLoads().get(i);
		}				
				
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		this.setSize(new Dimension(500, 400));
		this.setPreferredSize(new Dimension(500, 400));
		this.setMaximumSize(new Dimension(500, 400));
		this.setMinimumSize(new Dimension(500, 400));

		this.setResizable(false);
		this.setTitle("Choose Visible Loadings");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));
		
		//panel
		panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
		panel.setBorder(BorderFactory.createTitledBorder(null, "", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		getContentPane().add(panel);
		
		//loadings
		loadings = new JPanel();
		loadings.setLayout(new BoxLayout(loadings, BoxLayout.Y_AXIS));
		loadings.setBorder(BorderFactory.createTitledBorder(null, "", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		panel.add(loadings);
		
		//loadingsPanel
		loadingsPanel = new JPanel();
		loadingsPanel.setLayout(new GridLayout());
		loadingsPanel.setBorder(BorderFactory.createTitledBorder(null, "", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		loadingsPanel.setBounds(10, 20, 240, 230);
		loadings.add(loadingsPanel);
		
		//loadingsList
		loadingsList = new JList(loadingsAvailableLabelList);
		loadingsList.setBackground(new Color(0, 0, 0));
		loadingsList.setForeground(new Color(0, 255, 0));
		loadingsListScrollPane = new JScrollPane();
		loadingsListScrollPane.setViewportView(loadingsList);
		loadingsPanel.add(loadingsListScrollPane);
		
		//selected
		selected= new JPanel();
		selected.setLayout(new BoxLayout(selected, BoxLayout.Y_AXIS));
		selected.setBorder(BorderFactory.createTitledBorder(null, "", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		
		panel.add(selected);
		
		//selectedLoadingsPanel
		selectedLoadingsPanel = new JPanel();
		selectedLoadingsPanel.setLayout(new GridLayout());
		selectedLoadingsPanel.setBorder(BorderFactory.createTitledBorder(null, "", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		selectedLoadingsPanel.setBounds(10, 20, 240, 230);
		selected.add(selectedLoadingsPanel);
		
		selectedLoadingsList = new JList(loadingsSelectedLabelList);
		selectedLoadingsList.setModel(listModel);
		selectedLoadingsList.setBackground(new Color(0, 0, 0));
		selectedLoadingsList.setForeground(new Color(255, 153, 0));
		selectedListScrollPane = new JScrollPane();
		selectedListScrollPane.setViewportView(selectedLoadingsList);

		selectedLoadingsPanel.add(selectedListScrollPane);
		
		//selectButton
		selectButton = new JButton();
		selectButton.setText("select>>");
		selectButton.setFont(new Font("Arial", Font.PLAIN, 11));
		loadings.add(selectButton);
		this.setDimensionComponent(selectButton, dimButtons);
		selectButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				select();
						
			}
		});
		
		//revoveButton
		removeButton= new JButton();
		removeButton.setText("<<remove");
		removeButton.setFont(new Font("Arial", Font.PLAIN, 11));
		selected.add(removeButton);
		this.setDimensionComponent(removeButton, dimButtons);
		removeButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				remove();
			}
		});
		
		//closeButton
		closeButton= new JButton();
		closeButton.setText("close");
		closeButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(closeButton);
		this.setDimensionComponent(closeButton, dimButtons);
		
		closeButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				close();	
			}
		});
		
	} //end of initComponents
	
	

	/**
	 * The method disposes this dialog. 
	 */
	private void close() {
		this.dispose();
		
	}
	
	/**
	 *  
	 */
	private void remove() {
			
	}

	/**
	 * Copy the selected values of the pointsList to the selectedLoadingsList.
	 */
	private void select() {
	
	Object[] selectedLoadings = this.loadingsList.getSelectedValues();
	String[] choices = new String[selectedLoadings.length];
	for (int i = 0; i < selectedLoadings.length; i++) {
		choices[i] = (String) selectedLoadings[i];
	//	if (!this.controller.getVisibleLoads().contains(choices[i])) {
//			this.controller.getVisibleLoads().add(choices[i]);
//		}
	}	
	
	 listModel = new InnerListModel();
	 listModel.add(choices);
	 selectedLoadingsList.setModel(listModel);
	 	 
}


public void actionPerformed(ActionEvent e) {
	// TODO Auto-generated method stub
}

/** 
 * Sets the dimensions for the components.
 * @param comp The Component
 * @param dim The Dimension
 */
private void setDimensionComponent(Component comp, Dimension dim) {
	comp.setSize(dim);
	comp.setPreferredSize(dim);
	comp.setMinimumSize(dim);
	comp.setMaximumSize(dim);
}

}
