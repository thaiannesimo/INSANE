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

package br.ufmg.dees.insane.xyzPlotJOGL.view.dialog;

import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;

import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.filechooser.FileNameExtensionFilter;

import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.util.plotModel.PlotModel;
import br.ufmg.dees.insane.xyzPlotJOGL.view.InternalInterfaceXYZPlotJOGL;

/** */
public class OpenSequenceFiles extends JFrame implements ActionListener {

	private static final long serialVersionUID = 1L;

	private static String mainFolderS = "D:\\FILIPE\\DOCUMENTS\\RESULTS\\";
	private static String mainFolderM = "D:\\FILIPE\\DOCUMENTS\\RESULTS\\";

	private JMenuBar myMenuBar;
	private JMenu myMenuFile;
	private JMenuItem myItemOpenS;
	private JMenuItem myItemOpenM;
	
	private InsaneInterface parent;

	
	public OpenSequenceFiles(InsaneInterface parent) {
		this.parent = parent;
	}
	
	/** */
	public void init() {

		this.setSize(300, 150);		
		this.setLocationRelativeTo(null);
		myMenuBar = new JMenuBar();
		myMenuFile = new JMenu("File");
		myItemOpenS = new JMenuItem("Open Sequences");
		myItemOpenM = new JMenuItem("Open MaxValues");
		myMenuBar.add(myMenuFile);
		myMenuFile.add(myItemOpenS);
		myMenuFile.add(myItemOpenM);
		myItemOpenS.addActionListener(this);
		myItemOpenM.addActionListener(this);
		this.setJMenuBar(myMenuBar);

	}

	
	public void actionPerformed(ActionEvent e) {


		if (e.getSource() == myItemOpenS) {

			String filename = File.separator + mainFolderS;
			JFileChooser fc = new JFileChooser(new File(filename));
			fc.setFileFilter(new FileNameExtensionFilter("Text Files", "txts"));
			fc.setPreferredSize(new Dimension(900, 500));

			fc.showOpenDialog(this);

			if (fc.getSelectedFile() != null) {
				File selFile = fc.getSelectedFile();
				String name = selFile.getName().replaceFirst("[.][^.]+$", "");
				mainFolderS = selFile.getAbsolutePath();

				try {

					FileInputStream fstream = new FileInputStream(selFile);
					DataInputStream in = new DataInputStream(fstream);
					BufferedReader br = new BufferedReader(new InputStreamReader(in));
					StringBuffer contents = new StringBuffer();
					
					String text = "";
					while ((text = br.readLine()) != null) { contents.append(text).append(System.getProperty("line.separator")); }			
					in.close();

					// Creating a XYPLot
					PlotModel model = PlotModelCreator.createPlotModelSequences(contents.toString());
					
					InternalInterfaceXYZPlotJOGL xyPlotIntFrame = new InternalInterfaceXYZPlotJOGL();
					xyPlotIntFrame.setModel(model);
					xyPlotIntFrame.validate();
					xyPlotIntFrame.show();
					xyPlotIntFrame.setTitle("Values for: " + name);	
					
					parent.addInternalFrame(xyPlotIntFrame);
				
				} catch (Exception e1) {
					System.err.println("Error: " + e1.getMessage());
				}			
			}
		}


		if (e.getSource() == myItemOpenM) {

			String filename = File.separator + mainFolderM;
			JFileChooser fc = new JFileChooser(new File(filename));
			fc.setFileFilter(new FileNameExtensionFilter("Text Files", "txtm"));
			fc.setPreferredSize(new Dimension(900, 500));

			fc.showOpenDialog(this);

			if (fc.getSelectedFile() != null) {
				File selFile = fc.getSelectedFile();
				String name = selFile.getName().replaceFirst("[.][^.]+$", "");
				mainFolderM = selFile.getAbsolutePath();

				try {

					FileInputStream fstream = new FileInputStream(selFile);
					DataInputStream in = new DataInputStream(fstream);
					BufferedReader br = new BufferedReader(new InputStreamReader(in));
					StringBuffer contents = new StringBuffer();
					
					String text = "";
					while ((text = br.readLine()) != null) { contents.append(text).append(System.getProperty("line.separator")); }			
					in.close();

					
					// Creating a XYPLot
					PlotModel model = PlotModelCreator.createPlotModelMaxValues(contents.toString());
					
					InternalInterfaceXYZPlotJOGL xyPlotIntFrame = new InternalInterfaceXYZPlotJOGL();
					xyPlotIntFrame.setModel(model);
					xyPlotIntFrame.validate();
					xyPlotIntFrame.show();
					xyPlotIntFrame.setTitle("Values for: " + name);	
					
					parent.addInternalFrame(xyPlotIntFrame);
					
				} catch (Exception e1) {
					System.err.println("Error: " + e1.getMessage());
				}			
			}
		}

	}

	public InsaneInterface getParent() {
		return parent;
	}

	public void setParent(InsaneInterface parent) {
		this.parent = parent;
	}



}
