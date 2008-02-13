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
package br.ufmg.dees.insane.ui.rich.postp.view.dialog;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

import br.ufmg.dees.insane.commons.view.ViewState;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.postp.PointModel;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.model.postp.StepPostp;
import br.ufmg.dees.insane.ui.rich.postp.InternalInterfacePostp;
import br.ufmg.dees.insane.util.IPoint3d;
import br.ufmg.dees.insane.xyplot.model.Axis;
import br.ufmg.dees.insane.xyplot.model.ISequence;
import br.ufmg.dees.insane.xyplot.model.XYPlot;
import br.ufmg.dees.insane.xyplot.view.InternalInterfaceXYPlot;
import br.ufmg.dees.insane.xyplot.view.XYPlotViewState;

/**
 * A dialog used to create and show sequences in a graphic.
 * @author Samuel Penna, Roque Pitangueira
 */
public class AddGraphicDialog extends JFrame {

	private static final long serialVersionUID = 1L;

	
	private ResourceBundle bundle;
	private InternalInterfacePostp intFrame;
	private XYPlotViewState xyPlotViewState;
	private PostpModel postpModel;
	private JList createdSequencesList;
	private JTextField nodeLabelField;
	private JTextField sequenceTitleField;
	private JComboBox xAxisValuesCombo;
	private JComboBox yAxisValuesCombo;
	private JButton newButton;
	private JButton addButton;
	private JButton deleteSequenceButton;
	private JButton modifySequenceButton;
	private JButton viewSequenceButton;
	private JButton clearSelectionButton;
	private JButton okButton;
	private JButton cancelButton;
	private JCheckBox onNodes;
	private JCheckBox onDegeneration;
	private JScrollPane scrollCreate;
	private JPanel createPane = new JPanel();
	private JPanel contentPane;
	private String[] keysValues;
	private String[] keysValuesDG;
	private ArrayList<Vertex> selection = new ArrayList<Vertex>();
	private ArrayList<ISequence> sequences = new ArrayList<ISequence>();
	private Axis xAxis;
	private Axis yAxis;
	
	/**
	 * The constructor of this class.
	 * @param parent The parent interface.
	 * @param vs The view state.
	 */
	public AddGraphicDialog(InternalInterfacePostp parent, ViewState vs) {
		this.intFrame = parent;
		this.xyPlotViewState = new XYPlotViewState();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPostp", intFrame.getOwner().getLocale());
		this.setTitle(bundle.getString("dlgAddGraphicTitle"));
	}

