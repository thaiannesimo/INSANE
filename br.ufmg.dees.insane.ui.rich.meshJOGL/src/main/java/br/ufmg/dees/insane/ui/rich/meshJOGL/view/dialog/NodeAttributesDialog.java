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

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableModel;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.ui.rich.meshJOGL.view.InternalInterfaceAttributes;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/**
 * This class represents a dialog to set node attributes.
 * @author Vilela, Carlos & Ferreira, Reginaldo & Pitangueira, Roque
 * @since 5 August 2009
 */
public class NodeAttributesDialog extends JDialog implements ActionListener, ChangeListener {

	private static final long		serialVersionUID	= 1L;
	public static final int			OK_OPTION			= 0;
	public static final int			CANCEL_OPTION		= 1;
	private int						optionButton		= CANCEL_OPTION;
	private JButton					btnCancel;
	private JButton					btnOk;
	private JButton					btnBend;

	private JLabel					lblMsx;
	private JLabel					lblMsy;
	private JLabel					lblMsz;
	private JLabel					lblMsrx;
	private JLabel					lblMsry;
	private JLabel					lblMsrz;

	private JLabel					lblCx;
	private JLabel					lblCy;
	private JLabel					lblCz;
	private JLabel					lblCrx;
	private JLabel					lblCry;
	private JLabel					lblCrz;

	private JLabel					lblAngleX;
	private JLabel					lblAngleY;
	private JLabel					lblAngleZ;

	private JCheckBox				restraintRdx, restraintRdy, restraintRdz;
	private JCheckBox				restraintRrx, restraintRry, restraintRrz;

	private JTextField				txtfDx;
	private JTextField				txtfDy;
	private JTextField				txtfDz;
	private JTextField				txtfRx;
	private JTextField				txtfRy;
	private JTextField				txtfRz;

	private JTextField				txtfCx;
	private JTextField				txtfCy;
	private JTextField				txtfCz;
	private JTextField				txtfCrx;
	private JTextField				txtfCry;
	private JTextField				txtfCrz;

	private JTextField				txtfMsx;
	private JTextField				txtfMsy;
	private JTextField				txtfMsz;
	private JTextField				txtfMsrx;
	private JTextField				txtfMsry;
	private JTextField				txtfMsrz;

	private JTextField				txtfKx;
	private JTextField				txtfKy;
	private JTextField				txtfKz;
	private JTextField				txtfKrx;
	private JTextField				txtfKry;
	private JTextField				txtfKrz;

	private JTextField				txtfAngleX;
	private JTextField				txtfAngleY;
	private JTextField				txtfAngleZ;

	private boolean					rdx, rdy, rdz, rrx, rry, rrz, wxx, wxy, wyy;
	private double					angX, angY, angZ;
	private double					kx, ky, kz, krx, kry, krz;
	private double					dx, dy, dz, rx, ry, rz;
	private double					msx, msy, msz, msrx, msry, msrz;
	private double					cx, cy, cz, crx, cry, crz;

	private InternalInterfaceAttributes	intFrame;
	private int						w;
	private Container				container;
	private NumberFormat			nf;
	private JTabbedPane				tabbedPane;
	private ResourceBundle			bundle;
	private Vertex					firstVertex;
	private ArrayList<Vertex>		vertexList;
	private Combinable				combinable;
	private boolean[]               enableKey;
	private TableCellRenderer		renderer;
	//private ArrayList<Integer>		selected = new ArrayList<Integer>();
	private HashMap<Integer, Boolean>	selected = new HashMap<Integer, Boolean>();

	private static Dimension		dimPanelC1			= new Dimension(20, 190);
	private static Dimension		dimPanelC2			= new Dimension(270, 190);
	private static Dimension		dimPanelImg			= new Dimension(160, 190);
	private static Dimension		dimLbl				= new Dimension(270, 20);
	private static Dimension		dimTxtf				= new Dimension(60, 20);
	private static Dimension		dimButtons			= new Dimension(100, 25);

// ****************************************************************************

	/**
	 * Default constructor.
	 * @param parent The InternalInterfaceMesh
	 * @param vertexList ArrayList of Vertex
	 */
	public NodeAttributesDialog(InternalInterfaceAttributes parent, ArrayList<Vertex> vertexList) {
		this.intFrame = parent;
		this.vertexList = vertexList;
		this.firstVertex = vertexList.get(0);
		this.combinable = intFrame.getCombinable();
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichPrep", intFrame.getOwner().getLocale());
		this.w = 520;
		init();
		this.setDimensionComponent(this, new Dimension(w, 335));
		this.setLocationRelativeTo((InsaneInterface) intFrame.getOwner());
		this.setResizable(false);
		this.setModal(true);
		this.validate();
		//this.setAlwaysOnTop(true);
		this.setVisible(true);
	}

// ****************************************************************************

