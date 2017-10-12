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

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.commons.view.jogl.IView;
import br.ufmg.dees.insane.commons.view.jogl.ViewState;
import br.ufmg.dees.insane.ui.rich.postp.GeneralInternalInterfacePostp;
import br.ufmg.dees.insane.ui.rich.postp.view.DiagramVisualizable;
import br.ufmg.dees.insane.ui.rich.postp.view.PostpViewState;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * A class representing creation dialog on screen.<br>
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since september 2004
 */
public final class DeformedShapeScalesDialog extends JDialog {

  private static final long serialVersionUID = 1L;

  private ResourceBundle bundle;
  private InsaneInterface parent;
  private JPanel mainPane = new JPanel();

  private DecimalField xScaleField;
  private DecimalField yScaleField;
  private DecimalField zScaleField;

  private JButton viewButton;
  private JButton resetButton;
  private JButton okButton;
  private JButton cancelButton;
  private DiagramVisualizable diagramVisualizable;
  private NumberFormat numberFormat;

  /**
   * Constructor method, calling super with the especific title.
   * 
   * @param parent The parent of the class.
   * @param vs The view state
   */
  public DeformedShapeScalesDialog(InsaneInterface parent, ViewState vs) {
    this.bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.ui.rich.postp.langpack.UiRichPostp",
        parent.getLocale());
    this.setTitle(bundle.getString("dlgMeshStateScaleTitle"));

    Image ico = Toolkit.getDefaultToolkit()
        .getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
    this.setIconImage(ico);

    this.parent = parent;
    diagramVisualizable = ((PostpViewState) vs).getDiagramViewState();

    this.setSize(new Dimension(175, 225));
    this.setResizable(false);
    this.setAlwaysOnTop(true);
    this.setLocationRelativeTo(this.parent.getOwner());

    setUpFormat();

    okButton = new JButton(bundle.getString("dlgOK8"));
    cancelButton = new JButton(bundle.getString("dlgCancel8"));

    // Sets up the grid panel
    JPanel sPane = new JPanel();
    sPane.setLayout(new BoxLayout(sPane, BoxLayout.Y_AXIS));
    sPane.add(mainPane);
    mainPane.setLayout(new GridLayout(4, 2, 2, 2));
    mainPane.setMaximumSize(new Dimension(175, 150));
    mainPane.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createTitledBorder(bundle.getString("dlgMeshStateScaleBorder")),
        BorderFactory.createEmptyBorder(2, 2, 2, 2)));
    xScaleField = new DecimalField(diagramVisualizable.getDeformedScale()[0], 10, numberFormat);
    xScaleField.setCaretColor(Color.GREEN);
    xScaleField.setMaximumSize(new Dimension(75, 25));
    xScaleField.setPreferredSize(new Dimension(75, 25));
    xScaleField.setMinimumSize(new Dimension(75, 25));
    xScaleField.setSize(new Dimension(75, 25));
    xScaleField.setBackground(Color.BLACK);
    xScaleField.setForeground(Color.GREEN);
    xScaleField.setEditable(true);
    mainPane.add(new JLabel(bundle.getString("dlgMeshStateScaleXScale")));
    mainPane.add(xScaleField);
    yScaleField = new DecimalField(diagramVisualizable.getDeformedScale()[1], 10, numberFormat);
    yScaleField.setCaretColor(Color.GREEN);
    yScaleField.setMaximumSize(new Dimension(75, 25));
    yScaleField.setPreferredSize(new Dimension(75, 25));
    yScaleField.setMinimumSize(new Dimension(75, 25));
    yScaleField.setSize(new Dimension(75, 25));
    yScaleField.setBackground(Color.BLACK);
    yScaleField.setForeground(Color.GREEN);
    yScaleField.setEditable(true);
    mainPane.add(new JLabel(bundle.getString("dlgMeshStateScaleYScale")));
    mainPane.add(yScaleField);
    zScaleField = new DecimalField(diagramVisualizable.getDeformedScale()[2], 10, numberFormat);
    zScaleField.setCaretColor(Color.GREEN);
    zScaleField.setMaximumSize(new Dimension(75, 25));
    zScaleField.setPreferredSize(new Dimension(75, 25));
    zScaleField.setMinimumSize(new Dimension(75, 25));
    zScaleField.setSize(new Dimension(75, 25));
    zScaleField.setBackground(Color.BLACK);
    zScaleField.setForeground(Color.GREEN);
    zScaleField.setEditable(true);
    mainPane.add(new JLabel(bundle.getString("dlgMeshStateScaleZScale")));
    mainPane.add(zScaleField);
    viewButton = new JButton("  View  ");
    resetButton = new JButton("  Reset ");
    mainPane.add(viewButton);
    mainPane.add(resetButton);

    JPanel buttonPane = new JPanel();
    buttonPane.setLayout(new BoxLayout(buttonPane, BoxLayout.X_AXIS));

    viewButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        view();
      }
    });

    resetButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        reset();
      }
    });

    okButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        view();
        close();
      }
    });

    cancelButton.addActionListener(new ActionListener() {

      public void actionPerformed(ActionEvent event) {
        close();
      }
    });

    buttonPane.add(okButton);
    buttonPane.add(cancelButton);

    JPanel generalPane = new JPanel();
    generalPane.setLayout(new BoxLayout(generalPane, BoxLayout.Y_AXIS));
    generalPane.add(mainPane);
    generalPane.add(buttonPane);
    this.add(generalPane);
    this.setVisible(true);

  }

  /**
   * Close the diaog.
   */
  public void close() {
    this.dispose();
  }

  /**
   * Shoe the results.
   */
  public void view() {
    double[] deformedScale = new double[3];
    deformedScale[0] = this.xScaleField.getValue();
    deformedScale[1] = this.yScaleField.getValue();
    deformedScale[2] = this.zScaleField.getValue();
    diagramVisualizable.setDeformedScale(deformedScale);
    ((IView) ((GeneralInternalInterfacePostp) this.parent.getDesktop().getSelectedFrame()).getView()).getDrawingArea()
        .recompose();
  }

  /**
   * Reste the values.
   */
  public void reset() {
    this.xScaleField.setValue(1);
    this.yScaleField.setValue(1);
    this.zScaleField.setValue(1);
    double[] deformedScale = new double[3];
    deformedScale[0] = 1.0;
    deformedScale[1] = 1.0;
    deformedScale[2] = 1.0;
    diagramVisualizable.setDeformedScale(deformedScale);
    ((IView) ((GeneralInternalInterfacePostp) this.parent.getDesktop().getSelectedFrame()).getView()).getDrawingArea()
        .recompose();
  }

  // /**
  // * This method is executed on OK button click.
  // */
  // public void approvedPerform() {
  // try {
  // meshVisualizable.setXScale(this.xScaleField.getValue());
  // meshVisualizable.setYScale(this.yScaleField.getValue());
  // meshVisualizable.setZScale(this.zScaleField.getValue());
  // ((InternalInterfacePostp)
  // this.parent.getDesktop().getSelectedFrame()).getView().getDrawingArea().repaint();
  // } catch (Exception err) {
  // Toolkit.getDefaultToolkit().beep();
  // this.setVisible(false);
  // }
  // }

  /**
   * Sets the number formater.
   */
  private void setUpFormat() {
    numberFormat = NumberFormat.getNumberInstance(Locale.UK);
    numberFormat.setMaximumFractionDigits(3);
  }

}
