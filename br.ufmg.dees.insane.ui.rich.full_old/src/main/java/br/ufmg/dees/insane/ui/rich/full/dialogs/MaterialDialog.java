/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2005
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
* 
* Author's email :    insane@dees.ufmg.br
* Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.ui.rich.full_old.dialogs;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import br.ufmg.dees.insane.commons.dialogs.DecimalField;
import br.ufmg.dees.insane.commons.dialogs.SimpleDialog;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.ModelState;
import br.ufmg.dees.insane.model.disc.element.FrameElement;
import br.ufmg.dees.insane.model.disc.fem.FemModel;
import br.ufmg.dees.insane.ui.rich.full_old.InsaneInternalInterface;

/**
 * A class representing creation dialog on screen.
 * For example:
 * <pre>
 *    MaterialDialog dgl = new MaterialDialog(parent);
 *    dgl.pack();
 * </pre>
 *
 * @author Fonseca, Flavio & Pitangueira, Roque
 * @see gui.InsaneInternalInterface
 * @since August 2004
 */
public final class MaterialDialog extends SimpleDialog {
	
	private static final long serialVersionUID = 1L;
	private InsaneInternalInterface parent;
	private NumberFormat numberFormat;
	private NumberFormat numberFormat2;
	private CardLayout cardManager = new CardLayout();
	private FemModel fmodel;
	private ModelState state;
	
	private JPanel matButPane = new JPanel();
	private boolean matNewPressed = false;
	private String[] matLabelList;
	private JComboBox matListCombo = new JComboBox();
	private JButton matNewButton = new JButton();
	private JButton matModButton = new JButton();
	private JButton matOkButton = new JButton();
	private JButton matCancButton = new JButton();
	private JTextField matLabelField = new JTextField();
	private DecimalField matEField;
	private DecimalField matGField;
	private DecimalField matPoissonField;
	private DecimalField matThermalField;
	public String matLabel;
	
	private JTextField materialColorField = new JTextField();
	private JButton chooseMaterialColor = new JButton();
	
	public boolean modified = false;
	private String svdLabel = "";
	private double svdElasticity = 0;
	private double svdG = 0;
	private double svdPoisson = 0;
	private double svdThermalCoeff = 0;
	
	//*****************************************************************************
	