	/** Initializes the components of the dialog. */
	public void init() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);
		
		nf = (DecimalFormat) NumberFormat.getNumberInstance(Locale.UK);
		nf.setMaximumFractionDigits(3);
		nf.setMinimumFractionDigits(3);
		
    	// Defining the cells that can be changed.
		StringPointValues labels = combinable.getAnalysisModelDOFLabels();
		enableKey = new boolean[6];
		
		for (int i = 0; i < labels.getSize(); i++) {
			if (labels.getPointValue(i).equals("Dx")) {
				enableKey[0] = true;
			}
			if (labels.getPointValue(i).equals("Dy")) {
				enableKey[1] = true;
			}
			if (labels.getPointValue(i).equals("Dz")) {
				enableKey[2] = true;
			}
			if (labels.getPointValue(i).equals("Rx")) {
				enableKey[3] = true;
			}
			if (labels.getPointValue(i).equals("Ry")) {
				enableKey[4] = true;
			}
			if (labels.getPointValue(i).equals("Rz")) {
				enableKey[5] = true;
			}
		}
		
		tabbedPane = new JTabbedPane();
		this.setDimensionComponent(tabbedPane, new Dimension(480, 215));
		tabbedPane.add(bundle.getString("dlgNodeAttr_msg1"), getTabRestraints());
		tabbedPane.add(bundle.getString("dlgNodeAttr_msg2"), getTabSprings());
		//tabbedPane.add(bundle.getString("dlgNodeAttr_msg3"), getTabMass());
		//tabbedPane.add(bundle.getString("dlgNodeAttr_msg4"), getTabConstraints());
		tabbedPane.add(bundle.getString("dlgNodeAttr_msg5"), getTabPreDesloc());
		//tabbedPane.add(bundle.getString("dlgNodeAttr_msg6"), getTabAngle());
		
		container = getContentPane();
		container.add(BorderLayout.NORTH, tabbedPane);
		container.add(BorderLayout.CENTER, getAnalysisPanel());
		container.add(BorderLayout.SOUTH, this.getPanelButtons());
	}
	
//  ****************************************************************************
    
    /**
     * Returns the analysis model panel.
     * @return elemAnalysisPanel
     */
    private JPanel getAnalysisPanel() {
        
    	Dimension dimAnalysisPanel  = new Dimension(w, 45);
    	Dimension dimTxtf           = new Dimension(w - 20, 20);
    	
    	JPanel elemAnalysisPanel = new JPanel();
    	elemAnalysisPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
    	elemAnalysisPanel.setBorder(BorderFactory.createTitledBorder(bundle.getString("dlgAnalysis_msg0")));
    	this.setDimensionComponent(elemAnalysisPanel, dimAnalysisPanel);

    	JLabel label = new JLabel(combinable.getAnalysisModelLabel());
  		this.setDimensionComponent(label, dimTxtf);
    
		elemAnalysisPanel.add(label);
        
	    return elemAnalysisPanel;
    } 	

// ****************************************************************************

	/** 
	 * Return the tab Restraints. 
	 * @return panelRestraints
	 */
	private JPanel getTabRestraints() {
		JPanel panelRestraints = new JPanel();
		panelRestraints.setLayout(new BoxLayout(panelRestraints, BoxLayout.X_AXIS));
		this.setDimensionComponent(panelRestraints, new Dimension(w, 190));

		ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodeAtt-01.gif"));
		panelRestraints.add(getImagePanel(img));
		
		JPanel panelC1 = new JPanel();
		this.setDimensionComponent(panelC1, dimPanelC1);
		
		JPanel panelC2 = new JPanel();
		this.setDimensionComponent(panelC2, dimPanelC2);

		Dimension dimScrollPanel = new Dimension(270, 200);
		Dimension dimTable = new Dimension(260, 180);

		Object[][] tabLines = new Object[combinable.getAnalysisModelDOFLabels().getSize()][2];
		for (int i = 0; i < tabLines.length; i++) {
			tabLines[i][1] = new Boolean(false);
			selected.put(i, false);
		}
		
		String[] columnName = new String[2];
		columnName[0] = "Restraint";
		columnName[1] = "Value";
		
		TableModel tblModel = new AttributesTableModel(tabLines, columnName);

		JTable table;
		table = new JTable(tblModel);
		table.setVisible(true);
		table.setRowHeight(20);
		table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		table.setAutoCreateColumnsFromModel(true);
		table.setShowGrid(true);
		table.setColumnSelectionAllowed(true);
		table.setRowSelectionAllowed(true);
		table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
		table.setBackground(Color.black);
		table.setForeground(Color.green);
		table.setSelectionBackground(Color.green);
		table.setSelectionForeground(Color.black);
		this.setDimensionComponent(table, dimTable);
		
		TableCellRenderer rendererRestraints = new TableCellRenderer() {
			
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
				Component comp = null;
				
				if (column == 1) {
					
					if (value instanceof String) {
						if (value.equals("false")) {
							selected.put(row, false);
						} else if (value.equals("true")) {
							selected.put(row, true);
						}
					}
					
					if (isSelected && !selected.get(row)) {
						selected.put(row, true);
					} else if (isSelected && selected.get(row)) {
						selected.put(row, false);
					}
					
					JCheckBox checkBox = new JCheckBox();
					checkBox.setBackground(Color.black);
					checkBox.setForeground(Color.green);
					
					if (selected.get(row)) {
						checkBox.setSelected(true);
						checkBox.setText("     RESTRICTED");
					} else {
						checkBox.setSelected(false);
						checkBox.setText("     FREE");
					}
					
					comp = checkBox;
				} else {
					JLabel label = new JLabel();
					label.setText(value.toString());
					label.setBackground(Color.black);
					label.setForeground(Color.green);
					label.setFocusable(false);
					
					comp = label;
				}
				
				
				return comp;
			}
		};
		
		for (int i = 0; i < combinable.getAnalysisModelDOFLabels().getSize(); i++) {
			table.setDefaultRenderer(table.getColumnClass(1), rendererRestraints);
			table.setValueAt(combinable.getAnalysisModelDOFLabels().getPointValue(i), i, 0);
			if (combinable.getAnalysisModelDOFLabels().getBooleanPointValue(i)) {
				tblModel.setValueAt(new Boolean(true), i, 1);
			}
		}

		JScrollPane scrollPanel = new JScrollPane(table);
		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		this.setDimensionComponent(scrollPanel, dimScrollPanel);

		panelC2.add(scrollPanel);
		panelRestraints.add(panelC1);
		panelRestraints.add(panelC2);

		return panelRestraints;
	}

