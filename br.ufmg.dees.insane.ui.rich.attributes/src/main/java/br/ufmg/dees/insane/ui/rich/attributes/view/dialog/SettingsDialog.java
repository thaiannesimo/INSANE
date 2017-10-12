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

package br.ufmg.dees.insane.ui.rich.attributes.view.dialog;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.InternalInterface;
import br.ufmg.dees.insane.commons.view.jogl.DrawingArea;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.view.jogl.ViewState;
import br.ufmg.dees.insane.commons.visualizable.EdgeVisualizable;
import br.ufmg.dees.insane.commons.visualizable.ElementLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.FaceVisualizable;
import br.ufmg.dees.insane.commons.visualizable.NodalLoadVisualizable;
import br.ufmg.dees.insane.commons.visualizable.PreDisplacementsVisualizable;
import br.ufmg.dees.insane.commons.visualizable.ReleasesVisualizable;
import br.ufmg.dees.insane.commons.visualizable.RestraintsVisualizable;
import br.ufmg.dees.insane.commons.visualizable.SelectionVisualizable;
import br.ufmg.dees.insane.commons.visualizable.SpringsVisualizable;
import br.ufmg.dees.insane.commons.visualizable.VertexVisualizable;

import com.jogamp.opengl.util.gl2.GLUT;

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
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

/**
 * A dialog to manage the settings (attributes).
 * 
 * @author Carlos Belem e Debora Cordeiro
 * @since 14 January 2010
 */
public class SettingsDialog extends JDialog implements ActionListener {

  private static final long serialVersionUID = 1L;

  private InternalInterface intFrame;
  private ResourceBundle bundle;
  private ViewState state;

  private int width;
  private int height;
  private JTabbedPane tabbedPane;
  private boolean hasFaces;
  private JCheckBox applyToAllViews;

  private VertexVisualizable vertexVisualizable;
  private EdgeVisualizable edgeVisualizable;
  private FaceVisualizable faceVisualizable;
  private SelectionVisualizable selectionVisualizable;

  private RestraintsVisualizable restraintsVisualizable;
  private SpringsVisualizable springsVisualizable;
  private PreDisplacementsVisualizable preDisplacementsVisualizable;
  private NodalLoadVisualizable nodalLoadVisualizable;

  private ReleasesVisualizable releasesVisualizable;
  private ElementLoadVisualizable elementLoadVisualizable;

  private boolean vOn;
  private boolean eOn;
  private boolean fOn;
  private boolean vId;
  private boolean eId;
  private boolean fId;
  private boolean vSel;
  private boolean eSel;
  private boolean fSel;
  private boolean vCoords;
  private boolean eControl;
  private boolean fOpaque;
  private int vMark;
  private float eWidth;
  private float fTransparencyValue;
  private int vFontSize;
  private int eFontSize;
  private int fFontSize;
  private Color vColorUs;
  private Color vColorS;
  private Color eColorUs;
  private Color eColorS;
  private Color fColorUs;
  private Color fColorS;
  private boolean showRestraints;
  private boolean showSprings;
  private boolean showPreDisp;
  private boolean showNodalLoads;
  private boolean showReleases;
  private boolean showTemperature;
  private boolean showCrossSectionId;
  private boolean showElementLoads;

  private boolean vOnFinal;
  private boolean eOnFinal;
  private boolean fOnFinal;
  private boolean vIdFinal;
  private boolean eIdFinal;
  private boolean fIdFinal;
  private boolean vSelFinal;
  private boolean eSelFinal;
  private boolean fSelFinal;
  private boolean vCoordsFinal;
  private boolean eControlFinal;
  private boolean fOpaqueFinal;
  private int vMarkFinal;
  private float eWidthFinal;
  private float fTransparencyValueFinal;
  private int vFontSizeFinal;
  private int eFontSizeFinal;
  private int fFontSizeFinal;
  private Color vColorUsFinalL;
  private Color vColorSFinal;
  private Color eColorUsFinal;
  private Color eColorSFinal;
  private Color fColorUsFinal;
  private Color fColorSFinal;
  private boolean showRestraintsFinal;
  private boolean showSpringsFinal;
  private boolean showPreDispFinal;
  private boolean showNodalLoadsFinal;
  private boolean showReleasesFinal;
  private boolean showTemperatureFinal;
  private boolean showCrossSectionIdFinal;
  private boolean showElementLoadsFinal;

  /**
   * The Constructor method for this class.
   * 
   * @param parent the parent
   * @param modal the modal
   * @param hasFaces a boolean indicating whether the model has faces or not
   */
  public SettingsDialog(InternalInterface parent, boolean modal, boolean hasFaces) {
    super(parent.getOwner(), modal);

    this.intFrame = parent;
    this.state = (ViewState) ((IView) this.intFrame.getView()).getViewState();
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.commons.langpack.DrawingAreaJogl",
        intFrame.getOwner().getLocale());

    this.vertexVisualizable = state.getVertexVisualizable();
    this.edgeVisualizable = state.getEdgeVisualizable();
    this.faceVisualizable = state.getFaceVisualizable();
    this.selectionVisualizable = state.getSelectionVisualizable();
    this.nodalLoadVisualizable = state.getNodalLoadVisualizable();
    this.elementLoadVisualizable = state.getElementLoadVisualizable();
    this.restraintsVisualizable = state.getRestraintsVisualizable();
    this.releasesVisualizable = state.getReleasesVisualizable();
    this.preDisplacementsVisualizable = state.getPreDisplacementsVisualizable();
    this.springsVisualizable = state.getSpringsVisualizable();

    this.width = 300;
    this.height = 410;
    this.hasFaces = hasFaces;