	/**
	 * Constructor method, calling super with the especific title.
	 *
	 * @param parent The parent of the class.
	 * @see gui.InsaneInternalInterface
	 */
	public MaterialDialog(InsaneInternalInterface parent) {
		this.parent = parent;
		state = parent.getModelState();
		fmodel = parent.getModel().getDiscreteModel();
		
		matNewButton.setText(parent.getResourceBundle().getString("gNewButton"));
		matModButton.setText(parent.getResourceBundle().getString("gModifyButton"));
		matOkButton.setText(parent.getResourceBundle().getString("gOkButton"));
		matCancButton.setText(parent.getResourceBundle().getString("gCancelButton"));
		chooseMaterialColor.setText(parent.getResourceBundle().getString("gChooseButton"));
		
		setUpMaterialsList();
		setUpMaterialsCombo();
		
		setUpFormat();
		setUpFields();
		
		//Setting subpanel material
		JPanel materialPane = new JPanel();
		materialPane.setLayout(new BoxLayout(materialPane, BoxLayout.Y_AXIS));
        materialPane.setMaximumSize(new Dimension(500,155));
		materialPane.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createTitledBorder(parent.getResourceBundle().getString("dMatDialog01")),
			BorderFactory.createEmptyBorder(2,2,2,2)));
		
		matListCombo.setMaximumSize(new Dimension(150,26));
		matListCombo.setPreferredSize(new Dimension(150,26));
		matListCombo.setMinimumSize(new Dimension(150,26));
		matListCombo.setSize(new Dimension(150,26));
		matLabelField.setMaximumSize(new Dimension(150,26));
		matNewButton.setMaximumSize(new Dimension(90,26));
		matModButton.setMaximumSize(new Dimension(90,26));
		matOkButton.setMaximumSize(new Dimension(90,26));
		matCancButton.setMaximumSize(new Dimension(90,26));
		
		matListCombo.setMaximumRowCount(5);
		
		matListCombo.addItemListener(new MatComboListener());
		matNewButton.addActionListener(new MatNewListener());
		matModButton.addActionListener(new MatModListener());
		matOkButton.addActionListener(new MatOkListener());
		matCancButton.addActionListener(new MatCancListener());
		matGField.addFocusListener(new MatGListener());
		matPoissonField.addFocusListener(new MatPoissonListener());
		
		matEField.setEditable(false);
		matGField.setEditable(false);
		matPoissonField.setEditable(false);
		matThermalField.setEditable(false);
		
		JPanel matBut1Pane = new JPanel();
		matBut1Pane.setLayout(new GridLayout(1,2,2,2));
		matBut1Pane.add(matListCombo);
		JPanel matBut1aPane = new JPanel();
		matBut1aPane.setLayout(new GridLayout(1,2,2,0));
		matBut1aPane.add(matNewButton);
		matBut1aPane.add(matModButton);
		matBut1Pane.add(matBut1aPane);
		
		JPanel matBut2Pane = new JPanel();
		matBut2Pane.setLayout(new GridLayout(1,2,2,2));
		matBut2Pane.add(matLabelField);
		JPanel matBut2aPane = new JPanel();
		matBut2aPane.setLayout(new GridLayout(1,2,2,0));
		matBut2aPane.add(matOkButton);
		matBut2aPane.add(matCancButton);
		matBut2Pane.add(matBut2aPane);
		
		matButPane.setLayout(cardManager);
		matButPane.add(matBut1Pane, "matCombo");
		matButPane.add(matBut2Pane, "matLabel");
		
		JPanel matPropPane = new JPanel();
		matPropPane.setLayout(new GridLayout(2,2,2,2));
		
		JPanel matEPane = new JPanel();
		JPanel matGPane = new JPanel();
		JPanel matPoissonPane = new JPanel();
		JPanel matThermalPane = new JPanel();
		
		matEPane.add(new JLabel("E:"));
		matEPane.add(matEField);
		matGPane.add(new JLabel("G:"));
		matGPane.add(matGField);
		matPoissonPane.add(new JLabel(" \u03BD:"));
		matPoissonPane.add(matPoissonField);
		matThermalPane.add(new JLabel("\u03B1:"));
		matThermalPane.add(matThermalField);
		matPropPane.add(matEPane);
		matPropPane.add(matGPane);
		matPropPane.add(matPoissonPane);
		matPropPane.add(matThermalPane);
		
		materialPane.add(matButPane);
		materialPane.add(matPropPane);
		
		materialPane.add(new JLabel(parent.getResourceBundle().getString("dMatDialog12")));
        materialColorField.setEditable(false);
        materialColorField.setBackground(state.lineColor);
        materialPane.add(materialColorField);
        materialPane.add(chooseMaterialColor);
        chooseMaterialColor.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                MaterialColorActionPerformed(e);
            }
        } );
		
		setPane(materialPane);
		
    }
	
//*****************************************************************************
	
    public int showDialog() {
    	return super.showDialog(parent, parent.getResourceBundle().getString("dMatDialog02"));
    }
	
//*****************************************************************************
	
	/**
	 * This method is executed on OK button click.
	 */
	public void approvedPerform() {
		
		try {
			state.lineColor = materialColorField.getBackground();
			int matIndex = matListCombo.getSelectedIndex();
			if (matIndex>0)
				matLabel = ((LinearElasticIsotropic)fmodel.getMaterialsList().get(matIndex-1)).getLabel();
			else matLabel = null;
			
		} catch (Exception e) {
			Toolkit.getDefaultToolkit().beep();
			this.setVisible(false);
		}
	}
	
//*****************************************************************************
	
	/**
	 * Sets up the number formater
	 */
	private void setUpFormat() {
		numberFormat = (DecimalFormat)NumberFormat.getNumberInstance(Locale.UK);
		numberFormat.setMinimumFractionDigits(parent.getModelState().getPrecision());
		numberFormat.setMaximumFractionDigits(8);
		
		numberFormat2 = (DecimalFormat)NumberFormat.getNumberInstance(Locale.UK);
		numberFormat2.setMinimumFractionDigits(parent.getModelState().getPrecision());
		numberFormat2.setMaximumFractionDigits(parent.getModelState().getPrecision());
	}
	