// ****************************************************************************

	/** 
	 * Return the tab Springs. 
	 * @return panelSprings
	 */
	private JPanel getTabSprings() {
		JPanel panelSprings = new JPanel();
		panelSprings.setLayout(new BoxLayout(panelSprings, BoxLayout.X_AXIS));
		this.setDimensionComponent(panelSprings, new Dimension(w, 190));

		ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodeSpring.gif"));
		panelSprings.add(getImagePanel(img));
		
		JPanel panelC1 = new JPanel();
		this.setDimensionComponent(panelC1, dimPanelC1);

		JPanel panelC2 = new JPanel();
		this.setDimensionComponent(panelC2, dimPanelC2);
		
		Dimension dimScrollPanel = new Dimension(270, 200);
		Dimension dimTable = new Dimension(260, 180);

		Object[][] tabLines = new Object[combinable.getAnalysisModelDOFLabels().getSize()][2];
		for (int i = 0; i < tabLines.length; i++) {
			tabLines[i][1] = new Boolean(false);
		}

		String[] columnName = new String[2];
		columnName[0] = "Spring Direction";
		columnName[1] = "Value";
		
		TableModel tblModel = new AttributesTableModel(tabLines, columnName);

		JTable table;
		table = new JTable(tblModel);
		table.setVisible(true);
		table.setRowHeight(20);
		table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		table.setAutoCreateColumnsFromModel(true);
		table.setShowGrid(true);
		table.setColumnSelectionAllowed(true);
		table.setRowSelectionAllowed(true);
		table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
		table.setBackground(Color.black);
		table.setForeground(Color.green);
		table.setSelectionBackground(Color.green);
		table.setSelectionForeground(Color.black);
		this.setDimensionComponent(table, dimTable);
		
		for (int i = 0; i < combinable.getAnalysisModelDOFLabels().getSize(); i++) {
			table.setValueAt(combinable.getAnalysisModelDOFLabels().getPointValue(i), i, 0);
			table.setValueAt(combinable.getAnalysisModelDOFLabels().getDoublePointValue(i), i, 1);
		}

		JScrollPane scrollPanel = new JScrollPane(table);
		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		this.setDimensionComponent(scrollPanel, dimScrollPanel);

		panelC2.add(scrollPanel);
		panelSprings.add(panelC1);
		panelSprings.add(panelC2);

		return panelSprings;
	}

// ****************************************************************************

	/** 
	 * Return the tab PreDesloc. 
	 * @return panelPreDesloc
	 */
	private JPanel getTabPreDesloc() {

		JPanel panelPreDesloc = new JPanel();
		panelPreDesloc.setLayout(new BoxLayout(panelPreDesloc, BoxLayout.X_AXIS));
		this.setDimensionComponent(panelPreDesloc, new Dimension(w, 195));

		ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodePreDisplac.gif"));
		panelPreDesloc.add(getImagePanel(img));
		
		JPanel panelC1 = new JPanel();
		this.setDimensionComponent(panelC1, dimPanelC1);

		JPanel panelC2 = new JPanel();
		this.setDimensionComponent(panelC2, dimPanelC2);

		Dimension dimScrollPanel = new Dimension(270, 200);
		Dimension dimTable = new Dimension(260, 180);

		Object[][] tabLines = new Object[combinable.getAnalysisModelDOFLabels().getSize()][2];
		for (int i = 0; i < tabLines.length; i++) {
			tabLines[i][1] = new Boolean(false);
		}

		String[] columnName = new String[2];
		columnName[0] = "PreDesloc Direction";
		columnName[1] = "Value";
		
		TableModel tblModel = new AttributesTableModel(tabLines, columnName);

		JTable table;
		table = new JTable(tblModel);
		table.setVisible(true);
		table.setRowHeight(20);
		table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		table.setAutoCreateColumnsFromModel(true);
		table.setShowGrid(true);
		table.setColumnSelectionAllowed(true);
		table.setRowSelectionAllowed(true);
		table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
		table.setBackground(Color.black);
		table.setForeground(Color.green);
		table.setSelectionBackground(Color.green);
		table.setSelectionForeground(Color.black);
		this.setDimensionComponent(table, dimTable);
		
		for (int i = 0; i < combinable.getAnalysisModelDOFLabels().getSize(); i++) {
			table.setValueAt(combinable.getAnalysisModelDOFLabels().getPointValue(i), i, 0);
			table.setValueAt(combinable.getAnalysisModelDOFLabels().getDoublePointValue(i), i, 1);
		}

		JScrollPane scrollPanel = new JScrollPane(table);
		scrollPanel.setBorder(BorderFactory.createLoweredBevelBorder());
		this.setDimensionComponent(scrollPanel, dimScrollPanel);

		panelC2.add(scrollPanel);
		panelPreDesloc.add(panelC1);
		panelPreDesloc.add(panelC2);

		return panelPreDesloc;
	}

