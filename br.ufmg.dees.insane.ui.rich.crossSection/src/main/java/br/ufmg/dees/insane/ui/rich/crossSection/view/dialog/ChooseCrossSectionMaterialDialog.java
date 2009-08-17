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

import javax.swing.AbstractListModel;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.command.Command;
import br.ufmg.dees.insane.drawingAreaJOGL.command.SelectMouseCommandJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.crossSection.InternalInterfaceDiscreteCrossSection;
import br.ufmg.dees.insane.ui.rich.crossSection.controller.DiscreteCrossSectionController;
import br.ufmg.dees.insane.ui.rich.crossSection.model.DiscreteCrossSectionModel;
import br.ufmg.dees.insane.ui.rich.crossSection.view.DiscreteCrossSectionViewState;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.ClearSelectionCommand;
import br.ufmg.dees.insane.ui.rich.crossSection.view.command.CreateMaterialCommand;

/**
 * This dialog allows the user to choose different materials for each material
 * point by giving it's label.
 * @author Débora Cordeiro
 * @since 2008
 */
public class ChooseCrossSectionMaterialDialog extends JDialog {
		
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
	private JPanel pointsPanel;
	private JPanel selectedPointsPanel;
	private JPanel materials;
	private JPanel materialsPanel;
			
	//buttons 
	private JButton selectButton;
	private JButton pickPoitsButton;
	private JButton applyButton; 
	private JButton okButton;
	private JButton calcelButton;
	private JButton materialButton;
	private JButton btnColorBody;
				
	private InternalInterfaceDiscreteCrossSection intFrame;
	private DiscreteCrossSectionViewState state;
	private ArrayList<MaterialPoint> materialPointList;
	private Combinable combinable;
	private ArrayList<String>  instanciables;
	private ArrayList<Face> selectedFacesList;
		
	private String[] pointsLabelList;
	private String[] selectedPointsLabelList;
	private String[] materialsLabelList;
	private InnerListModel listModel = new InnerListModel();
	private boolean apllyTest = false; 
			
