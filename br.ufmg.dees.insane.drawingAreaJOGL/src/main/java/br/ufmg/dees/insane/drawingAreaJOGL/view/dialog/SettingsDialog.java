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

package br.ufmg.dees.insane.drawingAreaJOGL.view.dialog;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
import br.ufmg.dees.insane.commons.visualizable.FaceVisualizable;
import br.ufmg.dees.insane.commons.visualizable.SelectionVisualizable;
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;
import br.ufmg.dees.insane.drawingAreaJOGL.controller.ControllerJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.DrawingAreaJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.IViewJOGL;
import br.ufmg.dees.insane.drawingAreaJOGL.view.ViewStateJOGL;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.parser.combinations.Combinable;

import com.sun.opengl.util.GLUT;

/**
 * A dialog to manage the configurations.
 * @author Carlos Belem
 * @since 19 October 2009
 */
public class SettingsDialog extends JDialog implements ActionListener {

	private static final long serialVersionUID = 1L;

	private InternalInterface		intFrame;
	private HalfEdgeDataStructure	dataStructure;
	private ControllerJOGL			controller;
	private DrawingAreaJOGL			da;
	private ResourceBundle			bundle;
	private ViewStateJOGL			state;
	
	private int						width, height;
	private JTabbedPane				tabbedPane;
	private Combinable				combinable;
	private boolean					hasFaces;
	private JCheckBox				applyToAllViews;
	
	private VertexVisualizable		vertexVisualizable;
	private EdgeVisualizable		edgeVisualizable;
	private FaceVisualizable		faceVisualizable;
	private SelectionVisualizable	selectionVisualizable;
	
	private boolean vOn, eOn, fOn, vID, eID, fID, vSel, eSel, fSel;
	private boolean vCoords, eControl, fOpaque;
	private int vMark;
	private float eWidth, fTransparencyValue;
	private int vFontSize, eFontSize, fFontSize;
	private Color vColorUS, vColorS, eColorUS, eColorS, fColorUS, fColorS;
	
	/**
	 * The Constructor method for this class.
	 * @param parent the parent
	 * @param modal the modal
	 * @param hasFaces a boolean indicating whether the model has faces or not
	 */
	public SettingsDialog(InternalInterface parent, boolean modal, boolean hasFaces) {
		super(parent.getOwner(), modal);
		
		this.intFrame = parent;
		this.dataStructure = ((ControllerJOGL) ((IViewJOGL) parent.getView()).getControllerJOGL()).getDataStructure();
		this.controller = (ControllerJOGL) ((IViewJOGL) parent.getView()).getControllerJOGL();
		this.da = (DrawingAreaJOGL) ((IViewJOGL) parent.getView()).getDrawingAreaJOGL();
		
		this.state = (ViewStateJOGL) ((IViewJOGL) this.intFrame.getView()).getViewStateJOGL();
		this.vertexVisualizable = state.getVertexVisualizable();
		this.edgeVisualizable = state.getEdgeVisualizable();
		this.faceVisualizable = state.getFaceVisualizable();
		this.selectionVisualizable = state.getSelectionVisualizable();
		
		this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.DrawingAreaJOGL", intFrame.getOwner().getLocale());
		this.width = 250;
		this.height = 410;
		this.hasFaces = hasFaces;
		
		getInitialStatus();
		initComponents();
	}
	
	/**
	 * Initializes the components of the dialog.
	 */
	public void initComponents() {
		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);
		
		this.setDimensionComponent(this, new Dimension(width, height));
		this.setResizable(false);
		this.setTitle("Settings");
		this.setLocationRelativeTo(this.intFrame.getOwner());
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		
		tabbedPane = new JTabbedPane();
		this.setDimensionComponent(tabbedPane, new Dimension(width, height - 90));
		tabbedPane.add(bundle.getString("dlgCEPanelVertices"), getTabVertices());
		tabbedPane.add(bundle.getString("dlgCEPanelEdges"), getTabEdges());
		if (hasFaces) {
			tabbedPane.add("Faces", getTabFaces());
		}
		
		applyToAllViews = new JCheckBox();
		applyToAllViews.setText("Apply changes to all views");
		applyToAllViews.setFont(new Font("Arial", Font.PLAIN, 11));
		applyToAllViews.setBounds(10, 0, width, 25);
		
		JPanel panelApply = new JPanel();
		panelApply.setLayout(null);
		this.setDimensionComponent(panelApply, new Dimension(width - 20, 25));
		panelApply.add(applyToAllViews);
		