// ****************************************************************************

	/** 
	 * Return the tab Massa. 
	 * @return panelMass
	 */
	private JPanel getTabMass() {
		JPanel panelMass = new JPanel();
		panelMass.setLayout(new BoxLayout(panelMass, BoxLayout.X_AXIS));
		this.setDimensionComponent(panelMass, new Dimension(w, 195));

		lblMsx = new JLabel(bundle.getString("dlgNodeAttr_msg25"));
		this.setDimensionComponent(lblMsx, dimLbl);

		txtfMsx = new JTextField("0.000");
		this.setDimensionComponent(txtfMsx, dimTxtf);

		lblMsy = new JLabel(bundle.getString("dlgNodeAttr_msg26"));
		this.setDimensionComponent(lblMsy, dimLbl);

		txtfMsy = new JTextField("0.000");
		this.setDimensionComponent(txtfMsy, dimTxtf);

		lblMsz = new JLabel(bundle.getString("dlgNodeAttr_msg27"));
		this.setDimensionComponent(lblMsz, dimLbl);

		txtfMsz = new JTextField("0.000");
		this.setDimensionComponent(txtfMsz, dimTxtf);

		lblMsrx = new JLabel(bundle.getString("dlgNodeAttr_msg28"));
		this.setDimensionComponent(lblMsrx, dimLbl);

		txtfMsrx = new JTextField("0.000");
		this.setDimensionComponent(txtfMsrx, dimTxtf);

		lblMsry = new JLabel(bundle.getString("dlgNodeAttr_msg29"));
		this.setDimensionComponent(lblMsry, dimLbl);

		txtfMsry = new JTextField("0.000");
		this.setDimensionComponent(txtfMsry, dimTxtf);

		lblMsrz = new JLabel(bundle.getString("dlgNodeAttr_msg30"));
		this.setDimensionComponent(lblMsrz, dimLbl);

		txtfMsrz = new JTextField("0.000");
		this.setDimensionComponent(txtfMsrz, dimTxtf);

		FlowLayout flow1;
		flow1 = new FlowLayout();
		flow1.setAlignment(FlowLayout.LEFT);
		flow1.setHgap(10);
		flow1.setVgap(10);

		JPanel panelC1 = new JPanel();
		this.setDimensionComponent(panelC1, dimPanelC1);
		panelC1.setLayout(flow1);
		panelC1.add(lblMsx);
		panelC1.add(lblMsy);
		panelC1.add(lblMsz);
		panelC1.add(lblMsrx);
		panelC1.add(lblMsry);
		panelC1.add(lblMsrz);

		JPanel panelC2 = new JPanel();
		this.setDimensionComponent(panelC2, dimPanelC2);
		panelC2.setLayout(flow1);
		panelC2.add(txtfMsx);
		panelC2.add(txtfMsy);
		panelC2.add(txtfMsz);
		panelC2.add(txtfMsrx);
		panelC2.add(txtfMsry);
		panelC2.add(txtfMsrz);

		ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		panelMass.add(getImagePanel(img));
		panelMass.add(panelC1);
		panelMass.add(panelC2);

		return panelMass;
	}

// ****************************************************************************

	/** 
	 * Return the tab Constraints. 
	 * @return panelConstraints
	 */
	private JPanel getTabConstraints() {
		JPanel panelConstraints = new JPanel();
		panelConstraints.setLayout(new BoxLayout(panelConstraints, BoxLayout.X_AXIS));
		this.setDimensionComponent(panelConstraints, new Dimension(w, 195));

		lblCx = new JLabel(bundle.getString("dlgNodeAttr_msg31"));
		this.setDimensionComponent(lblCx, dimLbl);

		txtfCx = new JTextField("0.000");
		this.setDimensionComponent(txtfCx, dimTxtf);

		lblCy = new JLabel(bundle.getString("dlgNodeAttr_msg32"));
		this.setDimensionComponent(lblCy, dimLbl);

		txtfCy = new JTextField("0.000");
		this.setDimensionComponent(txtfCy, dimTxtf);

		lblCz = new JLabel(bundle.getString("dlgNodeAttr_msg33"));
		this.setDimensionComponent(lblCz, dimLbl);

		txtfCz = new JTextField("0.000");
		this.setDimensionComponent(txtfCz, dimTxtf);

		lblCrx = new JLabel(bundle.getString("dlgNodeAttr_msg34"));
		this.setDimensionComponent(lblCrx, dimLbl);

		txtfCrx = new JTextField("0.000");
		this.setDimensionComponent(txtfCrx, dimTxtf);

		lblCry = new JLabel(bundle.getString("dlgNodeAttr_msg35"));
		this.setDimensionComponent(lblCry, dimLbl);

		txtfCry = new JTextField("0.000");
		this.setDimensionComponent(txtfCry, dimTxtf);

		lblCrz = new JLabel(bundle.getString("dlgNodeAttr_msg36"));
		this.setDimensionComponent(lblCrz, dimLbl);

		txtfCrz = new JTextField("0.000");
		this.setDimensionComponent(txtfCrz, dimTxtf);

		FlowLayout flow1;
		flow1 = new FlowLayout();
		flow1.setAlignment(FlowLayout.LEFT);
		flow1.setHgap(10);
		flow1.setVgap(10);

		JPanel panelC1 = new JPanel();
		this.setDimensionComponent(panelC1, dimPanelC1);
		panelC1.setLayout(flow1);
		panelC1.add(lblCx);
		panelC1.add(lblCy);
		panelC1.add(lblCz);
		panelC1.add(lblCrx);
		panelC1.add(lblCry);
		panelC1.add(lblCrz);

		JPanel panelC2 = new JPanel();
		this.setDimensionComponent(panelC2, dimPanelC2);
		panelC2.setLayout(flow1);
		panelC2.add(txtfCx);
		panelC2.add(txtfCy);
		panelC2.add(txtfCz);
		panelC2.add(txtfCrx);
		panelC2.add(txtfCry);
		panelC2.add(txtfCrz);

		ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		panelConstraints.add(getImagePanel(img));
		panelConstraints.add(panelC1);
		panelConstraints.add(panelC2);

		return panelConstraints;
	}

