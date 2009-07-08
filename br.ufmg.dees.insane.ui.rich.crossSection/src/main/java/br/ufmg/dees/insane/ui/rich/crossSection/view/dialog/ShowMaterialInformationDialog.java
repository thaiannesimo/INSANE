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
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceDiscreteCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.DiscreteCrossSectionController;
import br.ufmg.dees.insane.ui.rich.crossSection.model.DiscreteCrossSectionModel;
import br.ufmg.dees.insane.ui.rich.crossSection.view.DiscreteCrossSectionViewState;

/**
 * This dialog allows the user to see the color chosen for each material used and 
 * the points that are made with it. 
 * @author Débora Cordeiro
 * @since 2008
 */
public class ShowMaterialInformationDialog extends JDialog {
		
	private static final long serialVersionUID = 1L;
	private ResourceBundle bundle;
	
	//lists
	private JList pointsList;
	private JList selectedPointsList;
	private JList materialsList;
	
	//scrollPanes
	private JScrollPane pointsListScrollPane;
	private JScrollPane selectedPointsListScrollPane;
	private JScrollPane materialsListScrollPane;
	
	//panels
	private JPanel points;
	private JPanel selectedPointsPanel;
	private JPanel materials;
	private JPanel materialsPanel;
			
	//buttons 
	private JButton okButton;
	private JButton applyButton; 
	private JButton btnColorBody;
				
	private InternalInterfaceDiscreteCrossSection intFrame;
	private DiscreteCrossSectionViewState state;
	private ArrayList<MaterialPoint> materialPointList;
	private ArrayList<Material>  instanciables;
		
	private String[] pointsLabelList;
	private String[] materialsLabelList;
	private InnerListModel listModel = new InnerListModel();
			
	/**
	 * The Constructor method for this class.
	 * @param parent the parent interface
	 * @param modal the modal
	 */
	public ShowMaterialInformationDialog(InternalInterfaceDiscreteCrossSection parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.state = (DiscreteCrossSectionViewState) ((IViewJOGL) intFrame.getView()).getViewStateJOGL();
		this.materialPointList = intFrame.getModel().getDg().getMaterialPoints();
		this.instanciables = intFrame.getModel().getMaterialsList();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichCrossSection", intFrame.getOwner().getLocale());
									
		initComponents();
	}