//*****************************************************************************
	
	/**
	 * Sets up fields
	 */
	private void setUpFields() {
		
		if (this.parent.getController().getSelection().size() == 1 ) {
			
			FrameElement elm = (FrameElement)this.parent.getController().getSelection().get(0);
			
			String str;
			
			//Setting material fields
			if (elm.getMaterial() != null)
				str = elm.getMaterial().getLabel();
			else str = "";
			int num = fmodel.getNumberOfMaterials();
			int matIndex = 0;
			for (int i=0; i<num; i++) {
				if (str.equals(matLabelList[i+1]))
					matIndex = i+1;
			}
			matListCombo.setSelectedIndex(matIndex);
			try {
			    LinearElasticIsotropic mat = (LinearElasticIsotropic)elm.getMaterial();
				matEField = new DecimalField(mat.getMaterialValues(mat.ELASTICITY).doubleValue(), 7, numberFormat);
				matGField = new DecimalField(mat.getMaterialValues(mat.SHEAR_MODULUS).doubleValue(), 7, numberFormat);
				matPoissonField = new DecimalField(mat.getMaterialValues(mat.POISSON).doubleValue(), 7, numberFormat);
				matThermalField = new DecimalField(mat.getMaterialValues(mat.THERMAL_COEFF).doubleValue(), 7, numberFormat);
				materialColorField.setBackground(mat.getColor());
								
			} catch (Exception e) {
				matEField = new DecimalField(0, 7, numberFormat);
				matGField = new DecimalField(0, 7, numberFormat);
				matPoissonField = new DecimalField(0, 7, numberFormat);
				matThermalField = new DecimalField(0, 7, numberFormat);
				materialColorField.setBackground(materialColorField.getBackground());
				matEField.setText(" ");
				matGField.setText(" ");
				matPoissonField.setText(" ");
				matThermalField.setText(" ");
				matModButton.setEnabled(false);
			}
			
		} else {
			
			//Setting material fields
			matEField = new DecimalField(0, 7, numberFormat);
			matGField = new DecimalField(0, 7, numberFormat);
			matPoissonField = new DecimalField(0, 7, numberFormat);
			matThermalField = new DecimalField(0, 7, numberFormat);
			materialColorField.setBackground(materialColorField.getBackground());
			matListCombo.setSelectedIndex(0);
			matEField.setText(" ");
			matGField.setText(" ");
			matPoissonField.setText(" ");
			matThermalField.setText(" ");
			matModButton.setEnabled(false);
			
		}
		
	}
	
//*****************************************************************************
	
	public void setUpMaterialsList() {
		
		int num = fmodel.getNumberOfMaterials();
		
		if (num > 0) {
			matLabelList = new String[num+1];
			matLabelList[0] = "----- " + parent.getResourceBundle().getString("dMatDialog03") + " -----";
			for (int i=0; i<num; i++)
				matLabelList[i+1] = ((Material)parent.getModel().getDiscreteModel().getMaterialsList().get(i)).getLabel();
		}else {
			matLabelList = new String[1];
			matLabelList[0] = "----- " + parent.getResourceBundle().getString("dMatDialog04") + " -----";
		}
		
	}
	
//*****************************************************************************
	
	public void setUpMaterialsCombo() {
		
		matListCombo.removeAllItems();
		for (int i=0; i<matLabelList.length; i++)
			matListCombo.addItem(matLabelList[i]);
		
	}
	
//*****************************************************************************
	
	/** Private inner class to handle button events. */
	private class MatComboListener implements ItemListener {
		public void itemStateChanged(ItemEvent evt) {
			
			int index = matListCombo.getSelectedIndex();
			
			if (index > 0 ) {
				
				LinearElasticIsotropic material = (LinearElasticIsotropic)fmodel.getMaterialsList().get(index-1);
				
				matEField.setValue(material.getMaterialValues(material.ELASTICITY).doubleValue());
				matGField.setValue(material.getMaterialValues(material.SHEAR_MODULUS).doubleValue());
				matPoissonField.setValue(material.getMaterialValues(material.POISSON).doubleValue());
				matThermalField.setValue(material.getMaterialValues(material.THERMAL_COEFF).doubleValue());
				matModButton.setEnabled(true);
				materialColorField.setBackground(material.getColor());
			} else {
				
				matEField.setText(" ");
				matGField.setText(" ");
				matPoissonField.setText(" ");
				matThermalField.setText(" ");
				materialColorField.setBackground(materialColorField.getBackground());
				
				matModButton.setEnabled(false);
				
			}
			
		}
	}
	
//*****************************************************************************
	
	/** Private inner class to handle button events. */
	private class MatNewListener implements ActionListener {
		public void actionPerformed(ActionEvent evt) {
			
			cardManager.show(matButPane, "matLabel");
			setButtonsEnabled(false);
			
			svdLabel = "";
			svdElasticity = 0;
			svdG = 0;
			svdPoisson = 0;
			svdThermalCoeff = 0;
			
			matEField.setEditable(true);
			matGField.setEditable(true);
			matPoissonField.setEditable(true);
			matThermalField.setEditable(true);
			
			int index = fmodel.getNumberOfIsotropicMaterials() +1;
			matLabelField.setText(parent.getResourceBundle().getString("dMatDialog05") + " " + index);
			matEField.setValue(0);
			matGField.setValue(0);
			matPoissonField.setValue(0);
			matThermalField.setValue(0);
			
			matNewPressed = true;
			
		}
	}
	