// ****************************************************************************

	/** 
	 * Return the tab Angle. 
	 * @return panelAngle
	 */
	private JPanel getTabAngle() {
		JPanel panelAngle = new JPanel();
		panelAngle.setLayout(new BoxLayout(panelAngle, BoxLayout.X_AXIS));
		this.setDimensionComponent(panelAngle, new Dimension(w, 195));

		lblAngleX = new JLabel(bundle.getString("dlgNodeAttr_msg37"));
		this.setDimensionComponent(lblAngleX, dimLbl);

		txtfAngleX = new JTextField("0.000");
		this.setDimensionComponent(txtfAngleX, dimTxtf);

		lblAngleY = new JLabel(bundle.getString("dlgNodeAttr_msg38"));
		this.setDimensionComponent(lblAngleY, dimLbl);

		txtfAngleY = new JTextField("0.000");
		this.setDimensionComponent(txtfAngleY, dimTxtf);

		lblAngleZ = new JLabel(bundle.getString("dlgNodeAttr_msg39"));
		this.setDimensionComponent(lblAngleZ, dimLbl);

		txtfAngleZ = new JTextField("0.000");
		this.setDimensionComponent(txtfAngleZ, dimTxtf);

		FlowLayout flow1;
		flow1 = new FlowLayout();
		flow1.setAlignment(FlowLayout.LEFT);
		flow1.setHgap(10);
		flow1.setVgap(10);

		JPanel panelC1 = new JPanel();
		this.setDimensionComponent(panelC1, dimPanelC1);
		panelC1.setLayout(flow1);
		panelC1.add(lblAngleX);
		panelC1.add(lblAngleY);
		panelC1.add(lblAngleZ);

		JPanel panelC2 = new JPanel();
		this.setDimensionComponent(panelC2, dimPanelC2);
		panelC2.setLayout(flow1);
		panelC2.add(txtfAngleX);
		panelC2.add(txtfAngleY);
		panelC2.add(txtfAngleZ);

		ImageIcon img = new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/NodeAngle64.gif"));
		panelAngle.add(getImagePanel(img));
		panelAngle.add(panelC1);
		panelAngle.add(panelC2);

		return panelAngle;
	}

// ****************************************************************************

	/** 
	 * Returns a panel with a image.
	 * @param img The ImageIcon
	 * @return panelImage
	 */
	private JPanel getImagePanel(ImageIcon img) {
		JPanel panelImage = new JPanel();
		this.setDimensionComponent(panelImage, dimPanelImg);
		panelImage.setBorder(BorderFactory.createLoweredBevelBorder());
		panelImage.setLayout(new GridLayout(1, 1, 2, 2));
		panelImage.add(new JLabel(img));

		return panelImage;
	}

// ****************************************************************************

	/**
	 * Returns the panel buttons.
	 * @return panelButtons
	 */
	private JPanel getPanelButtons() {
		btnOk = new JButton(bundle.getString("btnOk"));
		this.setDimensionComponent(btnOk, dimButtons);
		btnOk.addActionListener(this);
		getRootPane().setDefaultButton(btnOk);

		btnCancel = new JButton(bundle.getString("btnCancel"));
		this.setDimensionComponent(btnCancel, dimButtons);
		btnCancel.addActionListener(this);

		JPanel panelButtons = new JPanel();
		this.setDimensionComponent(panelButtons, new Dimension(w, 35));
		panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 25, 3));

		panelButtons.add(btnOk);
		panelButtons.add(btnCancel);

		return panelButtons;
	}

// ****************************************************************************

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

// ****************************************************************************

	/** 
	 * Returns the option_button. 
	 * @return optionButton
	 */
	public int getOptionButton() {
		return this.optionButton;
	}