    getInitialStatus();
    initComponents();
  }

  /**
   * Initializes the components of the dialog.
   */
  public void initComponents() {
    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    this.setDimensionComponent(this, new Dimension(width, height));
    this.setResizable(false);
    this.setTitle(bundle.getString("dlgSTitle"));
    this.setLocationRelativeTo(this.intFrame.getOwner());
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    tabbedPane = new JTabbedPane();
    this.setDimensionComponent(tabbedPane, new Dimension(width, height - 90));
    tabbedPane.add(bundle.getString("dlgCEPanelVertices"), getTabVertices());
    tabbedPane.add(bundle.getString("dlgCEPanelEdges"), getTabEdges());
    if (hasFaces) {
      tabbedPane.add("Faces", getTabFaces());
    }
    tabbedPane.add(bundle.getString("dlgCEPanelAttributes"), getTabAttributes());

    applyToAllViews = new JCheckBox();
    applyToAllViews.setText(bundle.getString("dlgSApply"));
    applyToAllViews.setFont(new Font("Arial", Font.PLAIN, 11));
    applyToAllViews.setBounds(10, 0, width, 25);
    applyToAllViews.setEnabled(false);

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
   * 
   * @return verticesPanel
   */
  private JPanel getTabVertices() {

    Dimension dim1 = new Dimension(width - 20, 120);

    JPanel generalPanel = new JPanel();
    final JCheckBox show = new JCheckBox();
    final JCheckBox selectable = new JCheckBox();
    final JLabel markSize = new JLabel();
    final JComboBox<String> markSizeValues = new JComboBox<String>();
    final JCheckBox coords = new JCheckBox();

    final JLabel unselected = new JLabel();
    final JButton unselectedColor = new JButton();
    final JLabel selected = new JLabel();
    final JButton selectedColor = new JButton();

    final JCheckBox idOn = new JCheckBox();
    final JLabel fontSize = new JLabel();
    final JComboBox<String> fontSizeOptions = new JComboBox<String>();

    generalPanel.setLayout(null);
    generalPanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgSGeneral"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    this.setDimensionComponent(generalPanel, dim1);

    show.setText(bundle.getString("dlgSShowV"));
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
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        vOnFinal = show.isSelected();
        setVisible(true);
      }
    });
    if (vOn) {
      show.setSelected(true);
    }
    vOnFinal = show.isSelected();
    generalPanel.add(show);

    selectable.setText(bundle.getString("dlgSSelecV"));
    selectable.setFont(new Font("Arial", Font.PLAIN, 11));
    selectable.setBounds(10, 40, width - 50, 25);
    selectable.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (selectable.isSelected()) {
          vertexVisualizable.setSelectable(true);
        } else {
          vertexVisualizable.setSelectable(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        vSelFinal = selectable.isSelected();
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
    vSelFinal = selectable.isSelected();
    generalPanel.add(selectable);

    markSize.setText(bundle.getString("dlgSMarkSize"));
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
    markSizeValues.setBounds(105, 65, 105, 25);
    markSizeValues.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        vertexVisualizable.setMarkSize(markSizeValues.getSelectedIndex() + 1);
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        vMarkFinal = (markSizeValues.getSelectedIndex() + 1);
        setVisible(true);
      }
    });
    markSizeValues.setSelectedIndex(vMark - 1);
    if (vOn) {
      markSizeValues.setEnabled(true);
    } else {
      markSizeValues.setEnabled(false);
    }
    vMarkFinal = (markSizeValues.getSelectedIndex() + 1);
    generalPanel.add(markSizeValues);

    coords.setText(bundle.getString("dlgSShowCoords"));
    coords.setFont(new Font("Arial", Font.PLAIN, 11));
    coords.setBounds(10, 90, width - 50, 25);
    coords.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (coords.isSelected()) {
          vertexVisualizable.setCoordsOn(true);
        } else {
          vertexVisualizable.setCoordsOn(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        vCoordsFinal = coords.isSelected();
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
    vCoordsFinal = coords.isSelected();
    generalPanel.add(coords);
    
    JPanel colorsPanel = new JPanel();
    colorsPanel.setLayout(null);
    colorsPanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgSColors"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    Dimension dim2 = new Dimension(width - 20, 80);
    this.setDimensionComponent(colorsPanel, dim2);

    unselected.setText(bundle.getString("dlgSUnselected"));
    unselected.setFont(new Font("Arial", Font.PLAIN, 11));
    unselected.setBounds(15, 15, width - 50, 25);
    if (vOn) {
      unselected.setEnabled(true);
    } else {
      unselected.setEnabled(false);
    }
    colorsPanel.add(unselected);

    unselectedColor.setBackground(vColorUs);
    unselectedColor.setBounds(105, 15, 105, 25);
    unselectedColor.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        unselectedColor.setBackground(JColorChooser.showDialog(intFrame, "", unselectedColor.getBackground()));
        vertexVisualizable.setColor(unselectedColor.getBackground());
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        vColorUsFinalL = unselectedColor.getBackground();
        setVisible(true);
      }
    });
    unselectedColor.setBackground(vColorUs);
    if (vOn) {
      unselectedColor.setEnabled(true);
    } else {
      unselectedColor.setEnabled(false);
    }
    vColorUsFinalL = unselectedColor.getBackground();
    colorsPanel.add(unselectedColor);

    selected.setText(bundle.getString("dlgSSelected"));
    selected.setFont(new Font("Arial", Font.PLAIN, 11));
    selected.setBounds(15, 45, width - 50, 25);
    if (vOn) {
      selected.setEnabled(true);
    } else {
      selected.setEnabled(false);
    }
    colorsPanel.add(selected);

    selectedColor.setBackground(vColorS);
    selectedColor.setBounds(105, 45, 105, 25);
    selectedColor.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        selectedColor.setBackground(JColorChooser.showDialog(intFrame, "", selectedColor.getBackground()));
        selectionVisualizable.setVertexSelectedColor(selectedColor.getBackground());
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        vColorSFinal = selectedColor.getBackground();
        setVisible(true);
      }
    });
    selectedColor.setBackground(vColorS);
    if (vOn) {
      selectedColor.setEnabled(true);
    } else {
      selectedColor.setEnabled(false);
    }
    vColorSFinal = selectedColor.getBackground();
    colorsPanel.add(selectedColor);

    JPanel idPanel = new JPanel();
    idPanel.setLayout(null);
    idPanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgSID"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    Dimension dim3 = new Dimension(width - 20, 70);
    this.setDimensionComponent(idPanel, dim3);

    idOn.setText(bundle.getString("dlgSIDOnOff"));
    idOn.setFont(new Font("Arial", Font.PLAIN, 11));
    idOn.setBounds(10, 15, width - 50, 25);
    idOn.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (idOn.isSelected()) {
          vertexVisualizable.setLabelOn(true);
        } else {
          vertexVisualizable.setLabelOn(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        vIdFinal = idOn.isSelected();
        setVisible(true);
      }
    });
    if (vId) {
      idOn.setSelected(true);
    }
    if (vOn) {
      idOn.setEnabled(true);
    } else {
      idOn.setEnabled(false);
    }
    vIdFinal = idOn.isSelected();
    idPanel.add(idOn);

    fontSize.setText(bundle.getString("dlgSFontSize"));
    fontSize.setFont(new Font("Arial", Font.PLAIN, 11));
    fontSize.setBounds(15, 40, width - 50, 25);
    if (vOn) {
      fontSize.setEnabled(true);
    } else {
      fontSize.setEnabled(false);
    }
    idPanel.add(fontSize);

    fontSizeOptions.addItem(bundle.getString("dlgSFontS"));
    fontSizeOptions.addItem(bundle.getString("dlgSFontR"));
    fontSizeOptions.addItem(bundle.getString("dlgSFontL"));
    fontSizeOptions.setFont(new Font("Arial", Font.PLAIN, 11));
    fontSizeOptions.setBounds(105, 40, 105, 25);
    fontSizeOptions.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (fontSizeOptions.getSelectedIndex() == 0) {
          vertexVisualizable.setFontOpenGl(GLUT.BITMAP_HELVETICA_10);
          vFontSizeFinal = GLUT.BITMAP_HELVETICA_10;
        } else if (fontSizeOptions.getSelectedIndex() == 1) {
          vertexVisualizable.setFontOpenGl(GLUT.BITMAP_HELVETICA_12);
          vFontSizeFinal = GLUT.BITMAP_HELVETICA_12;
        } else {
          vertexVisualizable.setFontOpenGl(GLUT.BITMAP_HELVETICA_18);
          vFontSizeFinal = GLUT.BITMAP_HELVETICA_18;
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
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
    if (fontSizeOptions.getSelectedIndex() == 0) {
      vFontSizeFinal = GLUT.BITMAP_HELVETICA_10;
    } else if (fontSizeOptions.getSelectedIndex() == 1) {
      vFontSizeFinal = GLUT.BITMAP_HELVETICA_12;
    } else {
      vFontSizeFinal = GLUT.BITMAP_HELVETICA_18;
    }
    idPanel.add(fontSizeOptions);

    JPanel verticesPanel = new JPanel();
    verticesPanel.add(BorderLayout.NORTH, generalPanel);
    verticesPanel.add(BorderLayout.CENTER, colorsPanel);
    verticesPanel.add(BorderLayout.SOUTH, idPanel);

    return verticesPanel;
  }

  /**
   * Returns the edges configurations dialog.
   * 
   * @return edgesPanel
   */
  private JPanel getTabEdges() {

    Dimension dim1 = new Dimension(width - 20, 120);

    JPanel generalPanel = new JPanel();
    final JCheckBox show = new JCheckBox();
    final JCheckBox selectable = new JCheckBox();
    final JLabel thickness = new JLabel();
    final JComboBox<String> thicknessValues = new JComboBox<String>();
    final JCheckBox ctrlPts = new JCheckBox();

    final JLabel unselected = new JLabel();
    final JButton unselectedColor = new JButton();
    final JLabel selected = new JLabel();
    final JButton selectedColor = new JButton();

    final JCheckBox idOn = new JCheckBox();
    final JLabel fontSize = new JLabel();
    final JComboBox<String> fontSizeOptions = new JComboBox<String>();

    generalPanel.setLayout(null);
    generalPanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgSGeneral"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    this.setDimensionComponent(generalPanel, dim1);

    show.setText(bundle.getString("dlgSShowE"));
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
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        eOnFinal = show.isSelected();
        setVisible(true);
      }
    });
    if (eOn) {
      show.setSelected(true);
    }
    eOnFinal = show.isSelected();
    generalPanel.add(show);

    selectable.setText(bundle.getString("dlgSSelecE"));
    selectable.setFont(new Font("Arial", Font.PLAIN, 11));
    selectable.setBounds(10, 40, width - 50, 25);
    selectable.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (selectable.isSelected()) {
          edgeVisualizable.setSelectable(true);
        } else {
          edgeVisualizable.setSelectable(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        eSelFinal = selectable.isSelected();
        setVisible(true);
      }
    });
    if (eSel) {
      selectable.setSelected(true);
    }
    if (eOn) {
      selectable.setEnabled(true);
    } else {
      selectable.setEnabled(false);
    }
    eSelFinal = selectable.isSelected();
    generalPanel.add(selectable);

    thickness.setText(bundle.getString("dlgSThickness"));
    thickness.setFont(new Font("Arial", Font.PLAIN, 11));
    thickness.setBounds(15, 65, width - 50, 25);
    if (eOn) {
      thickness.setEnabled(true);
    } else {
      thickness.setEnabled(false);
    }
    generalPanel.add(thickness);

    for (int i = 0; i < 5; i++) {
      thicknessValues.addItem((i + 1) + "");
    }
    thicknessValues.setFont(new Font("Arial", Font.PLAIN, 11));
    thicknessValues.setBounds(105, 65, 105, 25);
    thicknessValues.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        edgeVisualizable.setWidth(thicknessValues.getSelectedIndex() + 1);
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        eWidthFinal = (thicknessValues.getSelectedIndex() + 1);
        setVisible(true);
      }
    });
    thicknessValues.setSelectedIndex((int) eWidth - 1);
    if (eOn) {
      thicknessValues.setEnabled(true);
    } else {
      thicknessValues.setEnabled(false);
    }
    eWidthFinal = (thicknessValues.getSelectedIndex() + 1);
    generalPanel.add(thicknessValues);

    ctrlPts.setText(bundle.getString("dlgSShowCtrl"));
    ctrlPts.setFont(new Font("Arial", Font.PLAIN, 11));
    ctrlPts.setBounds(10, 90, width - 50, 25);
    ctrlPts.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (ctrlPts.isSelected()) {
          vertexVisualizable.setCtrlPtsOn(true);
        } else {
          vertexVisualizable.setCtrlPtsOn(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        eControlFinal = ctrlPts.isSelected();
        setVisible(true);
      }
    });
    if (eControl) {
      ctrlPts.setSelected(true);
    }
    if (eOn) {
      ctrlPts.setEnabled(true);
    } else {
      ctrlPts.setEnabled(false);
    }
    eControlFinal = ctrlPts.isSelected();
    generalPanel.add(ctrlPts);
    
    JPanel colorsPanel = new JPanel();
    colorsPanel.setLayout(null);
    colorsPanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgSColors"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    Dimension dim2 = new Dimension(width - 20, 80);
    this.setDimensionComponent(colorsPanel, dim2);

    unselected.setText(bundle.getString("dlgSUnselected"));
    unselected.setFont(new Font("Arial", Font.PLAIN, 11));
    unselected.setBounds(15, 15, width - 50, 25);
    if (eOn) {
      unselected.setEnabled(true);
    } else {
      unselected.setEnabled(false);
    }
    colorsPanel.add(unselected);

    unselectedColor.setBackground(eColorUs);
    unselectedColor.setBounds(105, 15, 105, 25);
    unselectedColor.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        unselectedColor.setBackground(JColorChooser.showDialog(intFrame, "", unselectedColor.getBackground()));
        edgeVisualizable.setColor(unselectedColor.getBackground());
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        eColorUsFinal = unselectedColor.getBackground();
        setVisible(true);
      }
    });
    unselectedColor.setBackground(eColorUs);
    if (eOn) {
      unselectedColor.setEnabled(true);
    } else {
      unselectedColor.setEnabled(false);
    }
    eColorUsFinal = unselectedColor.getBackground();
    colorsPanel.add(unselectedColor);

    selected.setText(bundle.getString("dlgSSelected"));
    selected.setFont(new Font("Arial", Font.PLAIN, 11));
    selected.setBounds(15, 45, width - 50, 25);
    if (eOn) {
      selected.setEnabled(true);
    } else {
      selected.setEnabled(false);
    }
    colorsPanel.add(selected);

    selectedColor.setBackground(eColorS);
    selectedColor.setBounds(105, 45, 105, 25);
    selectedColor.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        selectedColor.setBackground(JColorChooser.showDialog(intFrame, "", selectedColor.getBackground()));
        selectionVisualizable.setEdgeSelectedColor(selectedColor.getBackground());
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        eColorSFinal = selectedColor.getBackground();
        setVisible(true);
      }
    });
    selectedColor.setBackground(eColorS);
    if (eOn) {
      selectedColor.setEnabled(true);
    } else {
      selectedColor.setEnabled(false);
    }
    eColorSFinal = selectedColor.getBackground();
    colorsPanel.add(selectedColor);

    JPanel idPanel = new JPanel();
    idPanel.setLayout(null);
    idPanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgSID"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    Dimension dim3 = new Dimension(width - 20, 70);
    this.setDimensionComponent(idPanel, dim3);

    idOn.setText(bundle.getString("dlgSIDOnOff"));
    idOn.setFont(new Font("Arial", Font.PLAIN, 11));
    idOn.setBounds(10, 15, width - 50, 25);
    idOn.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (idOn.isSelected()) {
          edgeVisualizable.setLabelOn(true);
        } else {
          edgeVisualizable.setLabelOn(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        eIdFinal = idOn.isSelected();
        setVisible(true);
      }
    });
    if (eId) {
      idOn.setSelected(true);
    }
    if (eOn) {
      idOn.setEnabled(true);
    } else {
      idOn.setEnabled(false);
    }
    eIdFinal = idOn.isSelected();
    idPanel.add(idOn);

    fontSize.setText(bundle.getString("dlgSFontSize"));
    fontSize.setFont(new Font("Arial", Font.PLAIN, 11));
    fontSize.setBounds(15, 40, width - 50, 25);
    if (eOn) {
      fontSize.setEnabled(true);
    } else {
      fontSize.setEnabled(false);
    }
    idPanel.add(fontSize);

    fontSizeOptions.addItem(bundle.getString("dlgSFontS"));
    fontSizeOptions.addItem(bundle.getString("dlgSFontR"));
    fontSizeOptions.addItem(bundle.getString("dlgSFontL"));
    fontSizeOptions.setFont(new Font("Arial", Font.PLAIN, 11));
    fontSizeOptions.setBounds(105, 40, 105, 25);
    fontSizeOptions.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (fontSizeOptions.getSelectedIndex() == 0) {
          edgeVisualizable.setFontOpenGl(GLUT.BITMAP_HELVETICA_10);
          eFontSizeFinal = GLUT.BITMAP_HELVETICA_10;
        } else if (fontSizeOptions.getSelectedIndex() == 1) {
          edgeVisualizable.setFontOpenGl(GLUT.BITMAP_HELVETICA_12);
          eFontSizeFinal = GLUT.BITMAP_HELVETICA_12;
        } else {
          edgeVisualizable.setFontOpenGl(GLUT.BITMAP_HELVETICA_18);
          eFontSizeFinal = GLUT.BITMAP_HELVETICA_18;
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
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
    if (eOn) {
      fontSizeOptions.setEnabled(true);
    } else {
      fontSizeOptions.setEnabled(false);
    }
    if (fontSizeOptions.getSelectedIndex() == 0) {
      eFontSizeFinal = GLUT.BITMAP_HELVETICA_10;
    } else if (fontSizeOptions.getSelectedIndex() == 1) {
      eFontSizeFinal = GLUT.BITMAP_HELVETICA_12;
    } else {
      eFontSizeFinal = GLUT.BITMAP_HELVETICA_18;
    }
    idPanel.add(fontSizeOptions);
    
    JPanel edgesPanel = new JPanel();
    edgesPanel.add(BorderLayout.NORTH, generalPanel);
    edgesPanel.add(BorderLayout.CENTER, colorsPanel);
    edgesPanel.add(BorderLayout.SOUTH, idPanel);

    return edgesPanel;
  }

  /**
   * Returns the faces configurations dialog.
   * 
   * @return facesPanel
   */
  private JPanel getTabFaces() {

    Dimension dim1 = new Dimension(width - 20, 120);

    JPanel generalPanel = new JPanel();
    final JCheckBox show = new JCheckBox();
    final JCheckBox selectable = new JCheckBox();
    final JCheckBox opaqueColors = new JCheckBox();
    final JLabel transparency = new JLabel();
    final JComboBox<Object> transparencyValues = new JComboBox<Object>();

    final JLabel unselected = new JLabel();
    final JButton unselectedColor = new JButton();
    final JLabel selected = new JLabel();
    final JButton selectedColor = new JButton();

    final JCheckBox idOn = new JCheckBox();
    final JLabel fontSize = new JLabel();
    final JComboBox<Object> fontSizeOptions = new JComboBox<Object>();

    generalPanel.setLayout(null);
    generalPanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgSGeneral"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    this.setDimensionComponent(generalPanel, dim1);

    show.setText(bundle.getString("dlgSShowF"));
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
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        fOnFinal = show.isSelected();
        setVisible(true);
      }
    });
    if (fOn) {
      show.setSelected(true);
    }
    fOnFinal = show.isSelected();
    generalPanel.add(show);

    selectable.setText(bundle.getString("dlgSSelecF"));
    selectable.setFont(new Font("Arial", Font.PLAIN, 11));
    selectable.setBounds(10, 40, width - 50, 25);
    selectable.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (selectable.isSelected()) {
          faceVisualizable.setSelectable(true);
        } else {
          faceVisualizable.setSelectable(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        fSelFinal = selectable.isSelected();
        setVisible(true);
      }
    });
    if (fSel) {
      selectable.setSelected(true);
    }
    if (fOn) {
      selectable.setEnabled(true);
    } else {
      selectable.setEnabled(false);
    }
    fSelFinal = selectable.isSelected();
    generalPanel.add(selectable);

    opaqueColors.setText(bundle.getString("dlgSOpaqueColors"));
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
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        fOpaqueFinal = opaqueColors.isSelected();
        setVisible(true);
      }
    });
    if (fOpaque) {
      opaqueColors.setSelected(true);
    }
    if (fOn) {
      opaqueColors.setEnabled(true);
    } else {
      opaqueColors.setEnabled(false);
    }
    fOpaqueFinal = opaqueColors.isSelected();
    generalPanel.add(opaqueColors);

    transparency.setText(bundle.getString("dlgSTransparency"));
    transparency.setFont(new Font("Arial", Font.PLAIN, 11));
    transparency.setBounds(15, 90, width - 50, 25);
    if (fOpaque) {
      transparency.setEnabled(false);
    }
    if (fOn) {
      if (opaqueColors.isSelected()) {
        transparency.setEnabled(false);
      } else {
        transparency.setEnabled(true);
      }
    } else {
      transparency.setEnabled(false);
    }
    generalPanel.add(transparency);

    for (int i = 0; i < 100; i += 10) {
      transparencyValues.addItem((i + 10) + "%");
    }
    transparencyValues.setFont(new Font("Arial", Font.PLAIN, 11));
    transparencyValues.setBounds(105, 90, 105, 25);
    transparencyValues.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        float opacity = (transparencyValues.getSelectedIndex() + 1.0f) / 10.0f;
        faceVisualizable.setIntensity(1.0f - opacity);
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        fTransparencyValueFinal = 1.0f - opacity;
        setVisible(true);
      }
    });
    int transp = Math.round((fTransparencyValue - 1.0f) * -10.0f);
    transparencyValues.setSelectedIndex((int) transp - 1);
    if (fOpaque) {
      transparencyValues.setEnabled(false);
    }
    if (fOn) {
      if (opaqueColors.isSelected()) {
        transparencyValues.setEnabled(false);
      } else {
        transparencyValues.setEnabled(true);
      }
    } else {
      transparencyValues.setEnabled(false);
    }
    float opacity = (transparencyValues.getSelectedIndex() + 1.0f) / 10.0f;
    fTransparencyValueFinal = 1.0f - opacity;
    generalPanel.add(transparencyValues);

    JPanel colorsPanel = new JPanel();
    colorsPanel.setLayout(null);
    colorsPanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgSColors"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    Dimension dim2 = new Dimension(width - 20, 80);
    this.setDimensionComponent(colorsPanel, dim2);

    unselected.setText(bundle.getString("dlgSUnselected"));
    unselected.setFont(new Font("Arial", Font.PLAIN, 11));
    unselected.setBounds(15, 15, width - 50, 25);
    if (fOn) {
      unselected.setEnabled(true);
    } else {
      unselected.setEnabled(false);
    }
    colorsPanel.add(unselected);

    unselectedColor.setBackground(fColorUs);
    unselectedColor.setBounds(105, 15, 105, 25);
    unselectedColor.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        unselectedColor.setBackground(JColorChooser.showDialog(intFrame, "", unselectedColor.getBackground()));
        faceVisualizable.setColor(unselectedColor.getBackground());
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        fColorUsFinal = unselectedColor.getBackground();
        setVisible(true);
      }
    });
    unselectedColor.setBackground(fColorUs);
    if (fOn) {
      unselectedColor.setEnabled(true);
    } else {
      unselectedColor.setEnabled(false);
    }
    fColorUsFinal = unselectedColor.getBackground();
    colorsPanel.add(unselectedColor);

    selected.setText(bundle.getString("dlgSSelected"));
    selected.setFont(new Font("Arial", Font.PLAIN, 11));
    selected.setBounds(15, 45, width - 50, 25);
    if (fOn) {
      selected.setEnabled(true);
    } else {
      selected.setEnabled(false);
    }
    colorsPanel.add(selected);

    selectedColor.setBackground(fColorS);
    selectedColor.setBounds(105, 45, 105, 25);
    selectedColor.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        selectedColor.setBackground(JColorChooser.showDialog(intFrame, "", selectedColor.getBackground()));
        selectionVisualizable.setFaceSelectedColor(selectedColor.getBackground());
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        fColorSFinal = selectedColor.getBackground();
        setVisible(true);
      }
    });
    selectedColor.setBackground(fColorS);
    if (fOn) {
      selectedColor.setEnabled(true);
    } else {
      selectedColor.setEnabled(false);
    }
    fColorSFinal = selectedColor.getBackground();
    colorsPanel.add(selectedColor);

    JPanel idPanel = new JPanel();
    idPanel.setLayout(null);
    idPanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgSID"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    Dimension dim3 = new Dimension(width - 20, 74);
    this.setDimensionComponent(idPanel, dim3);

    idOn.setText(bundle.getString("dlgSIDOnOff"));
    idOn.setFont(new Font("Arial", Font.PLAIN, 11));
    idOn.setBounds(10, 15, width - 50, 25);
    idOn.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (idOn.isSelected()) {
          faceVisualizable.setLabelOn(true);
        } else {
          faceVisualizable.setLabelOn(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        fIdFinal = idOn.isSelected();
        setVisible(true);
      }
    });
    if (fId) {
      idOn.setSelected(true);
    }
    if (fOn) {
      idOn.setEnabled(true);
    } else {
      idOn.setEnabled(false);
    }
    fIdFinal = idOn.isSelected();
    idPanel.add(idOn);

    fontSize.setText(bundle.getString("dlgSFontSize"));
    fontSize.setFont(new Font("Arial", Font.PLAIN, 11));
    fontSize.setBounds(15, 40, width - 50, 25);
    if (fOn) {
      fontSize.setEnabled(true);
    } else {
      fontSize.setEnabled(false);
    }
    idPanel.add(fontSize);

    fontSizeOptions.addItem(bundle.getString("dlgSFontS"));
    fontSizeOptions.addItem(bundle.getString("dlgSFontR"));
    fontSizeOptions.addItem(bundle.getString("dlgSFontL"));
    fontSizeOptions.setFont(new Font("Arial", Font.PLAIN, 11));
    fontSizeOptions.setBounds(105, 40, 105, 25);
    fontSizeOptions.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (fontSizeOptions.getSelectedIndex() == 0) {
          faceVisualizable.setFontOpenGl(GLUT.BITMAP_HELVETICA_10);
          fFontSizeFinal = GLUT.BITMAP_HELVETICA_10;
        } else if (fontSizeOptions.getSelectedIndex() == 1) {
          faceVisualizable.setFontOpenGl(GLUT.BITMAP_HELVETICA_12);
          fFontSizeFinal = GLUT.BITMAP_HELVETICA_12;
        } else {
          faceVisualizable.setFontOpenGl(GLUT.BITMAP_HELVETICA_18);
          fFontSizeFinal = GLUT.BITMAP_HELVETICA_18;
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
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
    if (fOn) {
      fontSizeOptions.setEnabled(true);
    } else {
      fontSizeOptions.setEnabled(false);
    }
    if (fontSizeOptions.getSelectedIndex() == 0) {
      fFontSizeFinal = GLUT.BITMAP_HELVETICA_10;
    } else if (fontSizeOptions.getSelectedIndex() == 1) {
      fFontSizeFinal = GLUT.BITMAP_HELVETICA_12;
    } else {
      fFontSizeFinal = GLUT.BITMAP_HELVETICA_18;
    }
    idPanel.add(fontSizeOptions);
    
    JPanel facesPanel = new JPanel();
    facesPanel.add(BorderLayout.NORTH, generalPanel);
    facesPanel.add(BorderLayout.CENTER, colorsPanel);
    facesPanel.add(BorderLayout.SOUTH, idPanel);

    return facesPanel;
  }

  /**
   * Returns the attributes settings dialog.
   * 
   * @return attPanel
   */
  private JPanel getTabAttributes() {

    Dimension dim = new Dimension(width - 20, 120);

    JPanel nodePanel = new JPanel();
    final JCheckBox showRestraintsCb = new JCheckBox();
    final JCheckBox showSpringsCb = new JCheckBox();
    final JCheckBox showPreDispCb = new JCheckBox();
    final JCheckBox showNodalLoadsCb = new JCheckBox();

    final JCheckBox showReleasesCb = new JCheckBox();
    final JCheckBox showTemperatureCb = new JCheckBox();
    final JCheckBox showCrossSectionCb = new JCheckBox();
    final JCheckBox showElementLoadsCb = new JCheckBox();

    nodePanel.setLayout(null);
    nodePanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgCEPanelNode"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    this.setDimensionComponent(nodePanel, dim);

    showRestraintsCb.setText(bundle.getString("dlgCEShowRestraints"));
    showRestraintsCb.setFont(new Font("Arial", Font.PLAIN, 11));
    showRestraintsCb.setBounds(10, 15, width - 50, 25);
    showRestraintsCb.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (showRestraintsCb.isSelected()) {
          restraintsVisualizable.setIsOn(true);
        } else {
          restraintsVisualizable.setIsOn(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        showRestraintsFinal = showRestraintsCb.isSelected();
        setVisible(true);
      }
    });
    if (showRestraints) {
      showRestraintsCb.setSelected(true);
    }
    showRestraintsFinal = showRestraintsCb.isSelected();
    nodePanel.add(showRestraintsCb);

    showSpringsCb.setText(bundle.getString("dlgCEShowSprings"));
    showSpringsCb.setFont(new Font("Arial", Font.PLAIN, 11));
    showSpringsCb.setBounds(10, 40, width - 50, 25);
    showSpringsCb.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (showSpringsCb.isSelected()) {
          springsVisualizable.setIsOn(true);
        } else {
          springsVisualizable.setIsOn(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        showSpringsFinal = showSpringsCb.isSelected();
        setVisible(true);
      }
    });
    if (showSprings) {
      showSpringsCb.setSelected(true);
    }
    showSpringsFinal = showSpringsCb.isSelected();
    nodePanel.add(showSpringsCb);

    showPreDispCb.setText(bundle.getString("dlgCEShowPreDisp"));
    showPreDispCb.setFont(new Font("Arial", Font.PLAIN, 11));
    showPreDispCb.setBounds(10, 65, width - 50, 25);
    showPreDispCb.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (showPreDispCb.isSelected()) {
          preDisplacementsVisualizable.setIsOn(true);
        } else {
          preDisplacementsVisualizable.setIsOn(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        showPreDispFinal = showPreDispCb.isSelected();
        setVisible(true);
      }
    });
    if (showPreDisp) {
      showPreDispCb.setSelected(true);
    }
    showPreDispFinal = showPreDispCb.isSelected();
    nodePanel.add(showPreDispCb);

    showNodalLoadsCb.setText(bundle.getString("dlgCEShowNodalLoads"));
    showNodalLoadsCb.setFont(new Font("Arial", Font.PLAIN, 11));
    showNodalLoadsCb.setBounds(10, 90, width - 50, 25);
    showNodalLoadsCb.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (showNodalLoadsCb.isSelected()) {
          nodalLoadVisualizable.setIsOn(true);
        } else {
          nodalLoadVisualizable.setIsOn(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        showNodalLoadsFinal = showNodalLoadsCb.isSelected();
        setVisible(true);
      }
    });
    if (showNodalLoads) {
      showNodalLoadsCb.setSelected(true);
    }
    showNodalLoadsFinal = showNodalLoadsCb.isSelected();
    nodePanel.add(showNodalLoadsCb);

    JPanel elementPanel = new JPanel();
    elementPanel.setLayout(null);
    elementPanel.setBorder(BorderFactory.createTitledBorder(null, bundle.getString("dlgCEPanelElement"),
        TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 11)));
    this.setDimensionComponent(elementPanel, dim);

    showReleasesCb.setText(bundle.getString("dlgCEShowReleases"));
    showReleasesCb.setFont(new Font("Arial", Font.PLAIN, 11));
    showReleasesCb.setBounds(10, 15, width - 50, 25);
    showReleasesCb.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (showReleasesCb.isSelected()) {
          releasesVisualizable.setIsOn(true);
        } else {
          releasesVisualizable.setIsOn(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        showReleasesFinal = showReleasesCb.isSelected();
        setVisible(true);
      }
    });
    if (showReleases) {
      showReleasesCb.setSelected(true);
    }
    showReleasesFinal = showReleasesCb.isSelected();
    elementPanel.add(showReleasesCb);

    showTemperatureCb.setText(bundle.getString("dlgCEShowTemperature"));
    showTemperatureCb.setFont(new Font("Arial", Font.PLAIN, 11));
    showTemperatureCb.setBounds(10, 40, width - 50, 25);
    showTemperatureCb.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (showTemperatureCb.isSelected()) {
          edgeVisualizable.setTemperatureOn(true);
        } else {
          edgeVisualizable.setTemperatureOn(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        showTemperatureFinal = showTemperatureCb.isSelected();
        setVisible(true);
      }
    });
    if (showTemperature) {
      showTemperatureCb.setSelected(true);
    }
    showTemperatureFinal = showTemperatureCb.isSelected();
    elementPanel.add(showTemperatureCb);

    showCrossSectionCb.setText(bundle.getString("dlgCEShowCrossSection"));
    showCrossSectionCb.setFont(new Font("Arial", Font.PLAIN, 11));
    showCrossSectionCb.setBounds(10, 65, width - 40, 25);
    showCrossSectionCb.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (showCrossSectionCb.isSelected()) {
          edgeVisualizable.setCrossSectionOn(true);
        } else {
          edgeVisualizable.setCrossSectionOn(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        showCrossSectionIdFinal = showCrossSectionCb.isSelected();
        setVisible(true);
      }
    });
    if (showCrossSectionId) {
      showCrossSectionCb.setSelected(true);
    }
    showCrossSectionIdFinal = showCrossSectionCb.isSelected();
    elementPanel.add(showCrossSectionCb);

    showElementLoadsCb.setText(bundle.getString("dlgCEShowElementLoads"));
    showElementLoadsCb.setFont(new Font("Arial", Font.PLAIN, 11));
    showElementLoadsCb.setBounds(10, 90, width - 50, 25);
    showElementLoadsCb.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent e) {
        if (showElementLoadsCb.isSelected()) {
          elementLoadVisualizable.setIsOn(true);
        } else {
          elementLoadVisualizable.setIsOn(false);
        }
        ((IView) intFrame.getView()).getDrawingArea().recompose();
        showElementLoadsFinal = showElementLoadsCb.isSelected();
        setVisible(true);
      }
    });
    if (showElementLoads) {
      showElementLoadsCb.setSelected(true);
    }
    showElementLoadsFinal = showElementLoadsCb.isSelected();
    elementPanel.add(showElementLoadsCb);

    JPanel attPanel = new JPanel();
    attPanel.add(BorderLayout.NORTH, nodePanel);
    attPanel.add(BorderLayout.CENTER, elementPanel);

    return attPanel;

  }

  /**
   * Returns the panel of buttons.
   * 
   * @return panelButtos
   */
  private JPanel getPanelButtons() {

    JButton btnOk = new JButton(bundle.getString("dlgAccept"));
    btnOk.setFont(new Font("Arial", Font.PLAIN, 11));
    btnOk.setBounds(17, 8, (width / 2) - 30, 25);
    btnOk.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        if (applyToAllViews.isSelected()) {
          JInternalFrame[] desktopViews = ((InsaneInterface) intFrame.getOwner()).getDesktop().getAllFrames();
          int nViewsDtk = desktopViews.length;

          for (int i = 0; i < nViewsDtk; i++) {
            InternalInterface intF = (InternalInterface) desktopViews[i];

            VertexVisualizable vertV = ((IView) intF.getView()).getViewState().getVertexVisualizable();

            vertV.setIsOn(vOnFinal);
            vertV.setLabelOn(vIdFinal);
            vertV.setSelectable(vSelFinal);
            vertV.setMarkSize(vMarkFinal);
            vertV.setCoordsOn(vCoordsFinal);
            vertV.setFontOpenGl(vFontSizeFinal);
            vertV.setColor(vColorUsFinalL);
            SelectionVisualizable seleV = ((IView) intF.getView()).getViewState().getSelectionVisualizable();
            seleV.setVertexSelectedColor(vColorSFinal);
            
            EdgeVisualizable edgeV = ((IView) intF.getView()).getViewState().getEdgeVisualizable();
            edgeV.setIsOn(eOnFinal);
            edgeV.setLabelOn(eIdFinal);
            edgeV.setSelectable(eSelFinal);
            edgeV.setWidth(eWidthFinal);
            vertV.setCtrlPtsOn(eControlFinal);
            edgeV.setFontOpenGl(eFontSizeFinal);
            edgeV.setColor(eColorUsFinal);
            seleV.setEdgeSelectedColor(eColorSFinal);
            
            FaceVisualizable faceV = ((IView) intF.getView()).getViewState().getFaceVisualizable();
            faceV.setIsOn(fOnFinal);
            faceV.setLabelOn(fIdFinal);
            faceV.setSelectable(fSelFinal);
            faceV.setOpaqueColors(fOpaqueFinal);
            faceV.setIntensity(fTransparencyValueFinal);
            faceV.setFontOpenGl(fFontSizeFinal);
            faceV.setColor(fColorUsFinal);
            seleV.setFaceSelectedColor(fColorSFinal);

            RestraintsVisualizable restV = ((IView) intF.getView()).getViewState().getRestraintsVisualizable();
            restV.setIsOn(showRestraintsFinal);
            SpringsVisualizable spriV = ((IView) intF.getView()).getViewState().getSpringsVisualizable();
            spriV.setIsOn(showSpringsFinal);
            PreDisplacementsVisualizable predV = ((IView) intF.getView()).getViewState().getPreDisplacementsVisualizable();
            predV.setIsOn(showPreDispFinal);
            NodalLoadVisualizable nodaV = ((IView) intF.getView()).getViewState().getNodalLoadVisualizable();
            nodaV.setIsOn(showNodalLoadsFinal);
            ReleasesVisualizable releV = ((IView) intF.getView()).getViewState().getReleasesVisualizable();
            releV.setIsOn(showReleasesFinal);
            edgeV.setTemperatureOn(showTemperatureFinal);
            edgeV.setCrossSectionOn(showCrossSectionIdFinal);
            ElementLoadVisualizable elemV = ((IView) intF.getView()).getViewState().getElementLoadVisualizable();
            elemV.setIsOn(showElementLoadsFinal);

            DrawingArea da = ((IView) intF.getView()).getDrawingArea();
            da.recompose();
            da.display();
          }
        } else {
          vertexVisualizable.setIsOn(vOnFinal);
          vertexVisualizable.setLabelOn(vIdFinal);
          vertexVisualizable.setSelectable(vSelFinal);
          vertexVisualizable.setMarkSize(vMarkFinal);
          vertexVisualizable.setCoordsOn(vCoordsFinal);
          vertexVisualizable.setFontOpenGl(vFontSizeFinal);
          vertexVisualizable.setColor(vColorUsFinalL);
          selectionVisualizable.setVertexSelectedColor(vColorSFinal);

          edgeVisualizable.setIsOn(eOnFinal);
          edgeVisualizable.setLabelOn(eIdFinal);
          edgeVisualizable.setSelectable(eSelFinal);
          edgeVisualizable.setWidth(eWidthFinal);
          vertexVisualizable.setCtrlPtsOn(eControlFinal);
          edgeVisualizable.setFontOpenGl(eFontSizeFinal);
          edgeVisualizable.setColor(eColorUsFinal);
          selectionVisualizable.setEdgeSelectedColor(eColorSFinal);

          faceVisualizable.setIsOn(fOnFinal);
          faceVisualizable.setLabelOn(fIdFinal);
          faceVisualizable.setSelectable(fSelFinal);
          faceVisualizable.setOpaqueColors(fOpaqueFinal);
          faceVisualizable.setIntensity(fTransparencyValueFinal);
          faceVisualizable.setFontOpenGl(fFontSizeFinal);
          faceVisualizable.setColor(fColorUsFinal);
          selectionVisualizable.setFaceSelectedColor(fColorSFinal);

          restraintsVisualizable.setIsOn(showRestraintsFinal);
          springsVisualizable.setIsOn(showSpringsFinal);
          preDisplacementsVisualizable.setIsOn(showPreDispFinal);
          nodalLoadVisualizable.setIsOn(showNodalLoadsFinal);

          releasesVisualizable.setIsOn(showReleasesFinal);
          edgeVisualizable.setTemperatureOn(showTemperatureFinal);
          edgeVisualizable.setCrossSectionOn(showCrossSectionIdFinal);
          elementLoadVisualizable.setIsOn(showElementLoadsFinal);

          DrawingArea da = ((IView) intFrame.getView()).getDrawingArea();
          da.recompose();
          da.display();
        }
        dispose();
      }
    });
    getRootPane().setDefaultButton(btnOk);

    JButton btnCancel = new JButton(bundle.getString("dlgCancel"));
    Dimension dimButtons = new Dimension((width / 2) - 40, 25);
    this.setDimensionComponent(btnCancel, dimButtons);
    btnCancel.setFont(new Font("Arial", Font.PLAIN, 11));
    btnCancel.setBounds((width / 2) + 5, 8, (width / 2) - 30, 25);
    btnCancel.addActionListener(new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        if (applyToAllViews.isSelected()) {
          JInternalFrame[] desktopViews = intFrame.getOwner().getDesktop().getAllFrames();
          int nViewsDtk = desktopViews.length;

          for (int i = 0; i < nViewsDtk; i++) {
            InternalInterface intF = (InternalInterface) desktopViews[i];

            VertexVisualizable vertV = ((IView) intF.getView()).getViewState().getVertexVisualizable();
            vertV.setIsOn(vOn);
            vertV.setLabelOn(vId);
            vertV.setSelectable(vSel);
            vertV.setMarkSize(vMark);
            vertV.setCoordsOn(vCoords);
            vertV.setFontOpenGl(vFontSize);
            vertV.setColor(vColorUs);
            SelectionVisualizable seleV = ((IView) intF.getView()).getViewState().getSelectionVisualizable();
            seleV.setVertexSelectedColor(vColorS);

            EdgeVisualizable edgeV = ((IView) intF.getView()).getViewState().getEdgeVisualizable();
            edgeV.setIsOn(eOn);
            edgeV.setLabelOn(eId);
            edgeV.setSelectable(eSel);
            edgeV.setWidth(eWidth);
            vertV.setCtrlPtsOn(eControl);
            edgeV.setFontOpenGl(eFontSize);
            edgeV.setColor(eColorUs);
            seleV.setEdgeSelectedColor(eColorS);

            FaceVisualizable faceV = ((IView) intF.getView()).getViewState().getFaceVisualizable();
            faceV.setIsOn(fOn);
            faceV.setLabelOn(fId);
            faceV.setSelectable(fSel);
            faceV.setOpaqueColors(fOpaque);
            faceV.setIntensity(fTransparencyValue);
            faceV.setFontOpenGl(fFontSize);
            faceV.setColor(fColorUs);
            seleV.setFaceSelectedColor(fColorS);

            RestraintsVisualizable restV = ((IView) intF.getView()).getViewState().getRestraintsVisualizable();
            restV.setIsOn(showRestraints);
            SpringsVisualizable spriV = ((IView) intF.getView()).getViewState().getSpringsVisualizable();
            spriV.setIsOn(showSprings);
            PreDisplacementsVisualizable predV = ((IView) intF.getView()).getViewState().getPreDisplacementsVisualizable();
            predV.setIsOn(showPreDisp);
            NodalLoadVisualizable nodaV = ((IView) intF.getView()).getViewState().getNodalLoadVisualizable();
            nodaV.setIsOn(showNodalLoads);
            ReleasesVisualizable releV = ((IView) intF.getView()).getViewState().getReleasesVisualizable();
            releV.setIsOn(showReleases);
            edgeV.setTemperatureOn(showTemperature);
            edgeV.setCrossSectionOn(showCrossSectionId);
            ElementLoadVisualizable elemV = ((IView) intF.getView()).getViewState().getElementLoadVisualizable();
            elemV.setIsOn(showElementLoads);

            DrawingArea da = ((IView) intF.getView()).getDrawingArea();
            da.recompose();
            da.display();
          }
        } else {
          vertexVisualizable.setIsOn(vOn);
          vertexVisualizable.setLabelOn(vId);
          vertexVisualizable.setSelectable(vSel);
          vertexVisualizable.setMarkSize(vMark);
          vertexVisualizable.setCoordsOn(vCoords);
          vertexVisualizable.setFontOpenGl(vFontSize);
          vertexVisualizable.setColor(vColorUs);
          selectionVisualizable.setVertexSelectedColor(vColorS);

          edgeVisualizable.setIsOn(eOn);
          edgeVisualizable.setLabelOn(eId);
          edgeVisualizable.setSelectable(eSel);
          edgeVisualizable.setWidth(eWidth);
          vertexVisualizable.setCtrlPtsOn(eControl);
          edgeVisualizable.setFontOpenGl(eFontSize);
          edgeVisualizable.setColor(eColorUs);
          selectionVisualizable.setEdgeSelectedColor(eColorS);

          faceVisualizable.setIsOn(fOn);
          faceVisualizable.setLabelOn(fId);
          faceVisualizable.setSelectable(fSel);
          faceVisualizable.setOpaqueColors(fOpaque);
          faceVisualizable.setIntensity(fTransparencyValue);
          faceVisualizable.setFontOpenGl(fFontSize);
          faceVisualizable.setColor(fColorUs);
          selectionVisualizable.setFaceSelectedColor(fColorS);

          restraintsVisualizable.setIsOn(showRestraints);
          springsVisualizable.setIsOn(showSprings);
          preDisplacementsVisualizable.setIsOn(showPreDisp);
          nodalLoadVisualizable.setIsOn(showNodalLoads);

          releasesVisualizable.setIsOn(showReleases);
          edgeVisualizable.setTemperatureOn(showTemperature);
          edgeVisualizable.setCrossSectionOn(showCrossSectionId);
          elementLoadVisualizable.setIsOn(showElementLoads);

          DrawingArea da = ((IView) intFrame.getView()).getDrawingArea();
          da.recompose();
          da.display();
        }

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
    vId = vertexVisualizable.isLabelOn();
    vSel = vertexVisualizable.isSelectable();
    vMark = vertexVisualizable.getMarkSize();
    vCoords = vertexVisualizable.isCoordsOn();
    vFontSize = vertexVisualizable.getFontOpenGl();
    vColorUs = vertexVisualizable.getColor();
    vColorS = selectionVisualizable.getVertexSelectedColor();

    eOn = edgeVisualizable.isOn();
    eId = edgeVisualizable.isLabelOn();
    eSel = edgeVisualizable.isSelectable();
    eWidth = edgeVisualizable.getWidth();
    eControl = vertexVisualizable.isCtrlPtsOn();
    eFontSize = edgeVisualizable.getFontOpenGl();
    eColorUs = edgeVisualizable.getColor();
    eColorS = selectionVisualizable.getEdgeSelectedColor();

    fOn = faceVisualizable.isOn();
    fId = faceVisualizable.isLabelOn();
    fSel = faceVisualizable.isSelectable();
    fOpaque = faceVisualizable.isOpaqueColors();
    fTransparencyValue = faceVisualizable.getIntensity();
    fFontSize = faceVisualizable.getFontOpenGl();
    fColorUs = faceVisualizable.getColor();
    fColorS = selectionVisualizable.getFaceSelectedColor();

    showRestraints = restraintsVisualizable.isOn();
    showSprings = springsVisualizable.isOn();
    showPreDisp = preDisplacementsVisualizable.isOn();
    showNodalLoads = nodalLoadVisualizable.isOn();

    showReleases = releasesVisualizable.isOn();
    showTemperature = edgeVisualizable.isTemperatureOn();
    showCrossSectionId = edgeVisualizable.isCrossSectionOn();
    showElementLoads = elementLoadVisualizable.isOn();
  }

  /**
   * @param e the ActionEvent e.
   */
  public void actionPerformed(ActionEvent e) {
  }

  /**
   * Sets the dimensions for the components.
   * 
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