	/**
	 * This method initializes the dialog. It's called by the constructor.
	 * 
	 */
	private void initComponents() {
		
		//Redraws the discretized cross section with each material point's label.
		DiscreteCrossSectionModel model = intFrame.getModel();
		state.getMaterialPointVisualizable().setIsOn(true);
		state.getMaterialPointVisualizable().setLabelOn(true);
		((DiscreteCrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getMaterialPointComposer().setModel(model);
						
		((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();	
		
		int size1 = materialPointList.size();
		pointsLabelList = new String[size1];
		for (int i = 0; i < size1; i++) {
			pointsLabelList[i] = "" + (i + 1);
		}				
		
		int size2 = instanciables.size();
		materialsLabelList = new String[size2];
		for (int j = 0; j < size2; j++) {
			materialsLabelList[j] = instanciables.get(j).getLabel();			
		}
				
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		this.setSize(new Dimension(420, 400));
		this.setPreferredSize(new Dimension(420, 400));
		this.setMaximumSize(new Dimension(420, 400));
		this.setMinimumSize(new Dimension(420, 400));

		this.setResizable(false);
		this.setTitle(bundle.getString("dlgShowMatInfoTitle"));
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);
		
		//points
		points = new JPanel();
		points.setLayout(null);
		points.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgShowMatInfo"), TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		points.setBounds(220, 10, 170, 270);
		getContentPane().add(points);	
			
		//PointsList
		pointsList = new JList(pointsLabelList);
		pointsList.setBackground(new Color(0, 0, 0));
		pointsList.setForeground(new Color(0, 255, 0));
		pointsListScrollPane = new JScrollPane();
		pointsListScrollPane.setViewportView(pointsList);

		//SelectedPointsPanel
		selectedPointsPanel = new JPanel();
		selectedPointsPanel.setLayout(new GridLayout());
		selectedPointsPanel.setBorder(BorderFactory.createTitledBorder(null, "", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		selectedPointsPanel.setBounds(20, 20, 100, 230);
		points.add(selectedPointsPanel);
		
		selectedPointsList = new JList();
		selectedPointsList.setModel(listModel);
		selectedPointsList.setBackground(new Color(0, 0, 0));
		selectedPointsList.setForeground(new Color(255, 153, 0));
		selectedPointsListScrollPane = new JScrollPane();
		selectedPointsListScrollPane.setViewportView(selectedPointsList);

		selectedPointsPanel.add(selectedPointsListScrollPane);
				
		//materials
		materials = new JPanel();
		materials.setLayout(null);
		materials.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgCCSMPMaterials"), TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		materials.setBounds(10, 10, 200, 350);
		getContentPane().add(materials);
		
		//materialsPanel
		materialsPanel = new JPanel();
		materialsPanel.setLayout(new GridLayout());
		materialsPanel.setBorder(BorderFactory.createTitledBorder(null, "", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		materialsPanel.setBounds(10, 20, 180, 280);
		materials.add(materialsPanel);
		
		//materialsList
		materialsList = new JList(materialsLabelList);
		materialsList.setBackground(new Color(0, 0, 0));
		materialsList.setForeground(new Color(0, 255, 0));
		materialsListScrollPane = new JScrollPane();
		materialsListScrollPane.setViewportView(materialsList);
		materialsList.setSelectionMode(0);
		materialsPanel.add(materialsListScrollPane);
		
		//Color
		btnColorBody = new JButton();
		btnColorBody.setBackground(state.getDiscretizationVisualizable().getColorBodyList().get("colorCrossSection"));
		btnColorBody.setBounds(10, 310, 180, 25);
		btnColorBody.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				
				setVisible(true);
			}
		});
		materials.add(btnColorBody);
		
		// apply button
		applyButton = new JButton();
		applyButton.setText(bundle.getString("dlgShowMatInfoSee"));
		applyButton.setFont(new Font(bundle.getString("dlgShowMatInfoSee"), Font.PLAIN, 8));
		getContentPane().add(applyButton);
		applyButton.setBounds(220, 315, 70, 25);
		applyButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
								
				apply();
				
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
								
			}
		});
		
		// OK button
		okButton = new JButton();
		okButton.setText(bundle.getString("dlgCCSMBtnOk"));
		okButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(okButton);
		okButton.setBounds(320, 315, 70, 25);
		okButton.addActionListener(new ActionListener() {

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
		state.getMaterialPointVisualizable().setIsOn(false);
		((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().setClickedCommand(null);
		
	}

/**
 * This method goes trough the material points list and checks if the point has the material selected.
 */
private void apply() {
	
	int index = materialsList.getSelectedIndex();

	Material material = instanciables.get(index);
	btnColorBody.setBackground(state.getDiscretizationVisualizable().getColorBodyList().get(material.getLabel()));
		
	ArrayList<MaterialPoint> pts = new ArrayList<MaterialPoint>();
	for (int i = 0; i < materialPointList.size(); i++) {
		if (materialPointList.get(i).getMaterial() != null) {
			if (materialPointList.get(i).getMaterial().getLabel().equals(material.getLabel())) {
			pts.add(materialPointList.get(i));			
			}
		}
		
	}	
	
	String[] choices = new String[pts.size()];
	for (int i = 0; i < pts.size(); i++) {
		choices[i] = (String) pts.get(i).getLabel();
	}
	
	listModel = new InnerListModel();
	listModel.add(choices);
	selectedPointsList.setModel(listModel);
	
}
/** {@inheritDoc} */
public void actionPerformed(ActionEvent e) { 
	
}

} // end of initComponents