//*****************************************************************************
	
	/** Private inner class to handle button events. */
	private class MatModListener implements ActionListener {
		public void actionPerformed(ActionEvent evt) {
			
			cardManager.show(matButPane, "matLabel");
			setButtonsEnabled(false);
			
			svdLabel = matLabelField.getText();
			svdElasticity = matEField.getValue();
			svdG = matGField.getValue();
			svdPoisson = matPoissonField.getValue();
			svdThermalCoeff = matThermalField.getValue();
			
			matEField.setEditable(true);
			matGField.setEditable(true);
			matPoissonField.setEditable(true);
			matThermalField.setEditable(true);
			matLabelField.setText(matLabelList[matListCombo.getSelectedIndex()]);
			
		}
	}
	
//*****************************************************************************
	
	/** Private inner class to handle button events. */
	private class MatOkListener implements ActionListener {
		public void actionPerformed(ActionEvent evt) {
			
			boolean existentLabel = false;
			for (int i=0; i<matLabelList.length; i++) {
				if (matLabelList[i].equals(matLabelField.getText()))
					existentLabel=true;
			}
			
			if (matLabelField.getText().equals(" ") || matLabelField.getText().equals("")) {
				JOptionPane.showMessageDialog(parent,
					parent.getResourceBundle().getString("dMatDialog06"),
					parent.getResourceBundle().getString("cmError"), JOptionPane.ERROR_MESSAGE);
			
			} else if (existentLabel && matNewPressed) {
				JOptionPane.showMessageDialog(parent,
					parent.getResourceBundle().getString("dMatDialog07"),
					parent.getResourceBundle().getString("cmError"), JOptionPane.ERROR_MESSAGE);
				
			} else {
				
				double e = matEField.getValue();
				double g = matGField.getValue();
				double p = matPoissonField.getValue();
				double t = matThermalField.getValue();
				Color c = materialColorField.getBackground();
				
				double g2 = e / (2*(1+p));
				if (e<0 || g<0 || p<0 || t<0) {
					
					JOptionPane.showMessageDialog(parent,
						parent.getResourceBundle().getString("dMatDialog08"),
						parent.getResourceBundle().getString("cmError"), JOptionPane.ERROR_MESSAGE);
					
					if (e<0) {
						matEField.setValue(0);
						matEField.setText(parent.getResourceBundle().getString("gmInvalidData"));
					}
					if (g<0) {
						matGField.setValue(0);
						matGField.setText(parent.getResourceBundle().getString("gmInvalidData"));
					}
					if (p<0) {
						matPoissonField.setValue(0);
						matPoissonField.setText(parent.getResourceBundle().getString("gmInvalidData"));
					}
					if (t<0) {
						matThermalField.setValue(0);
						matThermalField.setText(parent.getResourceBundle().getString("gmInvalidData"));
					}
					
				} else if ( Math.abs(g2-g) > 0.01 && (g!=0 && p!=0)) {
					
					JOptionPane.showMessageDialog(parent,
						parent.getResourceBundle().getString("dMatDialog09")+ "\n          G \u2260 E \u00f7 [2 * (1 + \u03BD)]",
						parent.getResourceBundle().getString("cmError"), JOptionPane.ERROR_MESSAGE);
					
				} else {
					
					cardManager.show(matButPane, "matCombo");
					setButtonsEnabled(true);
					
					matEField.setEditable(false);
					matGField.setEditable(false);
					matPoissonField.setEditable(false);
					matThermalField.setEditable(false);
					
					if (!svdLabel.equals(matLabelField.getText()))
						modified = true;
					if (svdElasticity != matEField.getValue())
						modified = true;
					if (svdPoisson != matPoissonField.getValue())
						modified = true;
					if (svdG != matGField.getValue())
						modified = true;
					if (svdThermalCoeff != matThermalField.getValue())
						modified = true;
					
					LinearElasticIsotropic material = new LinearElasticIsotropic();
					
					if (matNewPressed) {
						material.setLabel(matLabelField.getText());
						material.setMaterialValues(material.ELASTICITY,e);
						material.setMaterialValues(material.SHEAR_MODULUS,g);
						material.setMaterialValues(material.POISSON,p);
						material.setMaterialValues(material.THERMAL_COEFF,t);
						material.setColor(c);
						fmodel.add(material);
						matNewPressed = false;
					
					} else {
						int index = matListCombo.getSelectedIndex();
						material = (LinearElasticIsotropic)fmodel.getMaterialsList().get(index-1);
						material.setLabel(matLabelField.getText());
						material.setMaterialValues(material.ELASTICITY,e);
						material.setMaterialValues(material.SHEAR_MODULUS,g);
						material.setMaterialValues(material.POISSON,p);
						material.setMaterialValues(material.THERMAL_COEFF,t);
						material.setColor(c);
					}
					
					setUpMaterialsList();
					setUpMaterialsCombo();
					
					int j=0;
					for (int i=0; i<matLabelList.length; i++) {
						if (matLabelList[i].equals(material.getLabel()))
							j=i;
					}
					
					matListCombo.setSelectedIndex(j);
					
				}
			}
		}
	}
	
