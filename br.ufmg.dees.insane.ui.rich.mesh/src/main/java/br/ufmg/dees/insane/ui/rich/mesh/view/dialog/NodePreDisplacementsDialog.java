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
package br.ufmg.dees.insane.ui.rich.mesh.view.dialog;

import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;

import br.ufmg.dees.insane.commons.dialogs.SimpleDialog;
import br.ufmg.dees.insane.model.prep.mesh.MeshPrepModel;
import br.ufmg.dees.insane.model.prep.mesh.node.MeshNode;
import br.ufmg.dees.insane.ui.rich.mesh.view.InternalInterfaceMesh;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;

/**
 * This class represents a dialog to sets nodal attributes (PreDisplacements).
 * @author Flávio, Roque, Reginaldo.
 * @since April 2004
 * @version 12/09/2007
 */
public class NodePreDisplacementsDialog extends SimpleDialog {
	
	private static final long serialVersionUID = 1L;
	private InternalInterfaceMesh intFrame;
	private NumberFormat numberFormat;
	private String gAnlType;
	
	private DecimalField DxField;
	private DecimalField DyField;
	private DecimalField DzField;
	private DecimalField RxField;
	private DecimalField RyField;
	private DecimalField RzField;
	public double Dx;
	public double Dy;
	public double Dz;
	public double Rx;
	public double Ry;
	public double Rz;
	private MeshPrepModel meshModel;
	private MeshNode firstNode;
	
//*****************************************************************************
	
	public NodePreDisplacementsDialog(InternalInterfaceMesh parent, MeshNode no) 
	{
		intFrame = parent;
		meshModel = intFrame.getController().getMeshModel();
		gAnlType = meshModel.getGlobalAnalysisModel().getLabel();
		firstNode = no;
		
		setUpFormat();
		setUpFields();
		
		JPanel displacePane = new JPanel();
		displacePane.setPreferredSize(new Dimension(360, 280));
		displacePane.setLayout(new GridLayout(4,1,2,2));
		JPanel displaceDPane = new JPanel();
		displaceDPane.setLayout(new GridLayout(1,3,2,2));
		displacePane.add(displaceDPane);
		JPanel displaceValueDPane = new JPanel();
		displaceValueDPane.setLayout(new GridLayout(1,3,2,2));
		displacePane.add(displaceValueDPane);
		JPanel displaceRPane = new JPanel();
		displaceRPane.setLayout(new GridLayout(1,3,2,2));
		displacePane.add(displaceRPane);
		JPanel displaceValueRPane = new JPanel();
		displaceValueRPane.setLayout(new GridLayout(1,3,2,2));
		displacePane.add(displaceValueRPane);
		
		displaceDPane.add(new JLabel( new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/DisplaceDx64.gif")) ));
		displaceDPane.add(new JLabel( new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/DisplaceDy64.gif")) ));
		displaceDPane.add(new JLabel( new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/DisplaceDz64.gif")) ));
		displaceRPane.add(new JLabel( new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/DisplaceRx64.gif")) ));
		displaceRPane.add(new JLabel( new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/DisplaceRy64.gif")) ));
		displaceRPane.add(new JLabel( new ImageIcon(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/DisplaceRz64.gif")) ));
		
		JPanel displaceDxPane = new JPanel();
		JPanel displaceDyPane = new JPanel();
		JPanel displaceDzPane = new JPanel();
		JPanel displaceRxPane = new JPanel();
		JPanel displaceRyPane = new JPanel();
		JPanel displaceRzPane = new JPanel();
		
		displaceDxPane.add(new JLabel("Dx:"));
		displaceDyPane.add(new JLabel("Dy:"));
		displaceDzPane.add(new JLabel("Dz:"));
		displaceRxPane.add(new JLabel("Rx:"));
		displaceRyPane.add(new JLabel("Ry:"));
		displaceRzPane.add(new JLabel("Rz:"));
		
		displaceDxPane.add(DxField);
		displaceDyPane.add(DyField);
		displaceDzPane.add(DzField);
		displaceRxPane.add(RxField);
		displaceRyPane.add(RyField);
		displaceRzPane.add(RzField);
		
		displaceValueDPane.add(displaceDxPane);
		displaceValueDPane.add(displaceDyPane);
		displaceValueDPane.add(displaceDzPane);
		displaceValueRPane.add(displaceRxPane);
		displaceValueRPane.add(displaceRyPane);
		displaceValueRPane.add(displaceRzPane);
		
		if (gAnlType.equals("PlaneFrame")) {
			DzField.setEnabled(false);
			RxField.setEnabled(false);
			RyField.setEnabled(false);
		}
		else if (gAnlType.equals("PlaneTruss")) {
			DzField.setEnabled(false);
			RxField.setEnabled(false);
			RyField.setEnabled(false);
			RzField.setEnabled(false);
		}
		else if (gAnlType.equals("Beam")) {
			DxField.setEnabled(false);
			DzField.setEnabled(false);
			RxField.setEnabled(false);
			RyField.setEnabled(false);
		}
		else if (gAnlType.equals("Grid")) {
			DxField.setEnabled(false);
			DzField.setEnabled(false);
			RyField.setEnabled(false);
		}
		
		setPane(displacePane);
	}
	
//*****************************************************************************
	
    public int showDialog() {
        return super.showDialog(intFrame, "Set Nodal Pre-Displacements");
    }
	
//*****************************************************************************
	
	/**
	 * This method is executed on OK button click.
	 */
	public void approvedPerform() {
		try {
			Dx = DxField.getValue();
			Dy = DyField.getValue();
			Dz = DzField.getValue();
			Rx = RxField.getValue();
			Ry = RyField.getValue();
			Rz = RzField.getValue();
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
		numberFormat.setMinimumFractionDigits(3);
		numberFormat.setMaximumFractionDigits(8);
	}
	
//*****************************************************************************
	
	/**
	 * Sets up fields
	 */
	private void setUpFields()
	{
		if (this.intFrame.getController().getSelection().size() == 1 )
		{
			DoublePointValues dpv = (DoublePointValues)firstNode.getNodeValues(MeshNode.PRE_STATE_VARIABLE);
			
			DxField = new DecimalField(dpv.getDoublePointValue(0), 7, numberFormat);
			DyField = new DecimalField(dpv.getDoublePointValue(1), 7, numberFormat);
			DzField = new DecimalField(dpv.getDoublePointValue(2), 7, numberFormat);
			RxField = new DecimalField(dpv.getDoublePointValue(3), 7, numberFormat);
			RyField = new DecimalField(dpv.getDoublePointValue(4), 7, numberFormat);
			RzField = new DecimalField(dpv.getDoublePointValue(5), 7, numberFormat);
			
		} 
		else 
		{
			
			DxField = new DecimalField(0, 7, numberFormat);
			DyField = new DecimalField(0, 7, numberFormat);
			DzField = new DecimalField(0, 7, numberFormat);
			RxField = new DecimalField(0, 7, numberFormat);
			RyField = new DecimalField(0, 7, numberFormat);
			RzField = new DecimalField(0, 7, numberFormat);
			
		}
	}
	
//*****************************************************************************
}