	/**
	 * Initialize the dialog.
	 */
	public void init() {
		this.setTitle(bundle.getString("dlgAddGraphicTitle") + " - " + this.intFrame.getPostpModel().getLabel());
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		// Sets up the create panel
		JPanel sPane = new JPanel();
		sPane.setLayout(new BoxLayout(sPane, BoxLayout.Y_AXIS));
		sPane.add(createPane);
		createPane.setLayout(new GridLayout(5, 2, 2, 2));
		createPane.setMaximumSize(new Dimension(400, 125));
		createPane.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder("Create Sequence"), BorderFactory.createEmptyBorder(2, 2, 2, 2)));

		createPane.add(new JLabel(bundle.getString("dlgNodeLabel")));
		nodeLabelField = new JTextField();
		nodeLabelField.setBackground(Color.WHITE);
		nodeLabelField.setForeground(Color.BLACK);
		nodeLabelField.setEditable(true);
		nodeLabelField.setEnabled(false);
		createPane.add(nodeLabelField);

		xAxisValuesCombo = new JComboBox(keysValues);
		createPane.add(new JLabel(bundle.getString("dlgXAxisValue")));
		xAxisValuesCombo.setMaximumSize(new Dimension(150, 25));
		xAxisValuesCombo.setPreferredSize(new Dimension(150, 25));
		xAxisValuesCombo.setMinimumSize(new Dimension(150, 25));
		xAxisValuesCombo.setSize(new Dimension(150, 25));
		xAxisValuesCombo.setEnabled(false);
		createPane.add(xAxisValuesCombo);

		yAxisValuesCombo = new JComboBox(keysValues);
		createPane.add(new JLabel(bundle.getString("dlgYAxisValue")));
		yAxisValuesCombo.setMaximumSize(new Dimension(150, 25));
		yAxisValuesCombo.setPreferredSize(new Dimension(150, 25));
		yAxisValuesCombo.setMinimumSize(new Dimension(150, 25));
		yAxisValuesCombo.setSize(new Dimension(150, 25));
		yAxisValuesCombo.setEnabled(false);
		createPane.add(yAxisValuesCombo);

		createPane.add(new JLabel(bundle.getString("dlgSequenceTitle")));
		sequenceTitleField = new JTextField();
		sequenceTitleField.setBackground(Color.WHITE);
		sequenceTitleField.setForeground(Color.BLACK);
		sequenceTitleField.setEditable(true);
		sequenceTitleField.setEnabled(false);
		createPane.add(sequenceTitleField);

		onNodes = new JCheckBox(bundle.getString("dlgOnNodes"));
		onNodes.setSelected(true);
		onNodes.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				xAxisValuesCombo.setModel(new DefaultComboBoxModel(keysValues));
				yAxisValuesCombo.setModel(new DefaultComboBoxModel(keysValues));
				if (onNodes.isSelected()) {
					onDegeneration.setSelected(false);
				} else {
					onDegeneration.setSelected(true);
				}
			}
		});
		createPane.add(onNodes);

		onDegeneration = new JCheckBox(bundle.getString("dlgOnDegeneration"));
		onDegeneration.setSelected(false);
		onDegeneration.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				xAxisValuesCombo.setModel(new DefaultComboBoxModel(keysValuesDG));
				yAxisValuesCombo.setModel(new DefaultComboBoxModel(keysValuesDG));
				onNodes.setSelected(false);

				if (onDegeneration.isSelected()) {
					onNodes.setSelected(false);
				} else {
					onNodes.setSelected(true);
				}

			}
		});
		createPane.add(onDegeneration);

		// setting the createdSequencesPane
		JPanel createdSequencesPane = new JPanel();
		createdSequencesPane.setSize(new Dimension(500, 500));
		createdSequencesPane.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder("Sequences List"), BorderFactory.createEmptyBorder(2, 2, 2, 2)));
		createdSequencesPane.setLayout(new BoxLayout(createdSequencesPane, BoxLayout.Y_AXIS));
		createdSequencesList = new JList();
		createdSequencesList.setBackground(Color.BLACK);
		createdSequencesList.setForeground(Color.GREEN);
		createdSequencesList.setVisibleRowCount(5);
		createdSequencesList.setFixedCellHeight(20);
		createdSequencesList.setFixedCellWidth(300);
		createdSequencesList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
		createdSequencesList.setAutoscrolls(true);
		scrollCreate = new JScrollPane(createdSequencesList);
		createdSequencesPane.add(scrollCreate);

		newButton = new JButton(bundle.getString("dlgNew"));
		addButton = new JButton(bundle.getString("dlgAdd"));
		modifySequenceButton = new JButton(bundle.getString("dlgModify"));
		deleteSequenceButton = new JButton(bundle.getString("dlgDelete"));
		viewSequenceButton = new JButton(bundle.getString("dlgViewSelection"));
		clearSelectionButton = new JButton(bundle.getString("dlgClearSelection"));
		okButton = new JButton(bundle.getString("dlgOK1"));
		cancelButton = new JButton(bundle.getString("dlgCancel1"));

		contentPane = (JPanel) this.getContentPane();

		scrollCreate.setViewportView(createdSequencesList);

		if (this.selection.size() != 0) {
			nodeLabelField.setText(null);
			nodeLabelField.setEnabled(true);
			xAxisValuesCombo.setEnabled(true);
			yAxisValuesCombo.setEnabled(true);
			sequenceTitleField.setText(null);
			sequenceTitleField.setEnabled(true);
			createPane.setEnabled(true);
			nodeLabelField.setText(this.selection.get(0).getId());
		}

		newButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				nodeLabelField.setText(null);
				nodeLabelField.setEnabled(true);
				xAxisValuesCombo.setEnabled(true);
				yAxisValuesCombo.setEnabled(true);
				sequenceTitleField.setText(null);
				sequenceTitleField.setEnabled(true);
				createPane.setEnabled(true);
			}
		});

		addButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				boolean b = createSequence();

				if (b) {
					nodeLabelField.setEnabled(false);
					xAxisValuesCombo.setEnabled(false);
					yAxisValuesCombo.setEnabled(false);
					sequenceTitleField.setEnabled(false);
					createPane.setEnabled(false);
				}

			}
		});

		modifySequenceButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				if (createdSequencesList.getSelectedValues().length == 1) {
					ISequence seq = getSequence((String) createdSequencesList.getSelectedValues()[0]);
					nodeLabelField.setText(bundle.getString("dlgNewNode"));
					sequenceTitleField.setText(seq.getLabel());

					nodeLabelField.setEnabled(true);
					xAxisValuesCombo.setEnabled(true);
					yAxisValuesCombo.setEnabled(true);
					sequenceTitleField.setEnabled(true);
					createPane.setEnabled(true);

				} else {
					modifyErrMessage();
				}

			}
		});

		deleteSequenceButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				for (int i = 0; i < createdSequencesList.getSelectedValues().length; i++) {
					removeSequence((String) createdSequencesList.getSelectedValues()[i]);
				}
				setUpSequencesLabelsList();
			}
		});

		viewSequenceButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				viewGraphic(createdSequencesList.getSelectedValues());
			}
		});

		clearSelectionButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				createdSequencesList.clearSelection();
			}
		});

		okButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				// approvedPerform();
				close();
			}
		});

		cancelButton.addActionListener(new ActionListener() {

			public void actionPerformed(ActionEvent event) {
				close();
			}
		});

		// 
		// Adding components in the contentPane
		// 
		contentPane.setLayout(null);
		addComponent(contentPane, createPane, 5, 5, 310, 175);
		addComponent(contentPane, newButton, 25, 185, 80, 25);
		addComponent(contentPane, addButton, 215, 185, 80, 25);
		addComponent(contentPane, createdSequencesPane, 320, 5, 240, 175);
		addComponent(contentPane, modifySequenceButton, 340, 185, 80, 25);
		addComponent(contentPane, deleteSequenceButton, 460, 185, 80, 25);
		addComponent(contentPane, viewSequenceButton, 580, 30, 125, 25);
		addComponent(contentPane, clearSelectionButton, 580, 60, 125, 25);
		addComponent(contentPane, okButton, 580, 185, 75, 25);
		addComponent(contentPane, cancelButton, 660, 185, 75, 25);

		this.setLocation(new Point(100, 100));
		this.setSize(new Dimension(755, 255));
		this.setResizable(false);
		this.setUpDialogValues();
		this.setAlwaysOnTop(true);
		this.setVisible(true);

	}

	/**
	 * Err message.
	 */
	public void modifyErrMessage() {
		JOptionPane.showMessageDialog(this, bundle.getString("dlgError1"), bundle.getString("dlgErrorMessage1"), JOptionPane.ERROR_MESSAGE);
	}

	/**
	 * Add Component Without a Layout Manager (Absolute Positioning).
	 * @param container The frame container.
	 * @param c The componente to be added.
	 * @param x The x positon.
	 * @param y The y position.
	 * @param width The width of the component
	 * @param height The height of the component
	 */
	private void addComponent(Container container, Component c, int x, int y, int width, int height) {
		c.setBounds(x, y, width, height);
		container.add(c);
	}

	/**
	 * The method sets up dialog values.
	 */
	private void setUpDialogValues() {
		if (xyPlotViewState.getSequencesViewList().size() != 0) {
			for (int i = 0; i < xyPlotViewState.getSequencesViewList().size(); i++) {
				// sequences.add(((SequenceViewState)xyPlotViewState.getSequencesViewList().get(i)).getLabel());
			}
		}
	}

	/**
	 * The method creates a new sequence.
	 * @return true or false.
	 */
	public boolean createSequence() {
		// try{
		StepPostp step = new StepPostp();
		PointModel pointModel;
		ArrayList<IPoint3d> pointList = new ArrayList<IPoint3d>();
		ISequence sequence = new ISequence();

		boolean pointExist = true;

//		if (((PostpViewState) intFrame.getView().getViewState()).isOnMemoryOpt()) {

			this.postpModel = this.intFrame.getPostpModel();
			for (int i = 0; i < this.postpModel.getStepList().size(); i++) {
				step = this.postpModel.getStepList().get(i);
				// on nodes list
				if (onNodes.isSelected()) {
					if ((step.getGeoPostpModelList().get(0)).getPointModel(nodeLabelField.getText()) != null) {
						pointModel = (step.getGeoPostpModelList().get(0)).getPointModel(nodeLabelField.getText());
						IPoint3d seqPoint = new IPoint3d();

						// Check if pointModel contains the respective value
						if (pointModel.getValues().containsKey(this.xAxisValuesCombo.getSelectedItem())) {
							if ((pointModel.getValue((String) this.xAxisValuesCombo.getSelectedItem())) instanceof Double) {
								seqPoint.setX((Double) pointModel.getValue((String) this.xAxisValuesCombo.getSelectedItem()));
							} else {
								seqPoint.setX(0.0);
							}
						}
						if (pointModel.getValues().containsKey(this.yAxisValuesCombo.getSelectedItem())) {
							if ((pointModel.getValue((String) this.yAxisValuesCombo.getSelectedItem())) instanceof Double) {
								seqPoint.setY((Double) pointModel.getValue((String) this.yAxisValuesCombo.getSelectedItem()));
							} else {
								seqPoint.setY(0.0);
							}
						}

						if (step.getStepValues().containsKey(this.xAxisValuesCombo.getSelectedItem())) {

							if ((step.getStepValue((String) this.xAxisValuesCombo.getSelectedItem())) instanceof Double) {
								seqPoint.setX((Double) step.getStepValue((String) this.xAxisValuesCombo.getSelectedItem()));
							} else {
								seqPoint.setX(0.0);
							}
						}
						if (step.getStepValues().containsKey(this.yAxisValuesCombo.getSelectedItem())) {

							if ((step.getStepValue((String) this.yAxisValuesCombo.getSelectedItem())) instanceof Double) {
								seqPoint.setY((Double) step.getStepValue((String) this.yAxisValuesCombo.getSelectedItem()));
							} else {
								seqPoint.setY(0.0);
							}
						}
						pointList.add(seqPoint);
					}

//				} else {
//					if ((step.getGeoPostpModelList().get(1)).getPointModel(nodeLabelField.getText()) != null) {
//						pointModel = (step.getGeoPostpModelList().get(1)).getPointModel(nodeLabelField.getText());
//						IPoint3d seqPoint = new IPoint3d();
//
//						// Check if pointModel contains the respective value
//						if (pointModel.getValues().containsKey(this.xAxisValuesCombo.getSelectedItem())) {
//							if ((pointModel.getValue((String) this.xAxisValuesCombo.getSelectedItem())) instanceof Double) {
//								seqPoint.setX((Double) pointModel.getValue((String) this.xAxisValuesCombo.getSelectedItem()));
//							} else {
//								seqPoint.setX(0.0);
//							}
//						}
//						if (pointModel.getValues().containsKey(this.yAxisValuesCombo.getSelectedItem())) {
//							if ((pointModel.getValue((String) this.yAxisValuesCombo.getSelectedItem())) instanceof Double) {
//								seqPoint.setY((Double) pointModel.getValue((String) this.yAxisValuesCombo.getSelectedItem()));
//							} else {
//								seqPoint.setY(0.0);
//							}
//						}
//
//						if (step.getStepValues().containsKey(this.xAxisValuesCombo.getSelectedItem())) {
//
//							if ((step.getStepValue((String) this.xAxisValuesCombo.getSelectedItem())) instanceof Double) {
//								seqPoint.setX((Double) step.getStepValue((String) this.xAxisValuesCombo.getSelectedItem()));
//							} else {
//								seqPoint.setX(0.0);
//							}
//						}
//						if (step.getStepValues().containsKey(this.yAxisValuesCombo.getSelectedItem())) {
//
//							if ((step.getStepValue((String) this.yAxisValuesCombo.getSelectedItem())) instanceof Double) {
//								seqPoint.setY((Double) step.getStepValue((String) this.yAxisValuesCombo.getSelectedItem()));
//							} else {
//								seqPoint.setY(0.0);
//							}
//						}
//						pointList.add(seqPoint);
//					}
//				}

			}

			if (pointList.size() == 0) {
				JOptionPane.showMessageDialog(this, bundle.getString("dlgError2"), bundle.getString("dlgErrorMessage2"), JOptionPane.ERROR_MESSAGE);
				pointExist = false;
			}

			if (pointExist) {
				Rectangle2D.Double minMax = findMinMax(pointList);

				IPoint3d inf = new IPoint3d(minMax.getMinX(), minMax.getMinY());
				IPoint3d sup = new IPoint3d(minMax.getMaxX(), minMax.getMaxY());

				sequence = new ISequence(sequenceTitleField.getText(), pointList, inf, sup);
			}

		}
		// else
		// if(((PostpViewState)intFrame.getView().getViewState()).isOnDiskOpt()){
		//
		// File file = new
		// File(((PostpViewState)intFrame.getView().getViewState()).getPath());
		// File loadFile = new
		// File(((PostpViewState)intFrame.getView().getViewState()).getPath());
		// String aux = loadFile.getName();
		// String contPath = loadFile.getParent();
		// String name = loadFile.getName();
		// String contName = loadFile.getName();
		//
		// int contFiles = 0;
		// int cont = 0;
		//
		// // boolean isValid = true;
		// PostpPersistenceAsXML p = new PostpPersistenceAsXML();
		//
		// DecimalFormat fmt = new DecimalFormat();
		// fmt.applyPattern("000");
		//
		// int indexName = Integer.parseInt(name.substring(name.indexOf("STEP-")
		// + 5, name.indexOf("STEP-") + 8));
		// cont = Integer.parseInt(name.substring(name.indexOf("STEP-") + 5,
		// name.indexOf("STEP-") + 8));
		// // int loadCont =
		// //
		// Integer.parseInt(name.substring(name.indexOf("STEP-")+5,name.indexOf("STEP-")+8));
		// this.postpModel = this.intFrame.getPostpModel();
		//
		// while(file.exists()){
		// ((PostpViewState)intFrame.getView().getViewState()).getStepLoaded().add(contPath
		// + File.separator + aux);
		// if(((PostpViewState)intFrame.getView().getViewState()).getStepGap()
		// == 1){
		// contFiles++;
		// cont++;
		// }else{
		// contFiles++;
		// cont +=
		// ((PostpViewState)intFrame.getView().getViewState()).getStepGap();
		// }
		// p.fillInsaneFromFile(file.getPath());
		//
		// step.getGeoPostpModelList().add(p.getStep().getGeoPostpModelList().get(0));
		// step.getGeoPostpModelList().add(p.getStep().getGeoPostpModelList().get(1));
		//
		// if((step.getGeoPostpModelList().get(0)).getPointModel(nodeLabelField.getText())
		// != null){
		// pointModel =
		// (step.getGeoPostpModelList().get(0)).getPointModel(nodeLabelField.getText());
		// IPoint3d seqPoint = new IPoint3d();
		//
		// if((pointModel.getValue((String)this.xAxisValuesCombo.getSelectedItem()))
		// instanceof Double){
		// seqPoint.x =
		// (Double)pointModel.getValue((String)this.xAxisValuesCombo.getSelectedItem());
		// }else{
		// JOptionPane.showMessageDialog(this, "The value must be a number!",
		// "Error Message", JOptionPane.ERROR_MESSAGE);
		// return false;
		// }
		// if((pointModel.getValue((String)this.yAxisValuesCombo.getSelectedItem()))
		// instanceof Double){
		// seqPoint.y =
		// (Double)pointModel.getValue((String)this.yAxisValuesCombo.getSelectedItem());
		// }else{
		// JOptionPane.showMessageDialog(this, "The value must be a number!",
		// "Error Message", JOptionPane.ERROR_MESSAGE);
		// return false;
		// }
		// pointList.add(seqPoint);
		// }
		// aux = contName.replaceAll(fmt.format(indexName) + "", "" +
		// fmt.format(cont));
		// file = new File(contPath + File.separator + aux);
		// }
		//
		// if(pointList.size() == 0){
		// JOptionPane.showMessageDialog(this, "The Node don't exist", "Error
		// Message", JOptionPane.ERROR_MESSAGE);
		// pointExist = false;
		// }
		//
		// if(pointExist){
		// Rectangle2D.Double minMax = findMinMax(pointList);
		//
		// IPoint3d inf = new IPoint3d(minMax.getMinX(), minMax.getMinY());
		// IPoint3d sup = new IPoint3d(minMax.getMaxX(), minMax.getMaxY());
		//
		// sequence = new ISequence(sequenceTitleField.getText(), pointList,
		// inf, sup);
		// }
		// }

		if (pointExist) {
			if (getSequence(sequence.getLabel()) == null) {
				addSequence(sequence);
				setUpSequencesLabelsList();
			} else if (getSequence(sequence.getLabel()) != null) {
				removeSequence(sequence.getLabel());
				addSequence(sequence);
				setUpSequencesLabelsList();
			}
		}
		return true;
	}

	/**
	 * Show the graphics.
	 * @param sequencesLabels The labels of the sequences.
	 */
	public void viewGraphic(Object[] sequencesLabels) {
		ArrayList<ISequence> sequencesSelection = new ArrayList<ISequence>();

		double xMin = 0.0;
		double yMin = 0.0;
		double xMax = 0.0;
		double yMax = 0.0;

		for (int i = 0; i < sequencesLabels.length; i++) {
			sequencesSelection.add(getSequence((String) sequencesLabels[i]));
		}

		if (createdSequencesList.getSelectedValues().length == 0) {
			JOptionPane.showMessageDialog(this, bundle.getString("dlgError3"), bundle.getString("dlgErrorMessage3"), JOptionPane.ERROR_MESSAGE);
		} else {
			for (int i = 0; i < sequencesSelection.size(); i++) {
				Rectangle2D.Double minMax = findMinMax((ArrayList<IPoint3d>) (sequencesSelection.get(i)).getPointsList());
				if (minMax.x <= xMin) {
					xMin = minMax.x;
				}
				if (minMax.y <= yMin) {
					yMin = minMax.y;
				}
				if (minMax.width >= xMax) {
					xMax = minMax.width;
				}
				if (minMax.height >= yMax) {
					yMax = minMax.height;
				}
			}

			// creating Axis
			IPoint3d originX = new IPoint3d(xMin, 0);
			IPoint3d endX = new IPoint3d(xMax, 0);

			Axis xx = new Axis((xAxisValuesCombo.getSelectedItem() + "").trim(), originX, endX);
			xx.setMainMark(Math.abs(xMax - xMin) / 10);
			xx.setSecondaryMark(Math.abs(xMax - xMin) / 20);

			IPoint3d originY = new IPoint3d(0, yMin);
			IPoint3d endY = new IPoint3d(0, yMax);

			Axis yy = new Axis((yAxisValuesCombo.getSelectedItem() + "").trim(), originY, endY);
			yy.setMainMark(Math.abs(yMax - yMin) / 10);
			yy.setSecondaryMark(Math.abs(xMax - xMin) / 20);

			ArrayList<Axis> axis = new ArrayList<Axis>();
			axis.add(xx);
			axis.add(yy);

			// Creating a XYPLot
			XYPlot graphicTest = new XYPlot((yAxisValuesCombo.getSelectedItem() + "  x  " + xAxisValuesCombo.getSelectedItem()).trim(), axis, sequencesSelection);

			InternalInterfaceXYPlot xyPlotIntFrame = new InternalInterfaceXYPlot();
			xyPlotIntFrame.validate();
			xyPlotIntFrame.show();
			xyPlotIntFrame.setModel(graphicTest);

			this.intFrame.getOwner().addInternalFrame(xyPlotIntFrame);
		}

	}

	/**
	 * Close the dialog.
	 */
	public void close() {
		this.dispose();
	}

	/**
	 * The action of the dialog.
	 */
	public void approvedPerform() {
		double xMin = 0.0;
		double yMin = 0.0;
		double xMax = 0.0;
		double yMax = 0.0;

		for (int i = 0; i < sequences.size(); i++) {
			Rectangle2D.Double minMax = findMinMax((ArrayList<IPoint3d>) (sequences.get(i)).getPointsList());
			if (minMax.getMinX() <= xMin) {
				xMin = minMax.getMinX();
			}
			if (minMax.getMinY() <= yMin) {
				yMin = minMax.getMinY();
			}
			if (minMax.getMaxX() >= xMax) {
				xMax = minMax.getMaxX();
			}
			if (minMax.getMaxY() >= yMax) {
				yMax = minMax.getMaxY();
			}
		}

		// creating Axis
		IPoint3d originX = new IPoint3d(xMin, 0);
		IPoint3d endX = new IPoint3d(xMax, 0);

		Axis xx = new Axis((xAxisValuesCombo.getSelectedItem() + "").trim(), originX, endX);
		xx.setMainMark(Math.abs(Math.abs(xMax) - Math.abs(xMin)) / 10);
		xx.setSecondaryMark(Math.abs(xMax - xMin) / 20);

		IPoint3d originY = new IPoint3d(0, yMin);
		IPoint3d endY = new IPoint3d(0, yMax);

		Axis yy = new Axis((yAxisValuesCombo.getSelectedItem() + "").trim(), originY, endY);
		yy.setMainMark(Math.abs(Math.abs(yMax) - Math.abs(yMin)) / 10);
		yy.setSecondaryMark(Math.abs(xMax - xMin) / 20);

		ArrayList<Axis> axis = new ArrayList<Axis>();
		axis.add(xx);
		axis.add(yy);

		// Creating a XYPLot
		XYPlot graphicTest = new XYPlot((xAxisValuesCombo.getSelectedItem() + " - " + yAxisValuesCombo.getSelectedItem()).trim(), axis, sequences);
		InternalInterfaceXYPlot xyPlotIntFrame = new InternalInterfaceXYPlot();
		xyPlotIntFrame.validate();
		xyPlotIntFrame.show();
		xyPlotIntFrame.setModel(graphicTest);
		this.intFrame.getOwner().addInternalFrame(xyPlotIntFrame);

	}

	/**
	 * Sets the sequences labels in the selection list.
	 */
	public void setUpSequencesLabelsList() {
		ArrayList<String> createdSequences = new ArrayList<String>();
		for (int i = 0; i < this.sequences.size(); i++) {
			createdSequences.add((this.sequences.get(i)).getLabel());
		}
		this.createdSequencesList.setListData(createdSequences.toArray());
		createdSequences.clear();
	}

	/**
	 * The method find the max and minimum to x and y coordinates of the draw's points.
	 * @return limits the draw's limits
	 * @param pointsList The list of points.
	 */
	public Rectangle2D.Double findMinMax(ArrayList<IPoint3d> pointsList) {

		double xMin = pointsList.get(0).getX();
		double yMin = pointsList.get(0).getY();
		double xMax = 0.0;
		double yMax = 0.0;

		for (int i = 0; i < pointsList.size(); i++) {
			if ((pointsList.get(i)).getX() <= xMin) {
				xMin = (pointsList.get(i)).getX();
			}
			if ((pointsList.get(i)).getY() <= yMin) {
				yMin = (pointsList.get(i)).getY();
			}
			if ((pointsList.get(i)).getX() >= xMax) {
				xMax = (pointsList.get(i)).getX();
			}
			if ((pointsList.get(i)).getY() >= yMax) {
				yMax = (pointsList.get(i)).getY();
			}
		}

		if (yMax == yMin) {
			yMin -= yMin / 10;
			yMax += yMax / 10;
		}
		if (xMax == xMin) {
			xMin -= xMin / 10;
			xMax += xMax / 10;
		}

		Rectangle2D.Double limits = new Rectangle2D.Double(xMin, yMin, xMax, yMax);
		return limits;

	}

	/**
	 * @param sequence The sequence to e added.
	 */
	public void addSequence(ISequence sequence) {
		this.sequences.add(sequence);
	}

	/**
	 * @param sequence The sequence to be removed.
	 */
	public void removeSequence(ISequence sequence) {
		this.sequences.remove(sequence);
	}

	/**
	 * @param seqLabel The label of the sequence to be removed.
	 */
	public void removeSequence(String seqLabel) {
		for (int i = 0; i < this.sequences.size(); i++) {
			if (seqLabel.equals((this.sequences.get(i)).getLabel())) {
				this.sequences.remove(i);
			}
		}
	}

	/**
	 * Return a sequence with an specified label.
	 * @param seqLabel The label of the sequence.
	 * @return The specified sequence.
	 */
	public ISequence getSequence(String seqLabel) {
		ISequence sequence;
		for (int i = 0; i < this.sequences.size(); i++) {
			if (seqLabel.equals((this.sequences.get(i)).getLabel())) {
				sequence = this.sequences.get(i);
				return sequence;
			}
		}
		return null;
	}

	/**
	 * The method returns the postpModel.
	 * @return the postpModel
	 */
	public PostpModel getPostpModel() {
		return postpModel;
	}

	/**
	 * Set PostpModel to postpModel.
	 * @param postpModel the postpModel to set
	 */
	public void setPostpModel(PostpModel postpModel) {
		this.postpModel = postpModel;
	}

	/**
	 * The method returns the keysValues.
	 * @return the keysValues
	 */
	public String[] getKeysValues() {
		return keysValues;
	}

	/**
	 * Set String[] to keysValues.
	 * @param keysValues the keysValues to set
	 */
	public void setKeysValues(String[] keysValues) {
		this.keysValues = keysValues;
	}

	/**
	 * The method returns the keysValuesDG.
	 * @return the keysValuesDG
	 */
	public String[] getKeysValuesDG() {
		return keysValuesDG;
	}

	/**
	 * Set String[] to keysValuesDG.
	 * @param keysValuesDG the keysValuesDG to set
	 */
	public void setKeysValuesDG(String[] keysValuesDG) {
		this.keysValuesDG = keysValuesDG;
	}

	/**
	 * The method returns the xAxis.
	 * @return the xAxis
	 */
	public Axis getXAxis() {
		return xAxis;
	}

	/**
	 * Set Axis to axis.
	 * @param axis the xAxis to set
	 */
	public void setXAxis(Axis axis) {
		xAxis = axis;
	}

	/**
	 * The method returns the yAxis.
	 * @return the yAxis
	 */
	public Axis getYAxis() {
		return yAxis;
	}

	/**
	 * Set Axis to axis.
	 * @param axis the yAxis to set
	 */
	public void setYAxis(Axis axis) {
		yAxis = axis;
	}

	/**
	 * The method returns the intFrame.
	 * @return the intFrame
	 */
	public InternalInterfacePostp getIntFrame() {
		return intFrame;
	}

	/**
	 * The method returns the xyPlotViewState.
	 * @return the xyPlotViewState
	 */
	public XYPlotViewState getXyPlotViewState() {
		return xyPlotViewState;
	}

	/**
	 * The method returns the selection.
	 * @return the selection
	 */
	public ArrayList<Vertex> getSelection() {
		return selection;
	}

	/**
	 * Set ArrayList to selection. 
	 * @param selection the selection to set
	 */
	public void setSelection(ArrayList<Vertex> selection) {
		this.selection = selection;
	}

	/**
	 * The method returns the sequences.
	 * @return the sequences
	 */
	public ArrayList<ISequence> getSequences() {
		return sequences;
	}

}