// ****************************************************************************

	/** {@inheritDoc} */
	public void actionPerformed(ActionEvent e) {

		if (e.getSource() == btnOk) {
			try {
				rdx = restraintRdx.isSelected();
				rdy = restraintRdy.isSelected();
				rdz = restraintRdz.isSelected();
				rrx = restraintRrx.isSelected();
				rry = restraintRry.isSelected();
				rrz = restraintRrz.isSelected();
				
				// Verifying the plates and changing the attributes
				if ((combinable.getAnalysisModelLabel().equals("ReissnerMindlinPlate")) 
				 || (combinable.getAnalysisModelLabel().equals("KirchhoffPlate"))) {
					rrx = restraintRry.isSelected();
					rry = restraintRrx.isSelected();
				}

				angX = Double.valueOf(this.txtfAngleX.getText());
				angY = Double.valueOf(this.txtfAngleY.getText());
				angZ = Double.valueOf(this.txtfAngleZ.getText());

				kx = Double.valueOf(this.txtfKx.getText());
				ky = Double.valueOf(this.txtfKy.getText());
				kz = Double.valueOf(this.txtfKz.getText());
				krx = Double.valueOf(this.txtfKrx.getText());
				kry = Double.valueOf(this.txtfKry.getText());
				krz = Double.valueOf(this.txtfKrz.getText());

				dx = Double.valueOf(this.txtfDx.getText());
				dy = Double.valueOf(this.txtfDy.getText());
				dz = Double.valueOf(this.txtfDz.getText());
				rx = Double.valueOf(this.txtfRx.getText());
				ry = Double.valueOf(this.txtfRy.getText());
				rz = Double.valueOf(this.txtfRz.getText());

				msx = Double.valueOf(this.txtfMsx.getText());
				msy = Double.valueOf(this.txtfMsy.getText());
				msz = Double.valueOf(this.txtfMsz.getText());
				msrx = Double.valueOf(this.txtfMsrx.getText());
				msry = Double.valueOf(this.txtfMsry.getText());
				msrz = Double.valueOf(this.txtfMsrz.getText());

				cx = Double.valueOf(this.txtfCx.getText());
				cy = Double.valueOf(this.txtfCy.getText());
				cz = Double.valueOf(this.txtfCz.getText());
				crx = Double.valueOf(this.txtfCrx.getText());
				cry = Double.valueOf(this.txtfCry.getText());
				crz = Double.valueOf(this.txtfCrz.getText());

	    		//intFrame.setFemModel(null);
	    		//intFrame.updateMenuAndToolBarModel();
	
				this.optionButton = OK_OPTION;
				this.setVisible(false);
			} catch (Exception ex) {
				Toolkit.getDefaultToolkit().beep();
				String msg = bundle.getString("dlgAlertMsg2");
				JOptionPane.showMessageDialog(this, msg, bundle.getString("dlgAlertMsg1"), JOptionPane.INFORMATION_MESSAGE);
				this.setVisible(true);
			}
		} else if (e.getSource() == btnBend) {
			
			//PlateBendDialog dlgBend = new PlateBendDialog(intFrame, null);
			
//			dlgBend.getRestraintWxx().setSelected(wxx);
//			dlgBend.getRestraintWxy().setSelected(wxy);
//			dlgBend.getRestraintWyy().setSelected(wyy);
//			dlgBend.setVisible(true);
//			
//			if (dlgBend.getOptionButton() == 0) {
//				this.wxx = dlgBend.isBendWxx();
//				this.wxy = dlgBend.isBendWxy();
//				this.wyy = dlgBend.isBendWyy();
//				this.setButtonBendText();
//			}
		
		} else if (e.getSource() == restraintRdx) {
			txtfKx.setText(nf.format(0.0));
			txtfMsx.setText(nf.format(0.0));
			txtfCx.setText(nf.format(0.0));
			
			if (restraintRdx.isSelected()) {
				txtfKx.setEnabled(false);
				txtfMsx.setEnabled(false);
				txtfCx.setEnabled(false);
			} else {
				txtfKx.setEnabled(true);
				txtfMsx.setEnabled(true);
				txtfCx.setEnabled(true);
			}
		} else if (e.getSource() == restraintRdy) {
			txtfKy.setText(nf.format(0.0));
			txtfMsy.setText(nf.format(0.0));
			txtfCy.setText(nf.format(0.0));
			
			if (restraintRdy.isSelected()) {
				txtfKy.setEnabled(false);
				txtfMsy.setEnabled(false);
				txtfCy.setEnabled(false);
			} else {
				txtfKy.setEnabled(true);
				txtfMsy.setEnabled(true);
				txtfCy.setEnabled(true);
			}
		} else if (e.getSource() == restraintRdz) {
			txtfKz.setText(nf.format(0.0));
			txtfMsz.setText(nf.format(0.0));
			txtfCz.setText(nf.format(0.0));
			
			if (restraintRdz.isSelected()) {
				txtfKz.setEnabled(false);
				txtfMsz.setEnabled(false);
				txtfCz.setEnabled(false);
			} else {
				txtfKz.setEnabled(true);
				txtfMsz.setEnabled(true);
				txtfCz.setEnabled(true);
			}
		} else if (e.getSource() == restraintRrx) {
			txtfKrx.setText(nf.format(0.0));
			txtfMsrx.setText(nf.format(0.0));
			txtfCrx.setText(nf.format(0.0));
			
			if (restraintRrx.isSelected()) {
				txtfKrx.setEnabled(false);
				txtfMsrx.setEnabled(false);
				txtfCrx.setEnabled(false);
			} else {
				txtfKrx.setEnabled(true);
				txtfMsrx.setEnabled(true);
				txtfCrx.setEnabled(true);
			}	
		} else if (e.getSource() == restraintRry) {
			txtfKry.setText(nf.format(0.0));
			txtfMsry.setText(nf.format(0.0));
			txtfCry.setText(nf.format(0.0));
			
			if (restraintRry.isSelected()) {
				txtfKry.setEnabled(false);
				txtfMsry.setEnabled(false);
				txtfCry.setEnabled(false);
			} else {
				txtfKry.setEnabled(true);
				txtfMsry.setEnabled(true);
				txtfCry.setEnabled(true);
			}	
		} else if (e.getSource() == restraintRrz) {
			txtfKrz.setText(nf.format(0.0));
			txtfMsrz.setText(nf.format(0.0));
			txtfCrz.setText(nf.format(0.0));
			
			if (restraintRrz.isSelected()) {
				txtfKrz.setEnabled(false);
				txtfMsrz.setEnabled(false);
				txtfCrz.setEnabled(false);
			} else {
				txtfKrz.setEnabled(true);
				txtfMsrz.setEnabled(true);
				txtfCrz.setEnabled(true);
			}			
		} else {
			this.optionButton = CANCEL_OPTION;
			this.setVisible(false);
		}
	}
	
