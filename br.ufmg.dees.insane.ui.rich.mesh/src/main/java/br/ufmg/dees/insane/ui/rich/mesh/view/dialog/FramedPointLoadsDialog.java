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
package br.ufmg.dees.insane.ui.rich.mesh.view.dialog;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultCellEditor;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.analysis.MeshAnalysisModel;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshLoading;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshPointLoad;
import br.ufmg.dees.insane.ui.rich.mesh.controller.MeshPrepController;
import br.ufmg.dees.insane.ui.rich.mesh.mappingLoad.MeshParserElementPontualValue;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.ui.rich.prep.view.InquiryView;
import br.ufmg.dees.insane.ui.rich.prep.view.PrepViewState;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/**
 * This class represents a dialog to set point loads at elements.
 * @author Ferreira, Reginaldo & Pitangueira, Roque
 * @since 27/10/2007
 * @version 04/02/2008
 */
public class FramedPointLoadsDialog extends JDialog implements ActionListener {

	private static final long			serialVersionUID	= 1L;
	public static final int				OK_OPTION			= 0;
	public static final int				CANCEL_OPTION		= 1;
	private int							optionButton		= CANCEL_OPTION;
	private JButton						btnOk, btnCancel, btnApply, btnClearLoads, btnCalcCoords;
	private JButton						btnAddPointLoad, btnRemovePointLoad;
	private JList						loadingList;

	private final InternalInterfaceMesh	intFrame;
	private final int					w;
	private Container					container;
	private NumberFormat				nf;
	private final ResourceBundle		bundle;
	private final MeshPrepModel			meshModel;
	private final Face					firstElem;
	private final MeshPrepController	controller;
	private final ArrayList<Face>		elementList;
	private final String				gAnalysisType;
	private int							loadingIndex		= 0;
	private int							vRef				= 1;
	private JTable						tablePointLoads;
	private DTableModel					tableModel;
	private String[]					columnName;
	private final double				length;
	private double						dist;
	private JCheckBox					chkCoords;
	private JComboBox 					cmbCoordsFontSize;
	private PrepViewState 				state;
	private ArrayList<Integer>          tableCellsEditable;
	private boolean 					isGlobalSystem;

// ****************************************************************************

	
	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceMesh
	 * @param elemList The ArrayList of faces
	 */
	public FramedPointLoadsDialog(InternalInterfaceMesh parent, ArrayList<Face> elemList) {
		this.intFrame = parent;
		this.elementList = elemList;
		this.firstElem = elementList.get(0);
		this.state = (PrepViewState) this.intFrame.getView().getViewState();
		this.length = (Double) firstElem.getValue("LENGTH");
		this.meshModel = intFrame.getController().getMeshModel();
		this.gAnalysisType = meshModel.getGlobalAnalysisModel();
		this.controller = this.intFrame.getController();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.w = 635;
		init();
		this.setDimensionComponent(this, new Dimension(w, 405));
		this.setLocationRelativeTo(intFrame.getOwner());
		this.setResizable(false);
		this.setModal(true);
		this.validate();
		this.setVisible(true);
	}

// ****************************************************************************