	/**
	 * The Constructor method for this class.
	 * @param parent the parent interface
	 * @param modal the modal
	 */
	public ChooseCrossSectionMaterialDialog(InternalInterfaceDiscreteCrossSection parent, boolean modal) {
		super(parent.getOwner(), modal);
		this.intFrame = parent;
		this.state = (DiscreteCrossSectionViewState) ((IViewJOGL) intFrame.getView()).getViewStateJOGL();
		this.materialPointList = intFrame.getModel().getDg().getMaterialPoints();
		this.combinable = intFrame.getCombinable();
		this.instanciables = combinable.getExistingMaterialsList();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichCrossSection", intFrame.getOwner().getLocale());
		this.selectedFacesList = ((DiscreteCrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getSelectedFacesList();
							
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
			materialsLabelList[j] = instanciables.get(j);			
		}
		
		//materialsLabelList[size2] = "Delete";
		
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		this.setSize(new Dimension(500, 400));
		this.setPreferredSize(new Dimension(500, 400));
		this.setMaximumSize(new Dimension(500, 400));
		this.setMinimumSize(new Dimension(500, 400));

		this.setResizable(false);
		this.setTitle(bundle.getString("dlgCCSMTitle"));
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(null);
		
		//points
		points = new JPanel();
		points.setLayout(null);
		points.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgCCSMPPoints"), TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		points.setBounds(10, 10, 250, 300);
		getContentPane().add(points);
		
		//pointsPanel
		pointsPanel = new JPanel();
		pointsPanel.setLayout(new GridLayout());
		pointsPanel.setBorder(BorderFactory.createTitledBorder(null, "", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		pointsPanel.setBounds(10, 20, 100, 230);
		points.add(pointsPanel);
		
		//PointsList
		pointsList = new JList(pointsLabelList);
		pointsList.setBackground(new Color(0, 0, 0));
		pointsList.setForeground(new Color(0, 255, 0));
		pointsListScrollPane = new JScrollPane();
		pointsListScrollPane.setViewportView(pointsList);

		pointsPanel.add(pointsListScrollPane);
		
		//SelectedPointsPanel
		selectedPointsPanel = new JPanel();
		selectedPointsPanel.setLayout(new GridLayout());
		selectedPointsPanel.setBorder(BorderFactory.createTitledBorder(null, "", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		selectedPointsPanel.setBounds(140, 20, 100, 230);
		points.add(selectedPointsPanel);
		
		selectedPointsList = new JList();
		selectedPointsList.setModel(listModel);
		selectedPointsList.setBackground(new Color(0, 0, 0));
		selectedPointsList.setForeground(new Color(255, 153, 0));
		selectedPointsListScrollPane = new JScrollPane();
		selectedPointsListScrollPane.setViewportView(selectedPointsList);

		selectedPointsPanel.add(selectedPointsListScrollPane);
		
		//pickPoitsButton
		pickPoitsButton = new JButton();
		pickPoitsButton.setText(bundle.getString("dlgCCSMBPP"));
		pickPoitsButton.setFont(new Font("Arial", Font.PLAIN, 11));
		points.add(pickPoitsButton);
		pickPoitsButton.setBounds(20, 260, 80, 25);
		pickPoitsButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				
			 Command commandSelection = new SelectMouseCommandJOGL(intFrame);
			 commandSelection.execute();
						
			}
		});
		
		//selectButton
		selectButton = new JButton();
		selectButton.setText(bundle.getString("dlgCCSMBtnSelect"));
		selectButton.setFont(new Font("Arial", Font.PLAIN, 11));
		points.add(selectButton);
		selectButton.setBounds(120, 260, 80, 25);
		selectButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				copyToSelectionList();			
			}
		});
		
		
		//materials
		materials = new JPanel();
		materials.setLayout(null);
		materials.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgCCSMPMaterials"), TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		materials.setBounds(270, 10, 200, 350);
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
		btnColorBody.setText(bundle.getString("dlgCFMBtbColor"));
		btnColorBody.setBounds(10, 310, 90, 25);
		btnColorBody.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				btnColorBody.setBackground(JColorChooser.showDialog(intFrame, "", btnColorBody.getBackground()));
				setVisible(true);
			}
		});
		materials.add(btnColorBody);
		
		// Material button
		materialButton = new JButton();
		materialButton.setText(bundle.getString("dlgCFMBtbCreateMaterial"));
		materialButton.setFont(new Font("Arial", Font.PLAIN, 11));
		materials.add(materialButton);
		materialButton.setBounds(100, 310, 90, 25);
		materialButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				CreateMaterialCommand mat = new CreateMaterialCommand(intFrame); 	
				mat.execute();
							
				instanciables = combinable.getExistingMaterialsList();
				int size2 = instanciables.size();
				materialsLabelList = new String[size2];
				for (int j = 0; j < size2; j++) {
					materialsLabelList[j] = instanciables.get(j);			
				}
					
				materialsList.setListData(materialsLabelList);
				materialsList.repaint();
				materialsPanel.repaint();
				
			}
		});
		
		// apply button
		applyButton = new JButton();

		applyButton.setText("APPLY");
		applyButton.setFont(new Font(bundle.getString("dlgCCSMBtnApply"), Font.PLAIN, 11));
		getContentPane().add(applyButton);
		applyButton.setBounds(20, 315, 70, 25);
		applyButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
							
				apllyTest = true;
				apply();
				clearSelectionList();
				clearSelection();
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
							
			}
		});

		// OK button
		okButton = new JButton();
		okButton.setText(bundle.getString("dlgCCSMBtnOk"));
		okButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(okButton);
		okButton.setBounds(100, 315, 70, 25);
		okButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				
				state.getMaterialPointVisualizable().setIsOn(false);
								
				if (!apllyTest) {
					apply();
				}
				clearSelection();
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				close();
			}
		});
		
	
		
		// Cancel button
		calcelButton = new JButton();
		calcelButton.setText(bundle.getString("dlgCCSMBtnCancel"));
		calcelButton.setFont(new Font("Arial", Font.PLAIN, 11));
		getContentPane().add(calcelButton);
		calcelButton.setBounds(180, 315, 70, 25);
		calcelButton.addActionListener(new ActionListener() {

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
		clearSelection();
		state.getMaterialPointVisualizable().setIsOn(false);
		((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().setClickedCommand(null);
		
	}
	
	/**
	 * This method copy the points label to the selection list.
	 */
	private void copyToSelectionList() {
		
		Object[] selectedPoints = this.pointsList.getSelectedValues();
		int size1 = selectedPoints.length;
		int size2 = selectedFacesList.size();
		
		if (size1 != 0) {
			copy();		
		}
	
		if (size2 != 0) {
			getPickPoints();
		}
	}


/**
 * Copy the selected values of the pointsList to the selectedPointsList.
 */
private void copy() {
	Object[] selectedPoints = this.pointsList.getSelectedValues();
	String[] choices = new String[selectedPoints.length];
	for (int i = 0; i < selectedPoints.length; i++) {
		choices[i] = (String) selectedPoints[i];
		selectedFacesList.add(intFrame.getModel().getDiscreteDataStructure().getFace(((String) selectedPoints[i])));
	}
	
	listModel = new InnerListModel();
	listModel.add(((InnerListModel) selectedPointsList.getModel()).getStrings());
	listModel.add(choices);

	selectedPointsList.setModel(listModel);
}

/**
 * This method gets the labels of the points selected by the mouse.
 */
private void getPickPoints() {
	 int size = selectedFacesList.size();
	 String[] choices = new String[size];
	 
	 for (int i = 0; i < (selectedFacesList.size()); i++) {
		 choices[i] = selectedFacesList.get(i).getId();				 
	 }
	 
	 listModel = new InnerListModel();
	 listModel.add(((InnerListModel) selectedPointsList.getModel()).getStrings());	
	 listModel.add(choices);
	 selectedPointsList.setModel(listModel);	
	 
}

/**
 * Cleans the selectedPointsList.
 */
private void clearSelectionList() {
	listModel = new InnerListModel();
	selectedPointsList.setModel(listModel);
	
}

/**
 * Cleans the selectedPolygonsList.
 */
private void clearSelection() {
	ClearSelectionCommand clear = new ClearSelectionCommand(intFrame);
	clear.execute();
	selectedFacesList = ((DiscreteCrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getSelectedFacesList();
}

/**
 * Changes the material.
 */
private void apply() {
selectedPointsLabelList = ((InnerListModel) selectedPointsList.getModel()).getStrings();

	int index = materialsList.getSelectedIndex();
//	if (materialsList.getSelectedValue().equals("Delete")) {
//		
//		for (int i = 0; i < selectedPointsLabelList.length; i++) {
//			materialPointList.remove(Integer.parseInt(selectedPointsLabelList[i]) - 1);
//			
//			Loop l = intFrame.getModel().getDiscreteDataStructure().getFacesList().get(Integer.parseInt(selectedPointsLabelList[i]) - 1).getLoopList().get(0);
//			for (int j = 0; j < 4; j++) {
//				//intFrame.getModel().getDiscreteDataStructure().getEdgesList().remove(l.getHalfEdgeList().get(j))
//			}
//			intFrame.getModel().getDiscreteDataStructure().getFacesList().remove(Integer.parseInt(selectedPointsLabelList[i]) - 1);
//				
//			((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
//		}
//		
//	} else {
		String materialLabel = instanciables.get(index);
		
		for (int i = 0; i < selectedPointsLabelList.length; i++) {
			MaterialPoint p = materialPointList.get(Integer.parseInt(selectedPointsLabelList[i]) - 1);
			p.setMaterial(combinable.getMaterialsMap().get(materialLabel));
			Face f = ((DiscreteCrossSectionController) ((IViewJOGL) intFrame.getView()).getControllerJOGL()).getModel().getDiscreteDataStructure().getFace(selectedPointsLabelList[i]);
			f.setValue("materialLabel", materialLabel);
		}
		state.getDiscretizationVisualizable().getColorBodyList().put(materialLabel, btnColorBody.getBackground());
		
//	}
	
}


} // end of initComponents


/**
 * A class to specialize an abstract list.
 * @author Samuel Silva Penna
 */
class InnerListModel extends AbstractListModel {

	private static final long serialVersionUID = 0L;

	private String[] strings = {};

	/**
	 * The constructor of this class.
	 * @param strings strings.
	 */
	public InnerListModel(String[] strings) {
		this.strings = strings;
	}

	/**
	 * The constructor of this class.
	 */
	public InnerListModel() {

	}

	/**
	 * @param addList addList.
	 */
	public void add(String[] addList) {
		ArrayList<String> aux = toList(addList);
		ArrayList<String> temp = toList(strings);
		for (int i = 0; i < aux.size(); i++) {
			if (!temp.contains(aux.get(i))) {
				temp.add(aux.get(i));
			}
		}
		this.strings = toArray(temp);
	}

	/**
	 * @param removeList removeList.
	 */
	public void remove(String[] removeList) {
		ArrayList<String> aux = toList(removeList);
		ArrayList<String> temp = toList(strings);
		for (int i = 0; i < aux.size(); i++) {
			String s = aux.get(i);
			for (int j = 0; j < temp.size(); j++) {
				if (temp.get(j).equals(s)) {
					temp.remove(j);
				}
			}
		}
		this.strings = toArray(temp);
	}

	/**
	 * @param temp temp.
	 * @return a list.
	 */
	public ArrayList<String> toList(String[] temp) {
		ArrayList<String> strings = new ArrayList<String>();
		for (int i = 0; i < temp.length; i++) {
			strings.add(temp[i]);
		}
		return strings;
	}

	/**
	 * @param temp temp.
	 * @return an array.
	 */
	public String[] toArray(ArrayList<String> temp) {
		String[] strings = new String[temp.size()];
		for (int i = 0; i < temp.size(); i++) {
			strings[i] = temp.get(i);
		}
		return strings;
	}

	/**
	 * @param index index.
	 * @return length.
	 */
	public Object getElementAt(int index) {
		return strings[index];
	}

	/**
	 * @return length.
	 */
	public int getSize() {
		return strings.length;
	}

	/**
	 * The method return the strings.
	 * @return the strings.
	 */
	public String[] getStrings() {
		return strings;
	}

	/**
	 * Set the strings to strings.
	 * @param strings the strings to set
	 */
	public void setStrings(String[] strings) {
		this.strings = strings;
	}

}