//  ****************************************************************************
	
	/**
	 * Sets the button bend text.
	 */
	private void setButtonBendText() {
		String bends = "";
		if (wxx) {
			bends += "Wxx  ";
		}
		if (wxy) {
			bends += "Wxy  ";
		}
		if (wyy) {
			bends += "Wyy  ";
		}
		btnBend.setText(bundle.getString("dlgNodeAttr_msg43") + "  [ " + bends + " ]");
	}


//  ****************************************************************************
	
	/** {@inheritDoc} */
	public void stateChanged(ChangeEvent event) {
		//if (tabbedPane.getSelectedIndex() == 0) {
		//} 
	}	

//  ****************************************************************************
	
	/**
	 * @return the rdx
	 */
	public boolean isRdx() {
		return rdx;
	}

	/**
	 * @param rdx the rdx to set
	 */
	public void setRdx(boolean rdx) {
		this.rdx = rdx;
	}

	/**
	 * @return the rdy
	 */
	public boolean isRdy() {
		return rdy;
	}

	/**
	 * @param rdy the rdy to set
	 */
	public void setRdy(boolean rdy) {
		this.rdy = rdy;
	}

	/**
	 * @return the rdz
	 */
	public boolean isRdz() {
		return rdz;
	}

	/**
	 * @param rdz the rdz to set
	 */
	public void setRdz(boolean rdz) {
		this.rdz = rdz;
	}

	/**
	 * @return the rrx
	 */
	public boolean isRrx() {
		return rrx;
	}

	/**
	 * @param rrx the rrx to set
	 */
	public void setRrx(boolean rrx) {
		this.rrx = rrx;
	}

	/**
	 * @return the rry
	 */
	public boolean isRry() {
		return rry;
	}

	/**
	 * @param rry the rry to set
	 */
	public void setRry(boolean rry) {
		this.rry = rry;
	}

	/**
	 * @return the rrz
	 */
	public boolean isRrz() {
		return rrz;
	}

	/**
	 * @param rrz the rrz to set
	 */
	public void setRrz(boolean rrz) {
		this.rrz = rrz;
	}

	/**
	 * @return the angX
	 */
	public double getAngX() {
		return angX;
	}

	/**
	 * @param angX the angX to set
	 */
	public void setAngX(double angX) {
		this.angX = angX;
	}

	/**
	 * @return the angY
	 */
	public double getAngY() {
		return angY;
	}

	/**
	 * @param angY the angY to set
	 */
	public void setAngY(double angY) {
		this.angY = angY;
	}

	/**
	 * @return the angZ
	 */
	public double getAngZ() {
		return angZ;
	}

	/**
	 * @param angZ the angZ to set
	 */
	public void setAngZ(double angZ) {
		this.angZ = angZ;
	}

	/**
	 * @return the kx
	 */
	public double getKx() {
		return kx;
	}

	/**
	 * @param kx the kx to set
	 */
	public void setKx(double kx) {
		this.kx = kx;
	}

	/**
	 * @return the ky
	 */
	public double getKy() {
		return ky;
	}

	/**
	 * @param ky the ky to set
	 */
	public void setKy(double ky) {
		this.ky = ky;
	}

	/**
	 * @return the kz
	 */
	public double getKz() {
		return kz;
	}

	/**
	 * @param kz the kz to set
	 */
	public void setKz(double kz) {
		this.kz = kz;
	}

	/**
	 * @return the krx
	 */
	public double getKrx() {
		return krx;
	}

	/**
	 * @param krx the krx to set
	 */
	public void setKrx(double krx) {
		this.krx = krx;
	}

	/**
	 * @return the kry
	 */
	public double getKry() {
		return kry;
	}

	/**
	 * @param kry the kry to set
	 */
	public void setKry(double kry) {
		this.kry = kry;
	}

	/**
	 * @return the krz
	 */
	public double getKrz() {
		return krz;
	}

	/**
	 * @param krz the krz to set
	 */
	public void setKrz(double krz) {
		this.krz = krz;
	}

	/**
	 * @return the dx
	 */
	public double getDx() {
		return dx;
	}

	/**
	 * @param dx the dx to set
	 */
	public void setDx(double dx) {
		this.dx = dx;
	}

	/**
	 * @return the dy
	 */
	public double getDy() {
		return dy;
	}

	/**
	 * @param dy the dy to set
	 */
	public void setDy(double dy) {
		this.dy = dy;
	}

	/**
	 * @return the dz
	 */
	public double getDz() {
		return dz;
	}

	/**
	 * @param dz the dz to set
	 */
	public void setDz(double dz) {
		this.dz = dz;
	}

	/**
	 * @return the rx
	 */
	public double getRx() {
		return rx;
	}

	/**
	 * @param rx the rx to set
	 */
	public void setRx(double rx) {
		this.rx = rx;
	}

	/**
	 * @return the ry
	 */
	public double getRy() {
		return ry;
	}

	/**
	 * @param ry the ry to set
	 */
	public void setRy(double ry) {
		this.ry = ry;
	}

	/**
	 * @return the rz
	 */
	public double getRz() {
		return rz;
	}

	/**
	 * @param rz the rz to set
	 */
	public void setRz(double rz) {
		this.rz = rz;
	}

	/**
	 * @return the msx
	 */
	public double getMsx() {
		return msx;
	}

	/**
	 * @param msx the msx to set
	 */
	public void setMsx(double msx) {
		this.msx = msx;
	}

	/**
	 * @return the msy
	 */
	public double getMsy() {
		return msy;
	}

	/**
	 * @param msy the msy to set
	 */
	public void setMsy(double msy) {
		this.msy = msy;
	}

	/**
	 * @return the msz
	 */
	public double getMsz() {
		return msz;
	}

	/**
	 * @param msz the msz to set
	 */
	public void setMsz(double msz) {
		this.msz = msz;
	}

	/**
	 * @return the msrx
	 */
	public double getMsrx() {
		return msrx;
	}

	/**
	 * @param msrx the msrx to set
	 */
	public void setMsrx(double msrx) {
		this.msrx = msrx;
	}

	/**
	 * @return the msry
	 */
	public double getMsry() {
		return msry;
	}

	/**
	 * @param msry the msry to set
	 */
	public void setMsry(double msry) {
		this.msry = msry;
	}

	/**
	 * @return the msrz
	 */
	public double getMsrz() {
		return msrz;
	}

	/**
	 * @param msrz the msrz to set
	 */
	public void setMsrz(double msrz) {
		this.msrz = msrz;
	}

	/**
	 * @return the cx
	 */
	public double getCx() {
		return cx;
	}

	/**
	 * @param cx the cx to set
	 */
	public void setCx(double cx) {
		this.cx = cx;
	}

	/**
	 * @return the cy
	 */
	public double getCy() {
		return cy;
	}

	/**
	 * @param cy the cy to set
	 */
	public void setCy(double cy) {
		this.cy = cy;
	}

	/**
	 * @return the cz
	 */
	public double getCz() {
		return cz;
	}

	/**
	 * @param cz the cz to set
	 */
	public void setCz(double cz) {
		this.cz = cz;
	}

	/**
	 * @return the crx
	 */
	public double getCrx() {
		return crx;
	}

	/**
	 * @param crx the crx to set
	 */
	public void setCrx(double crx) {
		this.crx = crx;
	}

	/**
	 * @return the cry
	 */
	public double getCry() {
		return cry;
	}

	/**
	 * @param cry the cry to set
	 */
	public void setCry(double cry) {
		this.cry = cry;
	}

	/**
	 * @return the crz
	 */
	public double getCrz() {
		return crz;
	}

	/**
	 * @param crz the crz to set
	 */
	public void setCrz(double crz) {
		this.crz = crz;
	}

	/**
	 * @return the tabbedPane
	 */
	public JTabbedPane getTabbedPane() {
		return tabbedPane;
	}

	/**
	 * @return the wxx
	 */
	public boolean isWxx() {
		return wxx;
	}

	/**
	 * @param wxx the wxx to set
	 */
	public void setWxx(boolean wxx) {
		this.wxx = wxx;
	}

	/**
	 * @return the wxy
	 */
	public boolean isWxy() {
		return wxy;
	}

	/**
	 * @param wxy the wxy to set
	 */
	public void setWxy(boolean wxy) {
		this.wxy = wxy;
	}

	/**
	 * @return the wyy
	 */
	public boolean isWyy() {
		return wyy;
	}

	/**
	 * @param wyy the wyy to set
	 */
	public void setWyy(boolean wyy) {
		this.wyy = wyy;
	}

