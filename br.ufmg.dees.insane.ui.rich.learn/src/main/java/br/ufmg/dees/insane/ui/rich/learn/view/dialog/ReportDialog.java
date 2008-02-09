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

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.HashMap;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.ResourceBundle;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;

import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.FrameElement;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.persistence.PersistenceAsXML;
import br.ufmg.dees.insane.ui.rich.learn.controller.LearnController;
import br.ufmg.dees.insane.ui.rich.learn.view.InternalInterfaceLearn;

/**
 * ReportDialog is a class responsible for displaying the Report Dialog.
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2008
 */	
public class ReportDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;
	private InternalInterfaceLearn parent;
	private final ResourceBundle bundle;
	private final HashMap<String, Object> elementsShowData = new HashMap<String, Object>();
	private final HashMap<String, Object> elementsHideData = new HashMap<String, Object>();
	private final HashMap<String, Object> pointsShowData = new HashMap<String, Object>();
	private final HashMap<String, Object> pointsHideData = new HashMap<String, Object>();
	
	private JPanel mainPanel = new JPanel();
	private JCheckBox constitutiveMatrixCheckBox = new JCheckBox();
	private JCheckBox derivedShapeFunctionsCheckBox = new JCheckBox();
	private JCheckBox displacementsCheckBox = new JCheckBox();
	private JCheckBox elementEquilibriumCheckBox = new JCheckBox();
	private JCheckBox elementStiffnessMatrixCheckBox = new JCheckBox();
	private JButton elementsChangeButton = new JButton();
	private JLabel elementsHideLabel = new JLabel();
	private JList elementsHideList = new JList();
	private JLabel elementsLabel = new JLabel();
	private JPanel elementsPanel = new JPanel();
	private JLabel elementsShowLabel = new JLabel();
	private JList elementsShowList = new JList();
	private JScrollPane jScrollPane1 = new JScrollPane();
	private JScrollPane jScrollPane2 = new JScrollPane();
	private JScrollPane jScrollPane3 = new JScrollPane();
	private JScrollPane jScrollPane4 = new JScrollPane();
	private JCheckBox modelEquilibriumCheckBox = new JCheckBox();
	private JLabel modelLabel = new JLabel();
	private JCheckBox modelStiffnessMatrixCheckBox = new JCheckBox();
	private JCheckBox nodalEquivalentLoadsCheckBox = new JCheckBox();
	private JCheckBox nodalLoadsCheckBox = new JCheckBox();
	private JCheckBox nodeEquationsCheckBox = new JCheckBox();
	private JButton pointsChangeButton = new JButton();
	private JLabel pointsHideLabel = new JLabel();
	private JList pointsHideList = new JList();
	private JLabel pointsLabel = new JLabel();
	private JPanel pointsPanel = new JPanel();
	private JLabel pointsShowLabel = new JLabel();
	private JList pointsShowList = new JList();
	private JPanel reportPanel = new JPanel();
	private JSeparator separator1 = new JSeparator();
	private JSeparator separator2 = new JSeparator();
	private JCheckBox shapeFunctionsCheckBox = new JCheckBox();
	private JCheckBox strainCheckBox = new JCheckBox();
	private JCheckBox stressCheckBox = new JCheckBox();
	private DefaultListModel elementsHideListModel = new DefaultListModel();
	private DefaultListModel elementsShowListModel = new DefaultListModel();
	private DefaultListModel pointsHideListModel = new DefaultListModel();
	private DefaultListModel pointsShowListModel = new DefaultListModel();
	private JPanel buttonPanel = new JPanel();
	private JButton okButton = new JButton();
	private JButton cancelButton = new JButton();
	private JCheckBox nodalTotalLoadsCheckBox = new JCheckBox();
	private JCheckBox transformationMatrixCheckBox = new JCheckBox();
	private JCheckBox localStiffnessCheckBox = new JCheckBox();

	/**
	 * The Constructor method for this class.
	 * @param parent A Internal Interface Learn.
	 */
	public ReportDialog(InternalInterfaceLearn parent) {
		this.parent = parent;
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichLearn", parent.getOwner().getLocale());
	}

	/**
	 * The method initializes the Element list.
	 */
	private void initElementsList() {
		ListIterator<Element> elementsIt = ((LearnController) parent.getView().getController()).getAssembler().getModel().getElementsList().listIterator();
		while (elementsIt.hasNext()) {
			Element element = elementsIt.next();
			elementsShowListModel.addElement(bundle.getString("uiMsgElement") + " " + element.getLabel());
			elementsShowData.put(bundle.getString("uiMsgElement") + " " + element.getLabel(), element);
		}
	}

	/**
	 * The method initializes the Points list.
	 */
	private void initPointsList() {
		ListIterator<Node> nodesIt = ((LearnController) parent.getView().getController()).getAssembler().getModel().getNodesList().listIterator();
		while (nodesIt.hasNext()) {
			Node node = nodesIt.next();
			pointsShowListModel.addElement(bundle.getString("uiMsgNode") + " " + node.getLabel());
			pointsShowData.put(bundle.getString("uiMsgNode") + " " + node.getLabel(), node);
		}
		
		Iterator<Element> elementsIt = ((LearnController) parent.getView().getController()).getAssembler().getModel().getElementsList().iterator();
		while (elementsIt.hasNext()) {
			Element element = elementsIt.next();
			Iterator<Degeneration> ipts = element.getDegenerations().iterator();
			while (ipts.hasNext()) {
				Degeneration ip = ipts.next();
				pointsShowListModel.addElement(bundle.getString("uiMsgGauss") + " " + ip.getLabel() + " \u2192 " + "Elem. " + element.getLabel());
				pointsShowData.put(bundle.getString("uiMsgGauss") + " " + ip.getLabel() + " \u2192 " + "Elem. " + element.getLabel(), ip);
			}
		}
		
		ListIterator<Vertex> pointsIt = ((LearnController) parent.getView().getController()).getPoints().listIterator();
		while (pointsIt.hasNext()) {
			Vertex point = pointsIt.next();
			pointsShowListModel.addElement(point.getId());
			pointsShowData.put(point.getId(), point);
		}
	}

	/**
	 * The method mount the elements panel.
	 */
	private void mountElementsPanel() {
		elementsPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(bundle.getString("uiElementsSettingsDialog")));
		elementsPanel.setLayout(null);

		elementsHideList.setModel(elementsHideListModel);
		jScrollPane1.setViewportView(elementsHideList);

		elementsPanel.add(jScrollPane1);
		jScrollPane1.setBounds(20, 50, 120, 160);

		elementsHideLabel.setText(bundle.getString("uiHideReport"));
		elementsPanel.add(elementsHideLabel);
		elementsHideLabel.setBounds(60, 30, 70, 14);

		elementsShowLabel.setText(bundle.getString("uiShowReport"));
		elementsPanel.add(elementsShowLabel);
		elementsShowLabel.setBounds(260, 30, 70, 14);

		elementsChangeButton.setText("\u21d4");
		elementsChangeButton.addActionListener(this);
		elementsPanel.add(elementsChangeButton);
		elementsChangeButton.setBounds(150, 110, 60, 23);

		elementsShowList.setModel(elementsShowListModel);
		jScrollPane2.setViewportView(elementsShowList);

		elementsPanel.add(jScrollPane2);
		jScrollPane2.setBounds(220, 50, 120, 160);

		mainPanel.add(elementsPanel);
		elementsPanel.setBounds(0, 0, 360, 230);
	}

	/**
	 * The method mount the points panel.
	 */
	private void mountPointsPanel() {
		pointsPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(bundle.getString("uiPointsSettingsDialog")));
		pointsPanel.setLayout(null);

		pointsHideList.setModel(pointsHideListModel);
		jScrollPane3.setViewportView(pointsHideList);

		pointsPanel.add(jScrollPane3);
		jScrollPane3.setBounds(20, 50, 120, 160);

		pointsHideLabel.setText(bundle.getString("uiHideReport"));
		pointsPanel.add(pointsHideLabel);
		pointsHideLabel.setBounds(60, 30, 70, 14);

		pointsShowLabel.setText(bundle.getString("uiShowReport"));
		pointsPanel.add(pointsShowLabel);
		pointsShowLabel.setBounds(260, 30, 80, 14);

		pointsChangeButton.setText("\u21d4");
		pointsChangeButton.addActionListener(this);
		pointsPanel.add(pointsChangeButton);
		pointsChangeButton.setBounds(150, 120, 60, 23);

		pointsShowList.setModel(pointsShowListModel);
		jScrollPane4.setViewportView(pointsShowList);

		pointsPanel.add(jScrollPane4);
		jScrollPane4.setBounds(220, 50, 120, 160);

		mainPanel.add(pointsPanel);
		pointsPanel.setBounds(0, 230, 360, 230);
	}

	/**
	 * The method mount the report panel.
	 */
	private void mountReportPanel() {
		reportPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(bundle.getString("uiReport")));
		reportPanel.setLayout(null);

		pointsLabel.setText(bundle.getString("uiPointsSettingsDialog"));
		reportPanel.add(pointsLabel);
		pointsLabel.setBounds(80, 20, 110, 14);

		nodeEquationsCheckBox.setText(bundle.getString("uiNodeEquationsReport"));
		nodeEquationsCheckBox.setSelected(true);
		reportPanel.add(nodeEquationsCheckBox);
		nodeEquationsCheckBox.setBounds(20, 40, 180, 23);

		displacementsCheckBox.setText(bundle.getString("uiDisplacementsReport"));
		displacementsCheckBox.setSelected(true);
		reportPanel.add(displacementsCheckBox);
		displacementsCheckBox.setBounds(20, 60, 180, 23);

		strainCheckBox.setText(bundle.getString("uiStrainReport"));
		strainCheckBox.setSelected(true);
		reportPanel.add(strainCheckBox);
		strainCheckBox.setBounds(20, 80, 180, 23);

		stressCheckBox.setText(bundle.getString("uiStressReport"));
		stressCheckBox.setSelected(true);
		reportPanel.add(stressCheckBox);
		stressCheckBox.setBounds(20, 100, 180, 23);
		reportPanel.add(separator1);
		separator1.setBounds(60, 370, 100, 10);

		elementsLabel.setText(bundle.getString("uiElementsSettingsDialog"));
		reportPanel.add(elementsLabel);
		elementsLabel.setBounds(80, 140, 110, 14);

		shapeFunctionsCheckBox.setText(bundle.getString("uiShapeFunctionsReport"));
		shapeFunctionsCheckBox.setSelected(true);
		reportPanel.add(shapeFunctionsCheckBox);
		shapeFunctionsCheckBox.setBounds(20, 160, 180, 23);

		derivedShapeFunctionsCheckBox.setText(bundle.getString("uiDerivedShapeFunctionsReport"));
		derivedShapeFunctionsCheckBox.setSelected(true);
		reportPanel.add(derivedShapeFunctionsCheckBox);
		derivedShapeFunctionsCheckBox.setBounds(20, 180, 180, 23);

		constitutiveMatrixCheckBox.setText(bundle.getString("uiConstitutiveReport"));
		constitutiveMatrixCheckBox.setSelected(true);
		reportPanel.add(constitutiveMatrixCheckBox);
		constitutiveMatrixCheckBox.setBounds(20, 200, 180, 23);

		nodalLoadsCheckBox.setText(bundle.getString("uiNodalLoadsReport"));
		nodalLoadsCheckBox.setSelected(true);
		reportPanel.add(nodalLoadsCheckBox);
		nodalLoadsCheckBox.setBounds(20, 220, 180, 23);

		nodalEquivalentLoadsCheckBox.setText(bundle.getString("uiEquivalentNodalLoadsReport"));
		nodalEquivalentLoadsCheckBox.setSelected(true);
		reportPanel.add(nodalEquivalentLoadsCheckBox);
		nodalEquivalentLoadsCheckBox.setBounds(20, 240, 180, 23);

		nodalTotalLoadsCheckBox.setText(bundle.getString("uiTotalNodalLoadReport"));
		nodalTotalLoadsCheckBox.setSelected(true);
		reportPanel.add(nodalTotalLoadsCheckBox);
		nodalTotalLoadsCheckBox.setBounds(20, 260, 180, 23);

		transformationMatrixCheckBox.setText(bundle.getString("uiTransformationReport"));
		transformationMatrixCheckBox.setSelected(true);
		reportPanel.add(transformationMatrixCheckBox);
		transformationMatrixCheckBox.setBounds(20, 280, 180, 23);
		
		localStiffnessCheckBox.setText(bundle.getString("uiLocalStiffnessReport"));
		localStiffnessCheckBox.setSelected(true);
		reportPanel.add(localStiffnessCheckBox);
		localStiffnessCheckBox.setBounds(20, 300, 180, 23);

		if (!(((LearnController) parent.getView().getController()).getAssembler().getModel().getElementsList().get(0) instanceof FrameElement)) {
			transformationMatrixCheckBox.setEnabled(false);
			transformationMatrixCheckBox.setSelected(false);
			localStiffnessCheckBox.setEnabled(false);
			localStiffnessCheckBox.setSelected(false);
		}
		
		elementStiffnessMatrixCheckBox.setText(bundle.getString("uiElementStiffnessReport"));
		elementStiffnessMatrixCheckBox.setSelected(true);
		reportPanel.add(elementStiffnessMatrixCheckBox);
		elementStiffnessMatrixCheckBox.setBounds(20, 320, 180, 23);

		elementEquilibriumCheckBox.setText(bundle.getString("uiElementEquilibriumReport"));
		elementEquilibriumCheckBox.setSelected(true);
		reportPanel.add(elementEquilibriumCheckBox);
		elementEquilibriumCheckBox.setBounds(20, 340, 180, 23);
		reportPanel.add(separator2);
		separator2.setBounds(60, 130, 100, 10);

		modelLabel.setText(bundle.getString("uiModelReport"));
		reportPanel.add(modelLabel);
		modelLabel.setBounds(90, 380, 100, 14);

		modelStiffnessMatrixCheckBox.setText(bundle.getString("uiModelStiffnessReport"));
		modelStiffnessMatrixCheckBox.setSelected(true);
		reportPanel.add(modelStiffnessMatrixCheckBox);
		modelStiffnessMatrixCheckBox.setBounds(20, 400, 180, 23);

		modelEquilibriumCheckBox.setText(bundle.getString("uiModelEquilibriumReport"));
		modelEquilibriumCheckBox.setSelected(true);
		reportPanel.add(modelEquilibriumCheckBox);
		modelEquilibriumCheckBox.setBounds(20, 420, 180, 23);

		mainPanel.add(reportPanel);
		reportPanel.setBounds(360, 0, 210, 460);
	}

	/**
	 * The method mount the button panel.
	 */
	private void mountButtonPanel() {
		buttonPanel.setLayout(null);

		okButton.setText(bundle.getString("btnOk"));
		okButton.addActionListener(this);
		buttonPanel.add(okButton);
		okButton.setBounds(180, 10, 90, 23);

		cancelButton.setText(bundle.getString("btnCancel"));
		cancelButton.addActionListener(this);
		buttonPanel.add(cancelButton);
		cancelButton.setBounds(280, 10, 90, 23);

		mainPanel.add(buttonPanel);
		buttonPanel.setBounds(0, 460, 570, 40);
	}
	
	/**
	 * The method that shows the dialog.
	 */
	public void showDialog() {
		mainPanel.setLayout(null);
		initElementsList();
		initPointsList();
		mountElementsPanel();
		mountPointsPanel();
		mountReportPanel();
		mountButtonPanel();

		this.add(mainPanel);
		this.setTitle(bundle.getString("uiDialogReport"));
		this.setSize(580, 535);
		this.setLocationRelativeTo(parent);
		this.setVisible(true);  
		this.setResizable(false);
		this.setModal(true);
		this.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
	}

	/** {@inheritDoc} */
	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getSource().equals(elementsChangeButton) || e.getSource().equals(pointsChangeButton)) {
			JList listHide = new JList();
			JList listShow = new JList();
			DefaultListModel listHideModel = new DefaultListModel();
			DefaultListModel listShowModel = new DefaultListModel();
			HashMap<String, Object> hideData = new HashMap<String, Object>();
			HashMap<String, Object> showData = new HashMap<String, Object>();
			if (e.getSource().equals(elementsChangeButton)) {
				listHide = elementsHideList;
				listShow = elementsShowList;
				listHideModel = elementsHideListModel;
				listShowModel = elementsShowListModel;
				hideData = elementsHideData;
				showData = elementsShowData;
			} else if (e.getSource().equals(pointsChangeButton)) {
				listHide = pointsHideList;
				listShow = pointsShowList;
				listHideModel = pointsHideListModel;
				listShowModel = pointsShowListModel;
				hideData = pointsHideData;
				showData = pointsShowData;
			}
			
			for (int i = 0; i < listShow.getSelectedValues().length; i++) {
				hideData.put("" + listShow.getSelectedValues()[i], showData.get(listShow.getSelectedValues()[i]));
				listHideModel.addElement(listShow.getSelectedValues()[i]);
			}

			for (int i = listShow.getSelectedValues().length - 1; i >= 0; i--) {
				showData.remove("" + listShow.getSelectedValues()[i]);
				listShowModel.removeElement(listShow.getSelectedValues()[i]);
			}

			for (int i = 0; i < listHide.getSelectedIndices().length; i++) {
				showData.put("" + listHideModel.getElementAt(listHide.getSelectedIndices()[i]), hideData.get(listHideModel.getElementAt(listHide.getSelectedIndices()[i])));
				listShowModel.addElement(listHideModel.getElementAt(listHide.getSelectedIndices()[i]));
			}

			for (int i = listHide.getSelectedValues().length - 1; i >= 0; i--) {
				hideData.remove(listHide.getSelectedIndices()[i]);
				listHideModel.removeElementAt(listHide.getSelectedIndices()[i]);
			}
		} else if (e.getSource().equals(okButton)) {
			JFileChooser fileChooser = new JFileChooser();
			boolean validFile = false;
			while (!validFile) {
				fileChooser.setCurrentDirectory(new File(this.parent.getView().getViewState().getPath()));
				fileChooser.setDialogTitle("Save as");
				if (fileChooser.showSaveDialog(parent) == JFileChooser.APPROVE_OPTION) {
					// Getting the file name
					String s = fileChooser.getSelectedFile().getName();
					// Getting the file extension
					String ext = new String();
					int i = s.lastIndexOf('.');
					if (i > 0 && i < s.length() - 1) {
						ext = s.substring(i + 1).toLowerCase();
					}
					// Comparing the extension
					if (ext.equals("")) {
						s = s + ".xml";
						File file = fileChooser.getSelectedFile();
						// Changing the file in case of no good extensions
						fileChooser.setSelectedFile(new File(file.getParent() + File.separator + s));
					}
					// Checks if the file exists
					if (fileChooser.getSelectedFile().exists()) {
						if (this.parent.getView().getViewState().getPath().equals(fileChooser.getSelectedFile().getPath())) {
							validFile = true;
						} else {
							int value = 10;
							value = JOptionPane.showConfirmDialog(parent, "File \"" + fileChooser.getSelectedFile().getPath() + "\" exists.\nDo you want to replace it?", "Warning", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
							if (value == JOptionPane.YES_OPTION) {
								validFile = true;
							}
						}
					} else {
						validFile = true;
					}
				} else {
					return;
				}
			}
			
			if (validFile) {
				PersistenceAsXML persistence = new PersistenceAsXML();
			    persistence.setModel(((LearnController) parent.getView().getController()).getAssembler().getModel());
			    persistence.fillFileFromModel();
			    persistence.serializeTreeIntoXMLDocument(fileChooser.getSelectedFile().toString());
//				ArrayList<Element> elementToReport = new ArrayList<Element>();
//				Iterator<Object> elmIt = elementsShowData.values().iterator();
//				while (elmIt.hasNext()) {
//					Element element = (Element) elmIt.next();
//					elementToReport.add(element);
//				}
//				
//				ArrayList<Object> pointsToReport = new ArrayList<Object>();
//				Iterator<Object> pointsIt = pointsShowData.values().iterator();
//				while (pointsIt.hasNext()) {
//					Object point = pointsIt.next();
//					pointsToReport.add(point);
//				}
//				
//				LearnPersistenceAsXML learnPersist = new LearnPersistenceAsXML();
//				learnPersist.setElementsData(((LearnController) parent.getView().getController()).getElementsData());
//				learnPersist.setElementsToReport(elementToReport);
//				learnPersist.setPointsToReport(pointsToReport);
//				learnPersist.setAssembler(((LearnController) parent.getView().getController()).getAssembler());
//				
//				learnPersist.setReportNodeEquations(nodeEquationsCheckBox.isSelected());
//				learnPersist.setReportDisplacements(displacementsCheckBox.isSelected());
//				learnPersist.setReportStrain(strainCheckBox.isSelected());
//				learnPersist.setReportStress(stressCheckBox.isSelected());
//				
//				learnPersist.setReportShapeFunctions(shapeFunctionsCheckBox.isSelected());
//				learnPersist.setReportDerivedShapeFunctions(derivedShapeFunctionsCheckBox.isSelected());
//				learnPersist.setReportConstitutiveMatrix(constitutiveMatrixCheckBox.isSelected());
//				learnPersist.setReportNodalLoads(nodalLoadsCheckBox.isSelected());
//				learnPersist.setReportEquivalentNodalLoads(nodalEquivalentLoadsCheckBox.isSelected());
//				learnPersist.setReportTotalNodalLoads(nodalTotalLoadsCheckBox.isSelected());
//				learnPersist.setReportTransformationMatrix(transformationMatrixCheckBox.isSelected());
//				learnPersist.setReportElementLocalStiffness(localStiffnessCheckBox.isSelected());
//				learnPersist.setReportElementStiffness(elementStiffnessMatrixCheckBox.isSelected());
//				learnPersist.setReportElementEquilibrium(elementEquilibriumCheckBox.isSelected());
//				
//				learnPersist.setReportModelStiffness(modelStiffnessMatrixCheckBox.isSelected());
//				learnPersist.setReportModelEquilibrium(modelEquilibriumCheckBox.isSelected());
//				
//				learnPersist.fillFileFromModel();
//				
//				learnPersist.serializeTreeIntoXMLDocument(fileChooser.getSelectedFile().toString());
				
				this.setVisible(false);
				this.dispose();
			}
		} else if (e.getSource().equals(cancelButton)) {
			this.setVisible(false);
			this.dispose();
		}
		
	}
}