	/** Initializes the components of the dialog. */
	public void init() {
		nf = NumberFormat.getNumberInstance(Locale.UK);
		nf.setMaximumFractionDigits(3);
		nf.setMinimumFractionDigits(3);

		this.setTitle(bundle.getString("dlgElPtLoads_msg0") + "  /  " + bundle.getString("dlgAnalysis_msg0") + ":  " + gAnalysisType);

		MeshAnalysisModel mam = new MeshAnalysisModel(bundle);
		mam.makeAnalysis(meshModel.getGlobalAnalysisModel());
		this.tableCellsEditable = mam.getTableCellsEditable();
		
    	// Verify the system of coordinates
    	if ((gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg10")))    // Euler Space Frame
    	 || (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg11")))    // Timoshenko Space Frame
    	 || (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg26")))    // 1D Straight Line
    	 || (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg27")))    // 2D Straight Line
    	 || (gAnalysisType.equalsIgnoreCase(bundle.getString("dlgAnalysis_msg28")))) { // 3D Straight Line
    		isGlobalSystem = true;
    	  } else {
    		  isGlobalSystem = false; // Framed elements
    	  }
    	
		container = getContentPane();
		container.add(BorderLayout.NORTH, getMainPanel());
		container.add(BorderLayout.SOUTH, getPanelButtons());

		this.updateTable();
	}

// ****************************************************************************

    /**
     * Gets the main panel.
     * @return mainPanel
     */
	private JPanel getMainPanel() {
		JPanel mainPanel = new JPanel();
		mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
		this.setDimensionComponent(mainPanel, new Dimension(w, 335));

		mainPanel.add(getLoadingPanel());
		mainPanel.add(getPointLoadsPanel());
		mainPanel.add(getCoordsPanel());
		return mainPanel;
	}

// ****************************************************************************

	/** 
	 * Return the loading panel. 
	 * @return loadingPanel
	 */
	private JPanel getLoadingPanel() {
		Dimension dimLoadingPanel = new Dimension(w, 120);

		JPanel loadingPanel = new JPanel();
		loadingPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
		this.setDimensionComponent(loadingPanel, dimLoadingPanel);

		loadingPanel.add(getLoadingColumn2Panel());
		loadingPanel.add(getLoadingColumn1Panel());

		return loadingPanel;
	}

// ****************************************************************************

	/** 
	 * Return the loading column 1 panel. 
	 * @return loadingColumn1Panel
	 */
	private JPanel getLoadingColumn1Panel() {
		Dimension dimLoadingC1Panel1 = new Dimension(340, 120);

		Dimension dimLoadingC1Panel1a = new Dimension(200, 90);
		Dimension dimCombScrollPanel = new Dimension(200, 90);

		Dimension dimLoadingC1Panel1b = new Dimension(100, 90);
		Dimension dimCombButtons = new Dimension(100, 25);

		JPanel loadingColumn1Panel = new JPanel();
		loadingColumn1Panel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
		loadingColumn1Panel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgElPtLoads_msg1")));

		this.setDimensionComponent(loadingColumn1Panel, dimLoadingC1Panel1);

		// ----------------------------------------------------------------------

		JPanel loadingC1Panel1a = new JPanel();
		loadingC1Panel1a.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
		this.setDimensionComponent(loadingC1Panel1a, dimLoadingC1Panel1a);

		loadingList = new JList(updateLoadingList());
		loadingList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		loadingList.setSelectedIndex(0);
		loadingList.setVisibleRowCount(10);
		loadingList.setFixedCellHeight(20);
		loadingList.setAutoscrolls(true);
		loadingList.addListSelectionListener(new ListSelectionListener() {
			public void valueChanged(ListSelectionEvent e) {

				if (loadingList.getSelectedValues().length != 0) {
					loadingIndex = loadingList.getSelectedIndex();
					updateTable();
				}
			}
		});

		JScrollPane scrollPanel = new JScrollPane(loadingList);
		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		scrollPanel.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
		this.setDimensionComponent(scrollPanel, dimCombScrollPanel);

		loadingC1Panel1a.add(scrollPanel);

		// ----------------------------------------------------------------------

		JPanel loadingC1Panel1b = new JPanel();
		loadingC1Panel1b.setLayout(new BoxLayout(loadingC1Panel1b, BoxLayout.Y_AXIS));
		this.setDimensionComponent(loadingC1Panel1b, dimLoadingC1Panel1b);

		btnAddPointLoad = new JButton(bundle.getString("btnAdd..."));
		this.setDimensionComponent(btnAddPointLoad, dimCombButtons);
		btnAddPointLoad.addActionListener(this);

		btnRemovePointLoad = new JButton(bundle.getString("btnRemove..."));
		this.setDimensionComponent(btnRemovePointLoad, dimCombButtons);
		btnRemovePointLoad.addActionListener(this);

		loadingC1Panel1b.add(btnAddPointLoad);
		loadingC1Panel1b.add(this.includeSpace());
		loadingC1Panel1b.add(btnRemovePointLoad);

		if (meshModel.getLoadingList().isEmpty()) {
			btnAddPointLoad.setEnabled(false);
			btnRemovePointLoad.setEnabled(false);
		} else {
			btnAddPointLoad.setEnabled(true);
		}

		// ----------------------------------------------------------------------

		loadingColumn1Panel.add(loadingC1Panel1a);
		loadingColumn1Panel.add(loadingC1Panel1b);

		return loadingColumn1Panel;
	}

// ****************************************************************************

	/** 
	 * Return the loading column 2 panel. 
	 * @return loadingColumn2Panel
	 */
	private JPanel getLoadingColumn2Panel() {
		Dimension dimPanel = new Dimension(285, 120);
		Dimension dimImgPanel = new Dimension(265, 90);

		JPanel loadingColumn2Panel = new JPanel();
		loadingColumn2Panel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
		loadingColumn2Panel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgElPtLoads_msg3")));
		this.setDimensionComponent(loadingColumn2Panel, dimPanel);

		JPanel imagePanel = new JPanel();
		imagePanel.setLayout(new GridLayout(1, 1, 2, 2));
		imagePanel.setBorder(BorderFactory.createLoweredBevelBorder());
		imagePanel.setBackground(Color.BLACK);
		this.setDimensionComponent(imagePanel, dimImgPanel);
		imagePanel.add(new JLabel(new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/ElemPLoad.gif"))));

		loadingColumn2Panel.add(imagePanel);

		return loadingColumn2Panel;
	}
	
// ****************************************************************************

	/** 
	 * Returns the coordinates panel.
	 * @return panelCoordinates
	 */
	private JPanel getCoordsPanel() {	
		Dimension dimCoordsPanel = new Dimension(w, 55);
		
		JPanel panelCoordinates = new JPanel();
		panelCoordinates.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
		panelCoordinates.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgElPtLoads_msg6")));
		this.setDimensionComponent(panelCoordinates, dimCoordsPanel);
		
		chkCoords = new JCheckBox();
		this.setDimensionComponent(chkCoords, new Dimension(300, 25));
		chkCoords.setText(bundle.getString("dlgElPtLoads_msg7"));
		chkCoords.setSelected(state.getNodalLoadVisualizable().isCoordsOn());
		chkCoords.addActionListener(this);
		
		JLabel lblFontSize = new JLabel();
		lblFontSize.setText(bundle.getString("dlgVEF_msg11"));
		this.setDimensionComponent(lblFontSize, new Dimension(80, 25));
		lblFontSize.setHorizontalAlignment(SwingConstants.LEFT);
		
		cmbCoordsFontSize = new JComboBox();
		this.setDimensionComponent(cmbCoordsFontSize, new Dimension(60, 20));
		cmbCoordsFontSize.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "8", "10", "12", "14", "16", "18" }));
		cmbCoordsFontSize.setSelectedItem(this.state.getNodalLoadVisualizable().getCoordsSize() + "");
		cmbCoordsFontSize.setFont(new Font("Arial", Font.PLAIN, 11));
		cmbCoordsFontSize.setEditable(true);
		cmbCoordsFontSize.addActionListener(this);
		
		panelCoordinates.add(chkCoords);
		panelCoordinates.add(lblFontSize);
		panelCoordinates.add(cmbCoordsFontSize);
		
		return panelCoordinates;
	}

// ****************************************************************************

	/** 
	 * Return the combination panel. 
	 * @return pointLoadsPanel
	 */
	private JPanel getPointLoadsPanel() {
		Dimension dimLoadsPanel = new Dimension(w, 160);
		Dimension dimScrollPanel = new Dimension(w - 30, 130);
		Dimension dimTable = new Dimension(w - 55, 130);

		JPanel pointLoadsPanel = new JPanel();
		pointLoadsPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
		pointLoadsPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgElPtLoads_msg2")));
		this.setDimensionComponent(pointLoadsPanel, dimLoadsPanel);

		Object[][] cells = new Object[0][10];
		columnName = new String[10];
		columnName[0] = "P";
		columnName[1] = "x";
		columnName[2] = "y";
		columnName[3] = "z";
		columnName[4] = "Fx";
		columnName[5] = "Fy";
		columnName[6] = "Fz";
		columnName[7] = "Mx";
		columnName[8] = "My";
		columnName[9] = "Mz";

		tableModel = new DTableModel(0, 10);
		tableModel.setDataVector(cells, columnName);

		tablePointLoads = new JTable(tableModel);
		tablePointLoads.setVisible(true);
		tablePointLoads.setRowHeight(25);
		tablePointLoads.setRowSelectionAllowed(true);
		tablePointLoads.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
		this.setDimensionComponent(tablePointLoads, dimTable);

		tablePointLoads.getColumnModel().getColumn(0).setPreferredWidth(40);

		for (int i = 1; i <= 3; i++) {
			tablePointLoads.getColumnModel().getColumn(i).setPreferredWidth(50);
		}

		for (int i = 4; i <= 9; i++) {
			tablePointLoads.getColumnModel().getColumn(i).setPreferredWidth(65);
		}

		JScrollPane scrollPanel = new JScrollPane(tablePointLoads);
		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		scrollPanel.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
		this.setDimensionComponent(scrollPanel, dimScrollPanel);

		pointLoadsPanel.add(scrollPanel);

		return pointLoadsPanel;
	}

// ****************************************************************************

	
	/**
	 * Returns the buttons panel.
	 * @return panelButtons
	 */
	private JPanel getPanelButtons() {
		Dimension dimButtons = new Dimension(100, 25);

		JPanel panelButtons = new JPanel();
		this.setDimensionComponent(panelButtons, new Dimension(w, 35));
		panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 3));

		btnCalcCoords = new JButton(bundle.getString("btnCoords..."));
		this.setDimensionComponent(btnCalcCoords, dimButtons);
		btnCalcCoords.addActionListener(this);

		btnApply = new JButton(bundle.getString("btnApply"));
		this.setDimensionComponent(btnApply, dimButtons);
		btnApply.addActionListener(this);
		getRootPane().setDefaultButton(btnApply);

		btnClearLoads = new JButton(bundle.getString("btnClearLoads..."));
		this.setDimensionComponent(btnClearLoads, dimButtons);
		btnClearLoads.addActionListener(this);
		
		btnOk = new JButton(bundle.getString("btnOk"));
		this.setDimensionComponent(btnOk, dimButtons);
		btnOk.addActionListener(this);

		btnCancel = new JButton(bundle.getString("btnCancel"));
		this.setDimensionComponent(btnCancel, dimButtons);
		btnCancel.addActionListener(this);
		
		btnCalcCoords.setEnabled(false);
		btnClearLoads.setEnabled(false);
		btnApply.setEnabled(true);
		btnOk.setEnabled(true);

		panelButtons.add(btnCalcCoords);
		panelButtons.add(btnClearLoads);
		panelButtons.add(btnApply);
		panelButtons.add(this.includeSpace());
		panelButtons.add(btnOk);
		panelButtons.add(btnCancel);

		return panelButtons;
	}

// ****************************************************************************

    /**
     * Updates the list of the line loads.
     * @return lineLoadsName
     */
	private String[] updateLoadingList() {
		ArrayList<MeshLoading> loadingList = meshModel.getLoadingList();

		int nL = loadingList.size();
		String[] loadsName = new String[nL];

		for (int i = 0; i < nL; i++) {
			MeshLoading currentLoading = loadingList.get(i);

			int nPointLoads = 0;
			ArrayList<MeshPointLoad> mpl = currentLoading.getElmPointLoad(firstElem.getId());
			if (mpl != null) {
				nPointLoads = mpl.size();
			}
			loadsName[i] = currentLoading.getLabel() + " ( " + nPointLoads + " )";
		}

		return loadsName;
	}

// ****************************************************************************

    /** 
     * Sets the dimensions for the components.
     * @param comp the component that will be dimensioned.
     * @param dim the value of dimension.
     */
	private void setDimensionComponent(Component comp, Dimension dim) {
		comp.setSize(dim);
		comp.setPreferredSize(dim);
		comp.setMinimumSize(dim);
		comp.setMaximumSize(dim);
	}

// ****************************************************************************

    /** 
     * Returns the option_button.
     * @return option_Button
     */
	public int getOptionButton() {
		return this.optionButton;
	}

// ****************************************************************************

    /** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {

		if (e.getSource() == btnApply) {
			this.applyLoads();
		} else if (e.getSource() == btnCalcCoords) {
			this.changeLoadCoords();
		} else if (e.getSource() == btnClearLoads) {
			this.clearLoads();
		} else if (e.getSource() == btnAddPointLoad) {
			this.addPointLoad();
		} else if (e.getSource() == btnRemovePointLoad) {
			this.removePointLoad();
		} else if (e.getSource() == chkCoords) {
			state.getNodalLoadVisualizable().setCoordsOn(chkCoords.isSelected());
    		controller.composeOnlyLoads();
    		intFrame.getView().getDrawingArea().repaint();
		} else if (e.getSource() == cmbCoordsFontSize) {
			int h = Integer.parseInt((String) this.cmbCoordsFontSize.getSelectedItem());
			state.getNodalLoadVisualizable().setCoordsSize(h);
    		controller.composeOnlyLoads();
    		intFrame.getView().getDrawingArea().repaint();	     		
		} else if (e.getSource() == btnOk) {
			this.applyLoads();
			this.optionButton = OK_OPTION;
			this.setVisible(false);
			this.dispose(); 			
		} else {
			this.optionButton = CANCEL_OPTION;
			this.setVisible(false);
			this.dispose();
		}
	}

// ****************************************************************************

    /** 
     * Adds a point load to each element for the current loading. 
     */
	@SuppressWarnings("unchecked")
	private void addPointLoad() {
		dist = length / 2;
		
    	ArrayList<IPoint3d> loadCoords = new ArrayList<IPoint3d>();
        
    	for (int m = 0; m < this.elementList.size(); m++) {
        	Face elem = elementList.get(m);
        	ArrayList<Vertex> endVertex = (ArrayList<Vertex>) elem.getValue("ENDVERTEX");
        	Vertex vi = endVertex.get(0);
        	Vertex vf = endVertex.get(1);
        	
    		double[] delta = this.getDelta(vi, vf, dist);
        	IPoint3d p3d = new IPoint3d(vi.getCoords().getX() + delta[0], 
        								vi.getCoords().getY() + delta[1], 
        								vi.getCoords().getZ() + delta[2]);
        	loadCoords.add(p3d);
        }

		IPoint3d p3d = new IPoint3d(dist, 0, 0);
		
		// Updates the Table
		Object[] newLine = new Object[10];
		newLine[0] = tablePointLoads.getRowCount() + 1;
		
    	if (isGlobalSystem) {
        	newLine[1] = "" + nf.format(loadCoords.get(0).getX());
        	newLine[2] = "" + nf.format(loadCoords.get(0).getY());
        	newLine[3] = "" + nf.format(loadCoords.get(0).getZ());
    	} else {
        	newLine[1] = "" + nf.format(p3d.getX());
        	newLine[2] = "" + nf.format(p3d.getY());
        	newLine[3] = "" + nf.format(p3d.getZ());
    	}
		newLine[4] = "0.0";
		newLine[5] = "0.0";
		newLine[6] = "0.0";
		newLine[7] = "0.0";
		newLine[8] = "0.0";
		newLine[9] = "0.0";
		this.tableModel.addRow(newLine);

		TableColumnModel columnModel = tablePointLoads.getColumnModel();
		for (int i = 1; i <= 9; i++) {
			JTextField txtf = new JTextField("");
			txtf.setBackground(new Color(255, 255, 204));
			columnModel.getColumn(i).setCellEditor(new DefaultCellEditor(txtf));
		}

		// Updates the MeshModel
		DoublePointValues dpv = new DoublePointValues();
		for (int j = 0; j < 6; j++) {
			dpv.addPointValue(0.0);
		}

		MeshLoading currentLoading = meshModel.getLoadingList().get(loadingIndex);
		for (int k = 0; k < this.elementList.size(); k++) {
			Face elem = elementList.get(k);
			MeshPointLoad mpl = new MeshPointLoad();
			mpl.setLoad(dpv);
			mpl.setRelativeDistance(dist);
			
        	if (isGlobalSystem) {
        		mpl.setCoord(loadCoords.get(k));
        	} else {
        		mpl.setCoord(p3d);
        	}

			currentLoading.addPointLoad(elem.getId(), mpl);
		}

		loadingList.setListData(this.updateLoadingList());
		loadingList.repaint();
		loadingList.setSelectedIndex(loadingIndex);

		btnCalcCoords.setEnabled(true);
		btnClearLoads.setEnabled(true);
		btnOk.setEnabled(true);
	}

// ****************************************************************************

	/** 
	 * Removes the point load of the selected line table. 
	 */
	@SuppressWarnings("unchecked")
	private void removePointLoad() {
		this.closeCellEditor();

		int sel = tablePointLoads.getSelectedRow();

		if (sel >= 0) {
			MeshLoading currentLoading = meshModel.getLoadingList().get(loadingIndex);

			for (int k = 0; k < this.elementList.size(); k++) {
				Face face = elementList.get(k);
				ArrayList<MeshPointLoad> ptLoadlist = currentLoading.getElmPointLoads().get(face.getId());
				if (!ptLoadlist.isEmpty()) {
					ptLoadlist.remove(sel);
				}
			}
			meshModel.setIsModified(true);
			intFrame.setTitle("<+>  " + meshModel.getName() + " - " + intFrame.getName());
    		intFrame.setFemModel(null);
    		intFrame.updateMenuAndToolBarModel();

			tableModel.removeRow(sel);

			for (int k = 0; k < tablePointLoads.getRowCount(); k++) {
				tableModel.setValueAt(k + 1, k, 0);
			}

			if (tablePointLoads.getRowCount() < 0) {
				btnCalcCoords.setEnabled(false);
				btnClearLoads.setEnabled(false);
				btnOk.setEnabled(false);
			}

			loadingList.setListData(this.updateLoadingList());
			loadingList.repaint();
			loadingList.setSelectedIndex(loadingIndex);
		} else {
			Toolkit.getDefaultToolkit().beep();
			String msg = bundle.getString("dlgElPtLoads_msg4");
			JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
		}
		
		controller.composeOnlyLoads();
		intFrame.getView().getDrawingArea().repaint();
	}

// ****************************************************************************

	/** 
	 * Applies the loads to each loading. 
	 */
	private void applyLoads() {
		
		MeshLoading currentLoading = meshModel.getLoadingList().get(loadingIndex);

		for (int k = 0; k < this.elementList.size(); k++) {
			Face face = elementList.get(k);

			ArrayList<MeshPointLoad> ptLoadlist = currentLoading.getElmPointLoads().get(face.getId());
	    	if (!ptLoadlist.isEmpty()) {
	        	this.closeCellEditor();
				
	        	try {
					for (int i = 0; i < ptLoadlist.size(); i++) {
						MeshPointLoad mpl = ptLoadlist.get(i);

						DoublePointValues dpv = new DoublePointValues();
	    	    		for (int j = 0; j < this.tableCellsEditable.size(); j++) {
	    	    			int col = tableCellsEditable.get(j);
							double value = Double.parseDouble((String) tablePointLoads.getModel().getValueAt(i, col));
							dpv.addPointValue(value);
						}
						mpl.setLoad(dpv);
						
    					double x = Double.parseDouble((String) tablePointLoads.getModel().getValueAt(i, 1));
    					double y = Double.parseDouble((String) tablePointLoads.getModel().getValueAt(i, 2));
    					double z = Double.parseDouble((String) tablePointLoads.getModel().getValueAt(i, 3));
    					
    					mpl.setCoord(x, y, z);
					}
				} catch (Exception ex) {
					Toolkit.getDefaultToolkit().beep();
					String msg = bundle.getString("dlgAlertMsg2");
					JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
				}
				
    			// Sets the mapping loads to the MeshElementLoad.
    			this.mappingLoads(face, ptLoadlist);
	    	}
		}
		meshModel.setIsModified(true);
		intFrame.setTitle("<+>  " + meshModel.getName() + " - " + intFrame.getName());
		intFrame.setFemModel(null);
		intFrame.updateMenuAndToolBarModel();
		controller.composeOnlyLoads();
		intFrame.getView().getDrawingArea().repaint();
	}
	
 // ****************************************************************************
    
    /**
     * Mapping the loading.
     * @param face The face that represents the element
     * @param mplList The  ArrayList of MeshPointLoad
     */
    @SuppressWarnings("unchecked")
	private void mappingLoads(Face face, ArrayList<MeshPointLoad> mplList) {
    	MeshParserElementPontualValue parserPointLoadValue = new MeshParserElementPontualValue(mplList);

		MeshAnalysisModel mam = new MeshAnalysisModel(bundle);
		mam.makeAnalysis((String) face.getValue("ANALYSISMODEL"));
    	AnalysisModel anModel = mam.getAnalysisModel();
    	
    	ArrayList<Vertex> endVertex = (ArrayList<Vertex>) face.getValue("ENDVERTEX");
    	Vertex vi = endVertex.get(0);
    	Vertex vf = endVertex.get(1);

    	parserPointLoadValue.setDoflabels((StringPointValues) vi.getValue("DOF_LABELS"));
    	parserPointLoadValue.setRotation(getRotationMatrixToGlobal(vi, vf, anModel));
    	parserPointLoadValue.setTranslation(getTranslationMatrix(vi, vf, anModel));
    	parserPointLoadValue.computeGlobalValues();
    	
    	face.setValue("PTLOAD-ANGLES", this.getAngles(vi, vf, anModel));
    }	
	
//  ****************************************************************************    
	
    /**
	 * Returns the RotationMatrixToGlobal.
	 * @param v1 The vertex v1
	 * @param v2 The vertex v2
	 * @param anModel The AnalysisModel
	 * @return rt.
	 */
	public double[] getAngles(Vertex v1, Vertex v2, AnalysisModel anModel) {
		IPoint3d point1 = v1.getCoords();
		IPoint3d point2 = v2.getCoords();
		IMatrix cn = new IMatrix(2, 3);
		cn.setZero();
		cn.setElement(0, 0, point1.getX());
		cn.setElement(0, 1, point1.getY());
		cn.setElement(0, 2, point1.getZ());
		cn.setElement(1, 0, point2.getX());
		cn.setElement(1, 1, point2.getY());
		cn.setElement(1, 2, point2.getZ());

		double[] angles = anModel.getSpaceAngles(null, cn);

		return angles;
	}   
    
	/**
	 * Returns the RotationMatrixToGlobal.
	 * @param v1 The vertex v1
	 * @param v2 The vertex v2
	 * @param anModel The AnalysisModel
	 * @return rt.
	 */
	public IMatrix getRotationMatrixToGlobal(Vertex v1, Vertex v2, AnalysisModel anModel) {
		IPoint3d point1 = v1.getCoords();
		IPoint3d point2 = v2.getCoords();
		IMatrix cn = new IMatrix(2, 3);
		cn.setZero();
		cn.setElement(0, 0, point1.getX());
		cn.setElement(0, 1, point1.getY());
		cn.setElement(0, 2, point1.getZ());
		cn.setElement(1, 0, point2.getX());
		cn.setElement(1, 1, point2.getY());
		cn.setElement(1, 2, point2.getZ());
		
		IMatrix rt = anModel.getRotationMatrix(null, cn);
		
    	if (isGlobalSystem) {
    		rt.transpose();
    		rt.setIdentity();
    	} else {
    		rt.transpose();
    	}
    	
		return rt;
	}   
	
//  ****************************************************************************	
	
	/**
	 * Returns the TranslationMatrix.
	 * @param v1 The vertex v1
	 * @param v2 The vertex v2
	 * @param anModel The AnalysisModel
	 * @return t.
	 * 
	 */
	public IMatrix getTranslationMatrix(Vertex v1, Vertex v2, AnalysisModel anModel) {
		IPoint3d point1 = v1.getCoords();
		IPoint3d point2 = v2.getCoords();
		
		IMatrix cn = new IMatrix(2, 3);
		cn.setZero();
		cn.setElement(0, 0, point1.getX());
		cn.setElement(0, 1, point1.getY());
		cn.setElement(0, 2, point1.getZ());
		cn.setElement(1, 0, point2.getX());
		cn.setElement(1, 1, point2.getY());
		cn.setElement(1, 2, point2.getZ());

		IMatrix t = anModel.getTranslationMatrix(null, cn);
		
    	if (isGlobalSystem) {
    		t.setZero();
    	}
	
		return t;
	}	

// ****************************************************************************

	/** 
	 * Clears the loads of each point loads by loading. 
	 */
	private void clearLoads() {
		int value = JOptionPane.showConfirmDialog(this, bundle.getString("dlgNodalLoads_msg3"), bundle.getString("dlgNodalLoads_msg0"), JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

		if (value == JOptionPane.YES_OPTION) {
			MeshLoading currentLoading = meshModel.getLoadingList().get(loadingIndex);

			ArrayList<MeshPointLoad> pointloadList = currentLoading.getElmPointLoad(firstElem.getId());

			if (pointloadList != null) {
				this.closeCellEditor();

				for (int i = 0; i < pointloadList.size(); i++) {
					for (int j = 4; j <= 9; j++) {
						tablePointLoads.setValueAt("0.0", i, j);
					}
				}
				this.applyLoads();
			}
		}
	}

// ****************************************************************************

	/** 
	 * Updates the Point Load Table of this dialog. 
	 */
	private void updateTable() {
		if (!meshModel.getLoadingList().isEmpty()) {
			MeshLoading currentLoading = meshModel.getLoadingList().get(loadingIndex);

			ArrayList<MeshPointLoad> pointloadList = currentLoading.getElmPointLoad(firstElem.getId());
			if (pointloadList != null) {
				if (pointloadList.isEmpty()) {
					btnCalcCoords.setEnabled(false);
					btnClearLoads.setEnabled(false);
					btnApply.setEnabled(false);
					btnOk.setEnabled(false);
				} else {
					btnCalcCoords.setEnabled(true);
					btnClearLoads.setEnabled(true);
					btnApply.setEnabled(true);
					btnOk.setEnabled(true);
				}

				int npl = pointloadList.size();
				Object[][] cells = new Object[npl][10];
				
	        	for (int i = 0; i < npl; i++) {
	        		for (int j = 4; j <= 9; j++) {
	        			cells[i][j] = 0.0;
	        		}
	        	}

				for (int i = 0; i < npl; i++) {
					MeshPointLoad mpl = pointloadList.get(i);
					DoublePointValues dpv = mpl.getLoads();

					cells[i][0] = i + 1;
					cells[i][1] = "" + mpl.getCoord().getX();
					cells[i][2] = "" + mpl.getCoord().getY();
					cells[i][3] = "" + mpl.getCoord().getZ();
					
	        		int col;
	        		for (int j = 0; j < this.tableCellsEditable.size(); j++) {
	        			col = tableCellsEditable.get(j);
		        		cells[i][col] = "" + dpv.getDoublePointValue().get(j);
	        		}
				}
				tableModel = new DTableModel(npl, 10);
				tableModel.setDataVector(cells, columnName);
				tablePointLoads.setModel(tableModel);
				this.setDimensionComponent(tablePointLoads, new Dimension(w - 55, npl * 25));
				
				TableColumnModel columnModel = tablePointLoads.getColumnModel();
				for (int i = 1; i <= 9; i++) {
					JTextField txtf = new JTextField("");
					txtf.setBackground(new Color(255, 255, 204));
					columnModel.getColumn(i).setCellEditor(new DefaultCellEditor(txtf));
				}
			} else {
				btnCalcCoords.setEnabled(false);
				btnClearLoads.setEnabled(false);
				btnApply.setEnabled(false);
				btnOk.setEnabled(false);

				Object[][] cells = new Object[0][10];
				tableModel = new DTableModel(0, 10);
				tableModel.setDataVector(cells, columnName);
				tablePointLoads.setModel(tableModel);
			}
		}
	}

// ****************************************************************************

    /**
     * Returns the increments that will be added to each coordinate of a point.
     * @param vi the first vertex
     * @param vf the last vertex.
     * @param dist the relative distance where the load was positioned.
     * @return delta
     */
	private double[] getDelta(Vertex vi, Vertex vf, double dist) {

		double deltaX = vf.getCoords().getX() - vi.getCoords().getX();
		double deltaY = vf.getCoords().getY() - vi.getCoords().getY();
		double deltaZ = vf.getCoords().getZ() - vi.getCoords().getZ();

		double px = deltaX / length;
		double py = deltaY / length;
		double pz = deltaZ / length;

		double[] delta = new double[3];
		delta[0] = px * dist;
		delta[1] = py * dist;
		delta[2] = pz * dist;

		return delta;
	}

// ****************************************************************************

    /** 
     * Updates the coordinates of each point load by element.
     * @param face the face that represents the element.
     * @param dist the relative distance where the load was positioned.
     * @return p3d
     */
	@SuppressWarnings("unchecked")
	private IPoint3d updatesLoadCoordsByElement(Face face, double dist) {
    	IPoint3d p3d, pTemp;
    	double dr = 0;
    	
    	ArrayList<Vertex> endVertex = (ArrayList<Vertex>) face.getValue("ENDVERTEX");
    	Vertex vi = endVertex.get(0);
    	Vertex vf = endVertex.get(1);

    	double[] delta = this.getDelta(vi, vf, dist);

		if (vRef == 1) {
			pTemp = new IPoint3d(vi.getCoords().getX() + delta[0], 
        			 			 vi.getCoords().getY() + delta[1], 
        			 			 vi.getCoords().getZ() + delta[2]);
			
	 		double x = pTemp.getX() - vi.getCoords().getX();
			double y = pTemp.getY() - vi.getCoords().getY();
			double z = pTemp.getZ() - vi.getCoords().getZ();
			
			dr = Math.sqrt(Math.pow(x, 2) + Math.pow(y, 2) + Math.pow(z, 2));
			
		} else {
			pTemp = new IPoint3d(vf.getCoords().getX() - delta[0], 
        			 			 vf.getCoords().getY() - delta[1], 
        			 			 vf.getCoords().getZ() - delta[2]);
	 		
			double x = pTemp.getX() - vi.getCoords().getX();
			double y = pTemp.getY() - vi.getCoords().getY();
			double z = pTemp.getZ() - vi.getCoords().getZ();
			
			dr = Math.sqrt(Math.pow(x, 2) + Math.pow(y, 2) + Math.pow(z, 2));
		}

    	if (isGlobalSystem) {
    		p3d = pTemp;
    	} else {
    		p3d = new IPoint3d(dr, 0, 0);
    	}
		
    	return p3d;
	}

// ****************************************************************************

    /** 
     * Calculates and changes the coordinates of the load. 
     */
	@SuppressWarnings("unchecked")
	private void changeLoadCoords() {
		if (tablePointLoads.getSelectedRow() >= 0) {
			this.closeCellEditor();

			int currentPl = tablePointLoads.getSelectedRow();

			ReferencePointDialog dlg = new ReferencePointDialog(intFrame, this);

			dlg.setElementLenght("" + length);
			
	    	ArrayList<Vertex> endVertex = (ArrayList<Vertex>) firstElem.getValue("ENDVERTEX");
	    	Vertex vi = endVertex.get(0);
	    	Vertex vf = endVertex.get(1);

			dlg.setStartNode(InquiryView.getVertexInfo(vi, bundle));
			dlg.setEndNode(InquiryView.getVertexInfo(vf, bundle));
			dlg.setVisible(true);

			if (dlg.getOptionButton() == 0) {
				this.dist = dlg.getRelativeDistance();
				this.vRef = dlg.getReferenceNode();

				MeshLoading currentLoading = meshModel.getLoadingList().get(loadingIndex);
				for (int i = 0; i < this.elementList.size(); i++) {
					Face elem = elementList.get(i);
					ArrayList<MeshPointLoad> ptLoadlist = currentLoading.getElmPointLoads().get(elem.getId());
					MeshPointLoad mpl = ptLoadlist.get(currentPl);
					mpl.setRelativeDistance(dist);
				}

				IPoint3d p3d = updatesLoadCoordsByElement(firstElem, dist);

				// update the table and the model
				tablePointLoads.setValueAt("" + p3d.getX(), currentPl, 1);
				tablePointLoads.setValueAt("" + p3d.getY(), currentPl, 2);
				tablePointLoads.setValueAt("" + p3d.getZ(), currentPl, 3);

				this.applyLoads();
			}
		} else {
			String msg = bundle.getString("dlgElPtLoads_msg4");
			JOptionPane.showMessageDialog(null, msg, bundle.getString("dlgInfoMsg"), JOptionPane.INFORMATION_MESSAGE);
		}
	}

// ****************************************************************************

    /** 
     * Return a JLabel called space and put it between the buttons.
     * @return space
     */
	private JLabel includeSpace() {
		JLabel space = new JLabel();
		this.setDimensionComponent(space, new Dimension(10, 10));
		return space;
	}

// ****************************************************************************

	/** Closes the table cell editor. */
	private void closeCellEditor() {
		TableColumnModel columnModel = tablePointLoads.getColumnModel();
		for (int i = 4; i <= 9; i++) {
			columnModel.getColumn(i).getCellEditor().stopCellEditing();
		}
	}

// ****************************************************************************

	/**
	 * A class to represents the table model.
	 * @author Ferreira, Reginaldo
	 */
	private class DTableModel extends DefaultTableModel {

		private static final long	serialVersionUID	= 1L;

		/**
		 * The default constructor.
		 * @param nRows the number of rows
		 * @param nColumns the number of columns
		 */
		public DTableModel(int nRows, int nColumns) {
			super.setRowCount(nRows);
			super.setColumnCount(nColumns);
		}

		/** {@inheritDoc} */
		public boolean isCellEditable(int r, int c) {
			if (tableCellsEditable.contains(c)) {
				return true;
			}
			return false;

		}

	}

// ****************************************************************************
}