		getContentPane().add(BorderLayout.NORTH, tabbedPane);
		getContentPane().add(BorderLayout.CENTER, this.getPanelButtons());
		getContentPane().add(BorderLayout.SOUTH, panelApply);
	}
	
	/**
    * Returns the vertices configurations dialog.
    * @return verticesPanel
    */
	private JPanel getTabVertices() {
        
    	Dimension dim1 = new Dimension(width - 20, 120);
    	Dimension dim2 = new Dimension(width - 20, 80);
    	Dimension dim3 = new Dimension(width - 20, 70);
    	
		JPanel verticesPanel = new JPanel();
		
		JPanel generalPanel = new JPanel();
		final JCheckBox	show = new JCheckBox();
		final JCheckBox	selectable = new JCheckBox();
		final JLabel markSize = new JLabel();
		final JComboBox	markSizeValues = new JComboBox();
		final JCheckBox	coords = new JCheckBox();
		
		JPanel colorsPanel = new JPanel();
		final JLabel unselected = new JLabel();
		final JButton unselectedColor = new JButton();
		final JLabel selected = new JLabel();
		final JButton selectedColor = new JButton();
		
		JPanel idPanel = new JPanel();
		final JCheckBox	idOn = new JCheckBox();
		final JLabel fontSize = new JLabel();
		final JComboBox	fontSizeOptions = new JComboBox();
		
		generalPanel.setLayout(null);
		generalPanel.setBorder(BorderFactory.createTitledBorder(null, "General", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		this.setDimensionComponent(generalPanel, dim1);
		
		show.setText("Show vertices");
		show.setFont(new Font("Arial", Font.PLAIN, 11));
		show.setBounds(10, 15, width - 50, 25);
		show.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (show.isSelected()) {
					vertexVisualizable.setIsOn(true);
					selectable.setEnabled(true);
					markSize.setEnabled(true);
					markSizeValues.setEnabled(true);
					coords.setEnabled(true);
					unselected.setEnabled(true);
					unselectedColor.setEnabled(true);
					selected.setEnabled(true);
					selectedColor.setEnabled(true);
					idOn.setEnabled(true);
					fontSize.setEnabled(true);
					fontSizeOptions.setEnabled(true);
				} else {
					vertexVisualizable.setIsOn(false);
					selectable.setEnabled(false);
					markSize.setEnabled(false);
					markSizeValues.setEnabled(false);
					coords.setEnabled(false);
					unselected.setEnabled(false);
					unselectedColor.setEnabled(false);
					selected.setEnabled(false);
					selectedColor.setEnabled(false);
					idOn.setEnabled(false);
					fontSize.setEnabled(false);
					fontSizeOptions.setEnabled(false);
				}
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				setVisible(true);
			}
		});
		if (vOn) {
			show.setSelected(true);
		}
		generalPanel.add(show);
		
		selectable.setText("Vertices selectable");
		selectable.setFont(new Font("Arial", Font.PLAIN, 11));
		selectable.setBounds(10, 40, width - 50, 25);
		selectable.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (selectable.isSelected()) {
					vertexVisualizable.setSelectable(true);
				} else {
					vertexVisualizable.setSelectable(false);
				}
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				setVisible(true);
			}
		});
		if (vSel) {
			selectable.setSelected(true);
		}
		if (vOn) {
			selectable.setEnabled(true);
		} else {
			selectable.setEnabled(false);
		}
		generalPanel.add(selectable);
		
		markSize.setText("Mark size:");
		markSize.setFont(new Font("Arial", Font.PLAIN, 11));
		markSize.setBounds(15, 65, width - 50, 25);
		if (vOn) {
			markSize.setEnabled(true);
		} else {
			markSize.setEnabled(false);
		}
		generalPanel.add(markSize);
		
		for (int i = 0; i < 10; i++) {
			markSizeValues.addItem((i + 1) + "");
		}
		markSizeValues.setFont(new Font("Arial", Font.PLAIN, 11));
		markSizeValues.setBounds(75, 65, 100, 25);
		markSizeValues.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				vertexVisualizable.setMarkSize(markSizeValues.getSelectedIndex() + 1);
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				setVisible(true);
			}
		});
		markSizeValues.setSelectedIndex(vertexVisualizable.getMarkSize() - 1);
		if (vOn) {
			markSizeValues.setEnabled(true);
		} else {
			markSizeValues.setEnabled(false);
		}
		generalPanel.add(markSizeValues);
		
		coords.setText("Show coordinates");
		coords.setFont(new Font("Arial", Font.PLAIN, 11));
		coords.setBounds(10, 90, width - 50, 25);
		coords.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (coords.isSelected()) {
					vertexVisualizable.setCoordsOn(true);
				} else {
					vertexVisualizable.setCoordsOn(false);
				}
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				setVisible(true);
			}
		});
		if (vCoords) {
			coords.setSelected(true);
		}
		if (vOn) {
			coords.setEnabled(true);
		} else {
			coords.setEnabled(false);
		}
		generalPanel.add(coords);
		
		colorsPanel.setLayout(null);
		colorsPanel.setBorder(BorderFactory.createTitledBorder(null, "Colors", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		this.setDimensionComponent(colorsPanel, dim2);
		
		unselected.setText("Unselected");
		unselected.setFont(new Font("Arial", Font.PLAIN, 11));
		unselected.setBounds(15, 15, width - 50, 25);
		if (vOn) {
			unselected.setEnabled(true);
		} else {
			unselected.setEnabled(false);
		}
		colorsPanel.add(unselected);
		
		unselectedColor.setBackground(vColorUS);
		unselectedColor.setBounds(75, 15, 100, 25);
		unselectedColor.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				unselectedColor.setBackground(JColorChooser.showDialog(intFrame, "", unselectedColor.getBackground()));
				vertexVisualizable.setColor(unselectedColor.getBackground());
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				setVisible(true);
			}
		});
		if (vOn) {
			unselectedColor.setEnabled(true);
		} else {
			unselectedColor.setEnabled(false);
		}
		colorsPanel.add(unselectedColor);
		
		selected.setText("Selected");
		selected.setFont(new Font("Arial", Font.PLAIN, 11));
		selected.setBounds(15, 45, width - 50, 25);
		if (vOn) {
			selected.setEnabled(true);
		} else {
			selected.setEnabled(false);
		}
		colorsPanel.add(selected);
		
		selectedColor.setBackground(vColorS);
		selectedColor.setBounds(75, 45, 100, 25);
		selectedColor.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				selectedColor.setBackground(JColorChooser.showDialog(intFrame, "", selectedColor.getBackground()));
				selectionVisualizable.setVertexSelectedColor(selectedColor.getBackground());
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				setVisible(true);
			}
		});
		if (vOn) {
			selectedColor.setEnabled(true);
		} else {
			selectedColor.setEnabled(false);
		}
		colorsPanel.add(selectedColor);
		
		idPanel.setLayout(null);
		idPanel.setBorder(BorderFactory.createTitledBorder(null, "Identification", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		this.setDimensionComponent(idPanel, dim3);
		
		idOn.setText("ID on / off");
		idOn.setFont(new Font("Arial", Font.PLAIN, 11));
		idOn.setBounds(10, 15, width - 50, 25);
		idOn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (idOn.isSelected()) {
					vertexVisualizable.setLabelOn(true);
				} else {
					vertexVisualizable.setLabelOn(false);
				}
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				setVisible(true);
			}
		});
		if (vID) {
			idOn.setSelected(true);
		}
		if (vOn) {
			idOn.setEnabled(true);
		} else {
			idOn.setEnabled(false);
		}
		idPanel.add(idOn);
		
		fontSize.setText("Font size:");
		fontSize.setFont(new Font("Arial", Font.PLAIN, 11));
		fontSize.setBounds(15, 40, width - 50, 25);
		if (vOn) {
			fontSize.setEnabled(true);
		} else {
			fontSize.setEnabled(false);
		}
		idPanel.add(fontSize);
		
		fontSizeOptions.addItem("small");
		fontSizeOptions.addItem("normal");
		fontSizeOptions.addItem("large");
		fontSizeOptions.setFont(new Font("Arial", Font.PLAIN, 11));
		fontSizeOptions.setBounds(75, 40, 100, 25);
		fontSizeOptions.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (fontSizeOptions.getSelectedIndex() == 0) {
					vertexVisualizable.setFontOpenGL(GLUT.BITMAP_HELVETICA_10);
				} else if (fontSizeOptions.getSelectedIndex() == 1) {
					vertexVisualizable.setFontOpenGL(GLUT.BITMAP_HELVETICA_12);
				} else {
					vertexVisualizable.setFontOpenGL(GLUT.BITMAP_HELVETICA_18);
				}
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				setVisible(true);
			}
		});
		if (vFontSize == GLUT.BITMAP_HELVETICA_10) {
			fontSizeOptions.setSelectedIndex(0);
		} else if (vFontSize == GLUT.BITMAP_HELVETICA_12) {
			fontSizeOptions.setSelectedIndex(1);
		} else if (vFontSize == GLUT.BITMAP_HELVETICA_18) {
			fontSizeOptions.setSelectedIndex(2);
		}
		if (vOn) {
			fontSizeOptions.setEnabled(true);
		} else {
			fontSizeOptions.setEnabled(false);
		}
		idPanel.add(fontSizeOptions);
		
		verticesPanel.add(BorderLayout.NORTH, generalPanel);
		verticesPanel.add(BorderLayout.CENTER, colorsPanel);
		verticesPanel.add(BorderLayout.SOUTH, idPanel);
		
	    return verticesPanel;
    }
	
	/**
	* Returns the edges configurations dialog.
	* @return edgesPanel
	*/
	private JPanel getTabEdges() {
	       
		Dimension dim1 = new Dimension(width - 20, 120);
	   	Dimension dim2 = new Dimension(width - 20, 80);
	   	Dimension dim3 = new Dimension(width - 20, 70);
	    	
		JPanel edgesPanel = new JPanel();
		
		JPanel generalPanel = new JPanel();
		final JCheckBox show = new JCheckBox();
		final JCheckBox selectable = new JCheckBox();
		final JLabel thickness = new JLabel();
		final JComboBox thicknessValues = new JComboBox();
		final JCheckBox ctrlPts = new JCheckBox();
		
		JPanel colorsPanel = new JPanel();
		final JLabel unselected = new JLabel();
		final JButton unselectedColor = new JButton();
		final JLabel selected = new JLabel();
		final JButton selectedColor = new JButton();
		
		JPanel idPanel = new JPanel();
		final JCheckBox	idOn = new JCheckBox();
		final JLabel fontSize = new JLabel();
		final JComboBox	fontSizeOptions = new JComboBox();
		
		generalPanel.setLayout(null);
		generalPanel.setBorder(BorderFactory.createTitledBorder(null, "General", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		this.setDimensionComponent(generalPanel, dim1);
		
		show.setText("Show edges");
		show.setFont(new Font("Arial", Font.PLAIN, 11));
		show.setBounds(10, 15, width - 50, 25);
		show.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (show.isSelected()) {
					edgeVisualizable.setIsOn(true);
					selectable.setEnabled(true);
					thickness.setEnabled(true);
					thicknessValues.setEnabled(true);
					ctrlPts.setEnabled(true);
					unselected.setEnabled(true);
					unselectedColor.setEnabled(true);
					selected.setEnabled(true);
					selectedColor.setEnabled(true);
					idOn.setEnabled(true);
					fontSize.setEnabled(true);
					fontSizeOptions.setEnabled(true);
				} else {
					edgeVisualizable.setIsOn(false);
					selectable.setEnabled(false);
					thickness.setEnabled(false);
					thicknessValues.setEnabled(false);
					ctrlPts.setEnabled(false);
					unselected.setEnabled(false);
					unselectedColor.setEnabled(false);
					selected.setEnabled(false);
					selectedColor.setEnabled(false);
					idOn.setEnabled(false);
					fontSize.setEnabled(false);
					fontSizeOptions.setEnabled(false);
				}
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				setVisible(true);
			}
		});
		if (eOn) {
			show.setSelected(true);
		}
		generalPanel.add(show);
		
		selectable.setText("Edges selectable");
		selectable.setFont(new Font("Arial", Font.PLAIN, 11));
		selectable.setBounds(10, 40, width - 50, 25);
		selectable.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (selectable.isSelected()) {
					edgeVisualizable.setSelectable(true);
				} else {
					edgeVisualizable.setSelectable(false);
				}
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				setVisible(true);
			}
		});
		if (eSel) {
			selectable.setSelected(true);
		}
		generalPanel.add(selectable);
		
		thickness.setText("Thickness:");
		thickness.setFont(new Font("Arial", Font.PLAIN, 11));
		thickness.setBounds(15, 65, width - 50, 25);
		generalPanel.add(thickness);
		
		for (int i = 0; i < 5; i++) {
			thicknessValues.addItem((i + 1) + "");
		}
		thicknessValues.setFont(new Font("Arial", Font.PLAIN, 11));
		thicknessValues.setBounds(75, 65, 100, 25);
		thicknessValues.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				edgeVisualizable.setWidth(thicknessValues.getSelectedIndex() + 1);
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				setVisible(true);
			}
		});
		thicknessValues.setSelectedIndex((int) eWidth - 1);
		generalPanel.add(thicknessValues);
		
		ctrlPts.setText("Show control points");
		ctrlPts.setFont(new Font("Arial", Font.PLAIN, 11));
		ctrlPts.setBounds(10, 90, width - 50, 25);
		ctrlPts.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (ctrlPts.isSelected()) {
					vertexVisualizable.setCtrlPtsOn(true);
				} else {
					vertexVisualizable.setCtrlPtsOn(false);
				}
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				setVisible(true);
			}
		});
		if (eControl) {
			ctrlPts.setSelected(true);
		}
		generalPanel.add(ctrlPts);
		
		colorsPanel.setLayout(null);
		colorsPanel.setBorder(BorderFactory.createTitledBorder(null, "Colors", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		this.setDimensionComponent(colorsPanel, dim2);
		
		unselected.setText("Unselected");
		unselected.setFont(new Font("Arial", Font.PLAIN, 11));
		unselected.setBounds(15, 15, width - 50, 25);
		colorsPanel.add(unselected);
		
		unselectedColor.setBackground(eColorUS);
		unselectedColor.setBounds(75, 15, 100, 25);
		unselectedColor.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				unselectedColor.setBackground(JColorChooser.showDialog(intFrame, "", unselectedColor.getBackground()));
				edgeVisualizable.setColor(unselectedColor.getBackground());
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				setVisible(true);
			}
		});
		colorsPanel.add(unselectedColor);
		
		selected.setText("Selected");
		selected.setFont(new Font("Arial", Font.PLAIN, 11));
		selected.setBounds(15, 45, width - 50, 25);
		colorsPanel.add(selected);
		
		selectedColor.setBackground(eColorS);
		selectedColor.setBounds(75, 45, 100, 25);
		selectedColor.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				selectedColor.setBackground(JColorChooser.showDialog(intFrame, "", selectedColor.getBackground()));
				selectionVisualizable.setEdgeSelectedColor(selectedColor.getBackground());
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				setVisible(true);
			}
		});
		colorsPanel.add(selectedColor);
		
		idPanel.setLayout(null);
		idPanel.setBorder(BorderFactory.createTitledBorder(null, "Identification", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		this.setDimensionComponent(idPanel, dim3);
		
		idOn.setText("ID on / off");
		idOn.setFont(new Font("Arial", Font.PLAIN, 11));
		idOn.setBounds(10, 15, width - 50, 25);
		idOn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (idOn.isSelected()) {
					edgeVisualizable.setLabelOn(true);
				} else {
					edgeVisualizable.setLabelOn(false);
				}
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				setVisible(true);
			}
		});
		if (eID) {
			idOn.setSelected(true);
		}
		idPanel.add(idOn);
		
		fontSize.setText("Font size:");
		fontSize.setFont(new Font("Arial", Font.PLAIN, 11));
		fontSize.setBounds(15, 40, width - 50, 25);
		idPanel.add(fontSize);
		
		fontSizeOptions.addItem("small");
		fontSizeOptions.addItem("normal");
		fontSizeOptions.addItem("large");
		fontSizeOptions.setFont(new Font("Arial", Font.PLAIN, 11));
		fontSizeOptions.setBounds(75, 40, 100, 25);
		fontSizeOptions.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (fontSizeOptions.getSelectedIndex() == 0) {
					edgeVisualizable.setFontOpenGL(GLUT.BITMAP_HELVETICA_10);
				} else if (fontSizeOptions.getSelectedIndex() == 1) {
					edgeVisualizable.setFontOpenGL(GLUT.BITMAP_HELVETICA_12);
				} else {
					edgeVisualizable.setFontOpenGL(GLUT.BITMAP_HELVETICA_18);
				}
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				setVisible(true);
			}
		});
		if (eFontSize == GLUT.BITMAP_HELVETICA_10) {
			fontSizeOptions.setSelectedIndex(0);
		} else if (eFontSize == GLUT.BITMAP_HELVETICA_12) {
			fontSizeOptions.setSelectedIndex(1);
		} else if (eFontSize == GLUT.BITMAP_HELVETICA_18) {
			fontSizeOptions.setSelectedIndex(2);
		}
		idPanel.add(fontSizeOptions);
		
		edgesPanel.add(BorderLayout.NORTH, generalPanel);
		edgesPanel.add(BorderLayout.CENTER, colorsPanel);
		edgesPanel.add(BorderLayout.SOUTH, idPanel);
		
		return edgesPanel;
	}
	
	/**
	* Returns the faces configurations dialog.
	* @return facesPanel
	*/
	private JPanel getTabFaces() {
	       
		Dimension dim1 = new Dimension(width - 20, 120);
	   	Dimension dim2 = new Dimension(width - 20, 80);
	   	Dimension dim3 = new Dimension(width - 20, 70);
	    	
		JPanel facesPanel = new JPanel();
		
		JPanel generalPanel = new JPanel();
		final JCheckBox show = new JCheckBox();
		final JCheckBox selectable = new JCheckBox();
		final JCheckBox opaqueColors = new JCheckBox();
		final JLabel transparency = new JLabel();
		final JComboBox transparencyValues = new JComboBox();
		
		JPanel colorsPanel = new JPanel();
		final JLabel unselected = new JLabel();
		final JButton unselectedColor = new JButton();
		final JLabel selected = new JLabel();
		final JButton selectedColor = new JButton();
		
		JPanel idPanel = new JPanel();
		final JCheckBox	idOn = new JCheckBox();
		final JLabel fontSize = new JLabel();
		final JComboBox	fontSizeOptions = new JComboBox();
		
		generalPanel.setLayout(null);
		generalPanel.setBorder(BorderFactory.createTitledBorder(null, "General", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		this.setDimensionComponent(generalPanel, dim1);
		
		show.setText("Show faces");
		show.setFont(new Font("Arial", Font.PLAIN, 11));
		show.setBounds(10, 15, width - 50, 25);
		show.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (show.isSelected()) {
					faceVisualizable.setIsOn(true);
					selectable.setEnabled(true);
					if (opaqueColors.isSelected()) {
						transparency.setEnabled(false);
						transparencyValues.setEnabled(false);
					} else {
						transparency.setEnabled(true);
						transparencyValues.setEnabled(true);
					}
					opaqueColors.setEnabled(true);
					unselected.setEnabled(true);
					unselectedColor.setEnabled(true);
					selected.setEnabled(true);
					selectedColor.setEnabled(true);
					idOn.setEnabled(true);
					fontSize.setEnabled(true);
					fontSizeOptions.setEnabled(true);
				} else {
					faceVisualizable.setIsOn(false);
					selectable.setEnabled(false);
					transparency.setEnabled(false);
					transparencyValues.setEnabled(false);
					opaqueColors.setEnabled(false);
					unselected.setEnabled(false);
					unselectedColor.setEnabled(false);
					selected.setEnabled(false);
					selectedColor.setEnabled(false);
					idOn.setEnabled(false);
					fontSize.setEnabled(false);
					fontSizeOptions.setEnabled(false);
				}
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				setVisible(true);
			}
		});
		if (fOn) {
			show.setSelected(true);
		}
		generalPanel.add(show);
		
		selectable.setText("Faces selectable");
		selectable.setFont(new Font("Arial", Font.PLAIN, 11));
		selectable.setBounds(10, 40, width - 50, 25);
		selectable.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (selectable.isSelected()) {
					faceVisualizable.setSelectable(true);
				} else {
					faceVisualizable.setSelectable(false);
				}
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				setVisible(true);
			}
		});
		if (fSel) {
			selectable.setSelected(true);
		}
		generalPanel.add(selectable);

		opaqueColors.setText("Opaque colors");
		opaqueColors.setFont(new Font("Arial", Font.PLAIN, 11));
		opaqueColors.setBounds(10, 65, width - 50, 25);
		opaqueColors.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (opaqueColors.isSelected()) {
					transparency.setEnabled(false);
					transparencyValues.setEnabled(false);
					faceVisualizable.setOpaqueColors(true);
				} else {
					transparency.setEnabled(true);
					transparencyValues.setEnabled(true);
					faceVisualizable.setOpaqueColors(false);
				}
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				setVisible(true);
			}
		});
		if (fOpaque) {
			opaqueColors.setSelected(true);
		}
		generalPanel.add(opaqueColors);
		
		transparency.setText("Transparency:");
		transparency.setFont(new Font("Arial", Font.PLAIN, 11));
		transparency.setBounds(15, 90, width - 50, 25);
		if (fOpaque) {
			transparency.setEnabled(false);
		}
		generalPanel.add(transparency);
		
		for (int i = 0; i < 100; i += 10) {
			transparencyValues.addItem((i + 10) + "%");
		}
		transparencyValues.setFont(new Font("Arial", Font.PLAIN, 11));
		transparencyValues.setBounds(105, 90, 70, 25);
		transparencyValues.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				float opacity = (transparencyValues.getSelectedIndex() + 1.0f) / 10.0f;
				faceVisualizable.setIntensity(1.0f - opacity);
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				setVisible(true);
			}
		});
		int transp = Math.round((fTransparencyValue - 1.0f) * -10.0f);
		transparencyValues.setSelectedIndex((int) transp - 1);
		if (fOpaque) {
			transparencyValues.setEnabled(false);
		}
		generalPanel.add(transparencyValues);
		
		colorsPanel.setLayout(null);
		colorsPanel.setBorder(BorderFactory.createTitledBorder(null, "Colors", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		this.setDimensionComponent(colorsPanel, dim2);
		
		unselected.setText("Unselected");
		unselected.setFont(new Font("Arial", Font.PLAIN, 11));
		unselected.setBounds(15, 15, width - 50, 25);
		colorsPanel.add(unselected);
		
		unselectedColor.setBackground(fColorUS);
		unselectedColor.setBounds(75, 15, 100, 25);
		unselectedColor.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				unselectedColor.setBackground(JColorChooser.showDialog(intFrame, "", unselectedColor.getBackground()));
				faceVisualizable.setColor(unselectedColor.getBackground());
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				setVisible(true);
			}
		});
		colorsPanel.add(unselectedColor);
		
		selected.setText("Selected");
		selected.setFont(new Font("Arial", Font.PLAIN, 11));
		selected.setBounds(15, 45, width - 50, 25);
		colorsPanel.add(selected);
		
		selectedColor.setBackground(fColorS);
		selectedColor.setBounds(75, 45, 100, 25);
		selectedColor.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				selectedColor.setBackground(JColorChooser.showDialog(intFrame, "", selectedColor.getBackground()));
				selectionVisualizable.setFaceSelectedColor(selectedColor.getBackground());
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				setVisible(true);
			}
		});
		colorsPanel.add(selectedColor);
		
		idPanel.setLayout(null);
		idPanel.setBorder(BorderFactory.createTitledBorder(null, "Identification", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
		this.setDimensionComponent(idPanel, dim3);
		
		idOn.setText("ID on / off");
		idOn.setFont(new Font("Arial", Font.PLAIN, 11));
		idOn.setBounds(10, 15, width - 50, 25);
		idOn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (idOn.isSelected()) {
					faceVisualizable.setLabelOn(true);
				} else {
					faceVisualizable.setLabelOn(false);
				}
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				setVisible(true);
			}
		});
		if (fID) {
			idOn.setSelected(true);
		}
		idPanel.add(idOn);
		
		fontSize.setText("Font size:");
		fontSize.setFont(new Font("Arial", Font.PLAIN, 11));
		fontSize.setBounds(15, 40, width - 50, 25);
		idPanel.add(fontSize);
		
		fontSizeOptions.addItem("small");
		fontSizeOptions.addItem("normal");
		fontSizeOptions.addItem("large");
		fontSizeOptions.setFont(new Font("Arial", Font.PLAIN, 11));
		fontSizeOptions.setBounds(75, 40, 100, 25);
		fontSizeOptions.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (fontSizeOptions.getSelectedIndex() == 0) {
					faceVisualizable.setFontOpenGL(GLUT.BITMAP_HELVETICA_10);
				} else if (fontSizeOptions.getSelectedIndex() == 1) {
					faceVisualizable.setFontOpenGL(GLUT.BITMAP_HELVETICA_12);
				} else {
					faceVisualizable.setFontOpenGL(GLUT.BITMAP_HELVETICA_18);
				}
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				setVisible(true);
			}
		});
		if (fFontSize == GLUT.BITMAP_HELVETICA_10) {
			fontSizeOptions.setSelectedIndex(0);
		} else if (fFontSize == GLUT.BITMAP_HELVETICA_12) {
			fontSizeOptions.setSelectedIndex(1);
		} else if (fFontSize == GLUT.BITMAP_HELVETICA_18) {
			fontSizeOptions.setSelectedIndex(2);
		}
		idPanel.add(fontSizeOptions);
		
		facesPanel.add(BorderLayout.NORTH, generalPanel);
		facesPanel.add(BorderLayout.CENTER, colorsPanel);
		facesPanel.add(BorderLayout.SOUTH, idPanel);
		
		return facesPanel;
	}
	
	/**
	 * Returns the panel of buttons.
	 * @return panelButtos
	 */
	private JPanel getPanelButtons() {
		Dimension dimButtons = new Dimension((width / 2) - 40, 25);
		
		JButton btnOk = new JButton(bundle.getString("dlgAccept"));
		btnOk.setFont(new Font("Arial", Font.PLAIN, 11));
		btnOk.setBounds(17, 8, (width / 2) - 30, 25);
		btnOk.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				if (applyToAllViews.isSelected()) {
					((IViewJOGL) intFrame.getView()).getViewStateJOGL().setFit();
				} else {
					((IViewJOGL) intFrame.getView()).getViewStateJOGL().setNoFit();
				}
				
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				setVisible(true);
				
				dispose();
			}
		});
		getRootPane().setDefaultButton(btnOk);

		JButton btnCancel = new JButton(bundle.getString("dlgCancel"));
		this.setDimensionComponent(btnCancel, dimButtons);
		btnCancel.setFont(new Font("Arial", Font.PLAIN, 11));
		btnCancel.setBounds((width / 2) + 5, 8, (width / 2) - 30, 25);
		btnCancel.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				vertexVisualizable.setIsOn(vOn);
				vertexVisualizable.setLabelOn(vID);
				vertexVisualizable.setSelectable(vSel);
				vertexVisualizable.setMarkSize(vMark);
				vertexVisualizable.setCoordsOn(vCoords);
				vertexVisualizable.setFontOpenGL(vFontSize);
				vertexVisualizable.setColor(vColorUS);
				selectionVisualizable.setVertexSelectedColor(vColorS);
				
				edgeVisualizable.setIsOn(eOn);
				edgeVisualizable.setLabelOn(eID);
				edgeVisualizable.setSelectable(eSel);
				edgeVisualizable.setWidth(eWidth);
				vertexVisualizable.setCtrlPtsOn(eControl);
				edgeVisualizable.setFontOpenGL(eFontSize);
				edgeVisualizable.setColor(eColorUS);
				selectionVisualizable.setEdgeSelectedColor(eColorS);
				
				faceVisualizable.setIsOn(fOn);
				faceVisualizable.setLabelOn(fID);
				faceVisualizable.setSelectable(fSel);
				faceVisualizable.setOpaqueColors(fOpaque);
				faceVisualizable.setIntensity(fTransparencyValue);
				faceVisualizable.setFontOpenGL(fFontSize);
				faceVisualizable.setColor(fColorUS);
				selectionVisualizable.setFaceSelectedColor(fColorS);

				if (applyToAllViews.isSelected()) {
					((IViewJOGL) intFrame.getView()).getViewStateJOGL().setFit();
				} else {
					((IViewJOGL) intFrame.getView()).getViewStateJOGL().setNoFit();
				}
				
				((IViewJOGL) intFrame.getView()).getDrawingAreaJOGL().recompose();
				setVisible(true);
				
				dispose();
			}
		});

		JPanel panelButtons = new JPanel();
		this.setDimensionComponent(panelButtons, new Dimension(width, 25));
		panelButtons.setLayout(null);

		panelButtons.add(btnOk);
		panelButtons.add(btnCancel);

		return panelButtons;
	}
	
	/**
	 * A method to get the initial status of the variables used in this dialog.
	 */
	private void getInitialStatus() {
		vOn = vertexVisualizable.isOn();
		vID = vertexVisualizable.isLabelOn();
		vSel = vertexVisualizable.isSelectable();
		vMark = vertexVisualizable.getMarkSize();
		vCoords = vertexVisualizable.isCoordsOn();
		vFontSize = vertexVisualizable.getFontOpenGL();
		vColorUS = vertexVisualizable.getColor();
		vColorS = selectionVisualizable.getVertexSelectedColor();
		
		eOn = edgeVisualizable.isOn();
		eID = edgeVisualizable.isLabelOn();
		eSel = edgeVisualizable.isSelectable();
		eWidth = edgeVisualizable.getWidth();
		eControl = vertexVisualizable.isCtrlPtsOn();
		eFontSize = edgeVisualizable.getFontOpenGL();
		eColorUS = edgeVisualizable.getColor();
		eColorS = selectionVisualizable.getEdgeSelectedColor();
		
		fOn = faceVisualizable.isOn();
		fID = faceVisualizable.isLabelOn();
		fSel = faceVisualizable.isSelectable();
		fOpaque = faceVisualizable.isOpaqueColors();
		fTransparencyValue = faceVisualizable.getIntensity();
		fFontSize = faceVisualizable.getFontOpenGL();
		fColorUS = faceVisualizable.getColor();
		fColorS = selectionVisualizable.getFaceSelectedColor();
	}
	
	/**
	 * @param e the ActionEvent e.
	 */
	public void actionPerformed(ActionEvent e) { }
	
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