//*****************************************************************************
	
	/** Private inner class to handle button events. */
	private class MatCancListener implements ActionListener {
		public void actionPerformed(ActionEvent evt) {
			
			cardManager.show(matButPane, "matCombo");
			setButtonsEnabled(true);
			
			matEField.setEditable(false);
			matGField.setEditable(false);
			matPoissonField.setEditable(false);
			matThermalField.setEditable(false);
			
			int index = matListCombo.getSelectedIndex();
			
			if (index==0) {
				matEField.setText("");
				matGField.setText("");
				matPoissonField.setText("");
				matThermalField.setText("");
				
			} else {
			    LinearElasticIsotropic material = (LinearElasticIsotropic)fmodel.getMaterialsList().get(index-1);
				matEField.setValue(material.getMaterialValues(material.ELASTICITY).doubleValue());
				matGField.setValue(material.getMaterialValues(material.SHEAR_MODULUS).doubleValue());
				matPoissonField.setValue(material.getMaterialValues(material.POISSON).doubleValue());
				matThermalField.setValue(material.getMaterialValues(material.THERMAL_COEFF).doubleValue());
			}
			
			matNewPressed = false;
			
		}
	}
	
//*****************************************************************************
	
	/** Private inner class to handle button events. */
	private class MatGListener implements FocusListener {
		
		public void focusGained(FocusEvent evt) {}
		
		public void focusLost(FocusEvent evt) {
			double g = matGField.getValue();
			double e = matEField.getValue();
			double p = e / (2*g) - 1;
			if ( g!=0 && e!=0 && (p<0 || p>0.5)) {
				JOptionPane.showMessageDialog(parent,
					parent.getResourceBundle().getString("dMatDialog10") + " (\u03BD = " + numberFormat2.format(p) + ")",
					parent.getResourceBundle().getString("cmError"), JOptionPane.ERROR_MESSAGE);
				matGField.setValue(0);
				matGField.setText(parent.getResourceBundle().getString("gmInvalidData"));
			}
			if (p>=0 && p<=0.5 && e!=0) {
				matPoissonField.setValue(p);
				matPoissonField.setText(numberFormat2.format(p));
			}
		}
		
	}
	
//*****************************************************************************
	
	/** Private inner class to handle button events. */
	private class MatPoissonListener implements FocusListener {
		
		public void focusGained(FocusEvent evt) {}
		
		public void focusLost(FocusEvent evt) {
			double p = matPoissonField.getValue();
			if (p<0 || p>0.5) {
				JOptionPane.showMessageDialog(parent,
					parent.getResourceBundle().getString("dMatDialog11") + "n                          0.0 \u2264 \u03BD \u2264 0.5",
					parent.getResourceBundle().getString("cmError"), JOptionPane.ERROR_MESSAGE);
				matPoissonField.setValue(0);
				matPoissonField.setText(parent.getResourceBundle().getString("gmInvalidData"));
			} else {
				double e = matEField.getValue();
				if (e!=0) {
					double g = e / (2*(1+p));
					if (p>=0 && p<=0.5) {
						matGField.setValue(g);
						matGField.setText(numberFormat2.format(g));
					}
				}
			}
		}
		
	}
//*****************************************************************************
	
    private void MaterialColorActionPerformed(ActionEvent e) {
        materialColorField.setBackground(JColorChooser.showDialog(this, "Choose Material Color", materialColorField.getBackground()));
    }
	
//*****************************************************************************	
//*****************************************************************************
}