// ****************************************************************************
	
	private class AttributesTableModel extends AbstractTableModel {

		private static final long	serialVersionUID	= 1L;
		private String[]			columnNames;
		private Object[][]			cell;

		/**
		 * 
		 * Default constructor.
		 * @param cell The Object[][]
		 * @param columnNames The String[]
		 */
		public AttributesTableModel(Object[][] cell, String[] columnNames) {
			this.cell = cell;
			this.columnNames = columnNames;
		}

		/**
		 * {@inheritDoc}
		 */
		public int getColumnCount() {
			return columnNames.length;
		}

		/**
		 * {@inheritDoc}
		 */
		public int getRowCount() {
			return cell.length;
		}

		/**
		 * {@inheritDoc}
		 */
		public Object getValueAt(int row, int col) {
			return cell[row][col];
		}

		/**
		 * {@inheritDoc}
		 */
		public String getColumnName(int col) {
			return columnNames[col];
		}

		/**
		 * {@inheritDoc}
		 */
		public boolean isCellEditable(int row, int col) {
			if (col > 0) {
				return true;
			} else {
				return false;
			}
		}

		/**
		 * {@inheritDoc}
		 */
		public void setValueAt(Object value, int row, int col) {
			cell[row][col] = value;
			fireTableCellUpdated(row, col);
		}

	}

}
