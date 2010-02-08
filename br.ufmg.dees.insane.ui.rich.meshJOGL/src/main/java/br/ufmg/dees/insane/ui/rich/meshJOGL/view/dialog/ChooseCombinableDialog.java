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
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.ViewStateJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.parser.ParserGeoJOGLToMeshJOGL;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.InternalInterfaceMeshJOGL;

/**
 * This dialog allows the user to choose different materials for each face by giving it's label.
 * @author Débora Cordeiro
 * @since 2009
 */
public class ChooseCombinableDialog extends JDialog {
		
	private static final long serialVersionUID = 1L;
	private ResourceBundle bundle;
	private ResourceBundle bundle2;
	private ResourceBundle bundle3;
	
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
		this.bundle3 = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichMeshJOGL", intFrame.getOwner().getLocale());
		
		combinablesLabelList = new String[Combinable.getInstanciables().size()];
		for (int i = 0; i < combinablesLabelList.length; i++) {
			combinablesLabelList[i] = Combinable.getInstanciables().get(i);
		}
		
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
						JOptionPane.showMessageDialog(intFrame, bundle3.getString("dlgCombinableWarning"), bundle3.getString("warning"), JOptionPane.WARNING_MESSAGE);
					} else {						
							// Making a new MeshPrepModel
							HalfEdgeDataStructure meshModel = new HalfEdgeDataStructure();

							// Getting the GeoDataStructure.
							HalfEdgeDataStructure geoModel = ((IViewJOGL) intFrame.getView()).getControllerJOGL().getDataStructure();
											
							// Makes the Internal Interface Mesh
							InternalInterfaceMeshJOGL newIntFrame = new InternalInterfaceMeshJOGL();
							
							((IViewJOGL) newIntFrame.getView()).getViewStateJOGL().setLimits(((IViewJOGL) intFrame.getView()).getViewStateJOGL().getLimits());
							((IViewJOGL) newIntFrame.getView()).getViewStateJOGL().setLimitsHasChanged(true);
							
							// Getting the geoViewState and setting the mesh visualizables
							IViewJOGL geoView = ((IViewJOGL) intFrame.getView());
							IViewJOGL meshView = ((IViewJOGL) newIntFrame.getView());
							
							ViewStateJOGL geoViewState = geoView.getViewStateJOGL();
							ViewStateJOGL meshViewState = meshView.getViewStateJOGL();
							
							meshViewState.setBgcolor(geoViewState.getBgcolor());
							meshViewState.setGridColor(geoViewState.getGridColor());
							
							((IViewJOGL) newIntFrame.getView()).getDrawingAreaJOGL().setBackground(geoView.getDrawingAreaJOGL().getBackground());
							((IViewJOGL) newIntFrame.getView()).getDrawingAreaJOGL().setGridColor(geoView.getDrawingAreaJOGL().getGridColor());
							
							// setting the visualizables
							meshViewState.setVertexVisualizable(geoViewState.getVertexVisualizable());
							meshViewState.setVertexStateVisualizable(geoViewState.getVertexStateVisualizable());
							meshViewState.setEdgeVisualizable(geoViewState.getEdgeVisualizable());
							meshViewState.setEdgeStateVisualizable(geoViewState.getEdgeStateVisualizable());
							meshViewState.setFaceVisualizable(geoViewState.getFaceVisualizable());
							meshViewState.setFaceStateVisualizable(geoViewState.getFaceStateVisualizable());
							meshViewState.setGeneralVisualizable(geoViewState.getGeneralVisualizable());
							meshViewState.setAxisVisualizable(geoViewState.getAxisVisualizable());
							meshViewState.setSelectionVisualizable(geoViewState.getSelectionVisualizable());
							
							// Copying the GeoDataStructure
						 	ParserGeoJOGLToMeshJOGL parser = new ParserGeoJOGLToMeshJOGL();
							meshModel = parser.copyDataStructure(geoModel);
							
							intFrame.getOwner().addInternalFrame(newIntFrame);
							newIntFrame.setCombinable(combinable);
							// Setting the copy of GeoDataStructure to the MeshModel
							//meshModel.setDataStructure(copyDataStructure);

							// Setting another attributes
							//meshModel.setIsModified(false);
							//meshModel.setHasAttributes(false);
							//int nMdl = ModelList.getMeshModelList().size() + 1; //
							
							//meshModel.setName(geoModel.getName().replace(".geo", "") + "@M" + nMdl);
							//meshModel.setPath(geoModel.getPath());
							//meshModel.setFileParent(geoModel.getFileParent());
							meshModel.setId(geoModel.getId().replace(".geo", "") + "@M");
							
							// Setting the mesh name and path to the frame
							((InsaneInterface) intFrame.getOwner()).setMeshName(meshModel.getId());
							//frame.setPath(geoModel.getFileParent());
									
							newIntFrame.setMeshModel(meshModel);
							newIntFrame.setTitle(bundle2.getString("gIntFrameMesh") + meshModel.getId() + " - v1");
							newIntFrame.setName("v1");
							
							// setting the IViewJOGL and the ViewStateJOGL
							newIntFrame.setView(meshView);
							((IViewJOGL) newIntFrame.getView()).setViewStateJOGL(meshViewState);
												
							((InsaneInterface) intFrame.getOwner()).getStatusBar().setModuleButtons(InsaneConstants.MODULE_MESH);
							((InsaneInterface) intFrame.getOwner()).getStatusBar().addText(bundle2.getString("cmdNew_msg1") + meshModel.getId() + bundle2.getString("cmdNew_msg2"));
												
							// Clear the undo list.
							((InsaneInterface) intFrame.getOwner()).getUndoCmd().getUndoList().clear();
							((IViewJOGL) newIntFrame.getView()).getDrawingAreaJOGL().display();
											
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
