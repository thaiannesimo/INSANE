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
package br.ufmg.dees.insane.ui.rich.solution.view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import javax.swing.border.TitledBorder;

import br.ufmg.dees.insane.commons.view.ExtensionFileFilter;
import br.ufmg.dees.insane.commons.view.InsaneInterface;
import br.ufmg.dees.insane.persistence.PersistenceAsInsane;
import br.ufmg.dees.insane.persistence.PersistenceAsXML;
import br.ufmg.dees.insane.solution.EquilibriumPath;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.ui.rich.solution.ShowGraphic;
import br.ufmg.dees.insane.ui.rich.solution.ShowMeshState;
import br.ufmg.dees.insane.ui.rich.solution.ShowMeshValue;
import br.ufmg.dees.insane.ui.rich.solution.SolverClass;
import br.ufmg.dees.insane.ui.rich.solution.view.dialogs.SynchronizedSolverSettingsDialog;

/**
 * Solver Interface.
 * @author Samuel Penna
 */
public class SolverInterface extends JFrame {

	private static final long serialVersionUID = 1L;

	private JButton loadFileButton;
	private JButton saveToButton;
	private JButton syncButton;
	private JButton solveButton;
	private JButton closeButton;
	private JCheckBox synchronizedCheckBox;
	private JCheckBox binCheckBox;
	private JCheckBox xmlCheckBox;
	private JLabel synchronizedLabel;
	private JPanel loadPanel;
	private JPanel savePanel;
	private JPanel synchSolverPanel;
	private JPanel persistencePanel;
	private static JTextArea consoleTextArea;
	private JTextField loadPathTextField;
	private JTextField saveToPathTextField;
	private JFileChooser fileChooser = new JFileChooser();
	private final ExtensionFileFilter filter = new ExtensionFileFilter(new String[] { "xml" }, "XML Files");
	private String path;
	private String parentPath;
	private String name;
	private String savePath;
	private String saveName;
	private SynchronizedSettings synchSettings = new SynchronizedSettings();
	private PersistenceAsXML persistence = new PersistenceAsXML();
	private boolean isPathSet = false;
	private Thread t2 = new Thread();
	private final SolverInterface sInt = this; //Dumb way to make icon available to JFileChooser

	/**
	 * Creates new form InsaneInterface .
	 */
	public SolverInterface() {
		initComponents();
	}

	/**
	 * Inits components.
	 */
	private void initComponents() {
		this.setSize(new Dimension(755, 250));
		this.setMaximumSize(new Dimension(755, 250));
		this.setMinimumSize(new Dimension(755, 250));
		this.setPreferredSize(new Dimension(755, 250));
		this.setLocation(230, 200);
		this.setResizable(false);
		this.setTitle("INSANE SOLVER");
		this.toFront();

		Image ico = Toolkit.getDefaultToolkit().getImage(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane64.gif"));
		this.setIconImage(ico);

		loadPanel = new JPanel();
		savePanel = new JPanel();
		loadFileButton = new JButton();
		saveToButton = new JButton();
		loadPathTextField = new JTextField();
		saveToPathTextField = new JTextField();
		persistencePanel = new JPanel();
		synchSolverPanel = new JPanel();
		synchronizedCheckBox = new JCheckBox();
		binCheckBox = new JCheckBox();
		xmlCheckBox = new JCheckBox();
		syncButton = new JButton();
		synchronizedLabel = new JLabel();
		solveButton = new JButton();
		consoleTextArea = new JTextArea();
		closeButton = new JButton();

		getContentPane().setLayout(null);
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		// Load Panel
		loadPanel.setLayout(null);
		loadPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(150, 150, 150), 1), "Load", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", Font.PLAIN, 12), new Color(0, 0, 0)));

		loadFileButton.setText("Load File");
		loadFileButton.setFont(new Font("Arial", Font.PLAIN, 12));
		loadPanel.add(loadFileButton);
		loadFileButton.setBounds(10, 20, 90, 23);

		loadFileButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				persistence = new PersistenceAsXML();
				fileChooser = new JFileChooser();
				fileChooser.setFileFilter(filter);
				fileChooser.setFont(new Font("Arial", Font.PLAIN, 12));
				int retVal = fileChooser.showDialog(sInt, "Load File");
				if (retVal == JFileChooser.APPROVE_OPTION) {
					// Getting the file name
					String s = fileChooser.getSelectedFile().getName();

					// Getting the file extension
					String ext = new String();
					int i = s.lastIndexOf('.');
					if (i > 0 && i < s.length() - 1) {
						ext = s.substring(i + 1).toLowerCase();
					}
					// Comparing the extension
					if (!ext.equals("xml")) {
						s = s + ".xml";
						File file = fileChooser.getSelectedFile();
						// Changing the file in case of no good extensions
						fileChooser.setSelectedFile(new File(file.getParent() + File.separator + s));
					}
				}
				if (fileChooser.getSelectedFile() != null) {
					path = fileChooser.getSelectedFile().getAbsolutePath();
					parentPath = fileChooser.getSelectedFile().getParent();
					name = fileChooser.getSelectedFile().getName();
					saveToPathTextField.setText(parentPath);
					loadPathTextField.setText(path);
					try {
						persistence.fillInsaneFromFile(path);
					} catch (Exception e) {
						e.printStackTrace();
					}
				}

			}
		});

		loadPathTextField.setText("");
		loadPanel.add(loadPathTextField);
		loadPathTextField.setBounds(110, 20, 615, 25);

		getContentPane().add(loadPanel);
		loadPanel.setBounds(5, 2, 735, 60);

		// Save Panel
		savePanel.setLayout(null);
		savePanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(150, 150, 150), 1), "Save", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", Font.PLAIN, 12), new Color(0, 0, 0)));

		saveToButton.setText("Save To");
		saveToButton.setFont(new Font("Arial", Font.PLAIN, 12));
		savePanel.add(saveToButton);
		saveToButton.setBounds(10, 20, 90, 23);
		saveToButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				fileChooser = new JFileChooser();
				if (name != null) {
					String aux = name.replace(".xml", "");
					fileChooser.setSelectedFile(new File(aux));
				}
				fileChooser.setFont(new Font("Arial", Font.PLAIN, 12));
				int retVal = fileChooser.showDialog(sInt, "Set File");
				if (retVal == JFileChooser.APPROVE_OPTION) {
					// Getting the file name
					String s = fileChooser.getSelectedFile().getName();

					// Getting the file extension
					String ext = new String();
					int i = s.lastIndexOf('.');
					if (i > 0 && i < s.length() - 1) {
						ext = s.substring(i + 1).toLowerCase();
					}
					// Comparing the extension
					if (!ext.equals("xml")) {
						s = s + ".xml";
						File file = fileChooser.getSelectedFile();
						// Changing the file in case of no good extensions
						fileChooser.setSelectedFile(new File(file.getParent() + File.separator + s));
					}
				}
				if (fileChooser.getSelectedFile() != null) {
					savePath = fileChooser.getSelectedFile().getParent();
					saveName = fileChooser.getSelectedFile().getName();
					saveToPathTextField.setText(savePath);
					if (savePath != "") {
						isPathSet = true;
					}
				}
			}
		});

		saveToPathTextField.setText("");
		savePanel.add(saveToPathTextField);
		saveToPathTextField.setBounds(110, 20, 615, 25);

		getContentPane().add(savePanel);
		savePanel.setBounds(5, 60, 735, 60);

		// Persistence panel
		persistencePanel.setLayout(null);
		persistencePanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(150, 150, 150), 1), "Set Persistence", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 12), new Color(0, 0, 0)));
		persistencePanel.setSize(new Dimension(220, 60));
		persistencePanel.setMaximumSize(new Dimension(220, 60));
		persistencePanel.setMinimumSize(new Dimension(220, 60));
		persistencePanel.setPreferredSize(new Dimension(220, 60));

		binCheckBox.setText("as Binary Object");
		binCheckBox.setFont(new Font("Arial", 0, 12));
		binCheckBox.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		binCheckBox.setMargin(new Insets(0, 0, 0, 0));
		persistencePanel.add(binCheckBox);
		binCheckBox.setSelected(true);
		binCheckBox.setBounds(10, 25, 120, 20);

		xmlCheckBox.setText("XML persistence");
		xmlCheckBox.setFont(new Font("Arial", 0, 12));
		xmlCheckBox.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		xmlCheckBox.setMargin(new java.awt.Insets(0, 0, 0, 0));
		persistencePanel.add(xmlCheckBox);
		xmlCheckBox.setSelected(true);
		xmlCheckBox.setBounds(135, 25, 115, 20);

		getContentPane().add(persistencePanel);
		persistencePanel.setBounds(5, 120, 255, 60);

		// Synchronized Panel
		synchSolverPanel.setLayout(null);
		synchSolverPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(150, 150, 150), 1), "Synchronized Settings", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", Font.PLAIN, 12), new Color(0, 0, 0)));

		ActionListener synchronizedeList = new SynchronizedCheckBoxListener();
		synchronizedCheckBox.addActionListener(synchronizedeList);

		synchronizedCheckBox.setText("Synchronized On/Off");
		synchronizedCheckBox.setFont(new Font("Arial", Font.PLAIN, 12));
		synchronizedCheckBox.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		synchronizedCheckBox.setMargin(new Insets(0, 0, 0, 0));
		synchSolverPanel.add(synchronizedCheckBox);
		synchronizedCheckBox.setBounds(10, 20, 150, 25);

		syncButton.setText("Settings");
		syncButton.setEnabled(false);
		syncButton.setFont(new Font("Arial", Font.PLAIN, 12));
		synchSolverPanel.add(syncButton);
		syncButton.setBounds(375, 20, 90, 25);
		syncButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				synchronizedSettings();
			}
		});

		synchronizedLabel.setText("Synchronized Settings:");
		synchronizedLabel.setFont(new Font("Arial", Font.PLAIN, 12));
		synchSolverPanel.add(synchronizedLabel);
		synchronizedLabel.setBounds(225, 20, 135, 25);

		getContentPane().add(synchSolverPanel);
		synchSolverPanel.setBounds(265, 120, 475, 60);

		// Buttons Solve and Close
		solveButton.setText("Solve");
		solveButton.setFont(new Font("Arial", Font.PLAIN, 12));
		getContentPane().add(solveButton);
		solveButton.setBounds(272, 190, 100, 23);
		solveButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				if (!isPathSet) {
					savePath = parentPath;
					saveName = name;
				}
				if (!binCheckBox.isSelected() && !xmlCheckBox.isSelected()) {
					binCheckBox.setSelected(true);
				} else {
					solve();
				}
			}
		});

		closeButton.setText("Close");
		closeButton.setFont(new Font("Arial", Font.PLAIN, 12));
		getContentPane().add(closeButton);
		closeButton.setBounds(373, 190, 73, 23);
		closeButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				close(event);
			}
		});
	}

	/**
	 * Closes.
	 * @param event ActionEvent
	 */
	@SuppressWarnings("deprecation")
	public void close(ActionEvent event) {
		t2.stop();
		this.dispose();
	}

	/**
	 * Approved perform.
	 */
	public void approvedPerform() {
	}

	/**
	 * Synchronized settings.
	 */
	private void synchronizedSettings() {
		new SynchronizedSolverSettingsDialog(this).setVisible(true);
	}

	/**
	 * Solves.
	 */
	private void solve() {
		if (!synchronizedCheckBox.isSelected()) {
			if (path != null) {
				PersistenceAsInsane o = new PersistenceAsInsane();
				String aux = saveName.replace(".xml", "");

				PersistenceAsXML.setPath(savePath);
				PersistenceAsXML.setFileName(aux);
				PersistenceAsInsane.setPath(savePath);
				PersistenceAsInsane.setFileName(aux);
				PersistenceAsInsane.setSimpleName(aux);
				if (binCheckBox.isSelected() && xmlCheckBox.isSelected()) {
					final ShowConsoleWriter console = new ShowConsoleWriter(this, persistence);
					SolverClass solver = new SolverClass(persistence, o);
					solver.setBinObj(true);
					solver.setXML(true);
					Thread t1 = new Thread(console);
					t2 = new Thread(solver);
					t1.start();
					t2.start();
					Thread n = new Thread() {

						@Override
						public void run() {
							long startTime = System.currentTimeMillis();
							String str = "Start solve";
							console.getConsole().getTextArea().append(str + "\n\n");
							while (t2.isAlive()) {
								try {
									sleep(100);
								} catch (InterruptedException e) {
									e.printStackTrace();
								}
							}
							long endTime = System.currentTimeMillis();
							double dif = (endTime - startTime) / 1000.0;
							console.getConsole().getTextArea().append("\nSolved in " + dif + " seconds.");
							console.getConsole().getTextArea().append("\nEnd solve");
							console.getConsole().getTextAreaScrollPane().getVerticalScrollBar().setValue(console.getConsole().getTextAreaScrollPane().getVerticalScrollBar().getMaximum());
						}
					};
					n.start();

				} else if (binCheckBox.isSelected() && !xmlCheckBox.isSelected()) {
					final ShowConsoleWriter console = new ShowConsoleWriter(this, persistence);
					SolverClass solver = new SolverClass(persistence, o);
					solver.setBinObj(true);
					solver.setXML(false);
					Thread t1 = new Thread(console);
					t2 = new Thread(solver);
					t1.start();
					t2.start();

					Thread n = new Thread() {

						@Override
						public void run() {
							long startTime = System.currentTimeMillis();
							String str = "Start solve";
							console.getConsole().getTextArea().append(str + "\n\n");
							while (t2.isAlive()) {
								try {
									sleep(100);
								} catch (InterruptedException e) {
									e.printStackTrace();
								}
							}
							long endTime = System.currentTimeMillis();
							double dif = (endTime - startTime) / 1000.0;
							console.getConsole().getTextArea().append("\nSolved in " + dif + " seconds.");
							console.getConsole().getTextArea().append("\nEnd solve\n\n\n");
							console.getConsole().getTextAreaScrollPane().getVerticalScrollBar().setValue(console.getConsole().getTextAreaScrollPane().getVerticalScrollBar().getMaximum());
						}
					};
					n.start();

				} else if (!binCheckBox.isSelected() && xmlCheckBox.isSelected()) {
					final ShowConsoleWriter console = new ShowConsoleWriter(this, persistence);
					SolverClass solver = new SolverClass(persistence, o);
					solver.setBinObj(false);
					solver.setXML(true);
					Thread t1 = new Thread(console);
					final Thread t2 = new Thread(solver);
					t1.start();
					t2.start();

					Thread n = new Thread() {

						@Override
						public void run() {
							long startTime = System.currentTimeMillis();
							String str = "Start solve";
							console.getConsole().getTextArea().append(str + "\n\n");
							while (t2.isAlive()) {
								try {
									sleep(100);
								} catch (InterruptedException e) {
									e.printStackTrace();
								}
							}
							long endTime = System.currentTimeMillis();
							double dif = (endTime - startTime) / 1000.0;
							console.getConsole().getTextArea().append("\nSolved in " + dif + " seconds.");
							console.getConsole().getTextArea().append("\nEnd solve\n\n\n");
							console.getConsole().getTextAreaScrollPane().getVerticalScrollBar().setValue(console.getConsole().getTextAreaScrollPane().getVerticalScrollBar().getMaximum());
						}
					};
					n.start();
				}
			} else {
				JLabel message = new JLabel();
				message.setFont(new Font("Arial", 0, 12));
				message.setText("You must set a file!");
				JOptionPane.showMessageDialog(this, message, "Error Message", JOptionPane.WARNING_MESSAGE);
			}
		} else if (synchronizedCheckBox.isSelected()) {
			executeSynchronized();
		}
	}

	/**
	 * Executes synchronized.
	 */
	private void executeSynchronized() {
		InsaneInterface frame = new InsaneInterface(null);
		frame.validate();
		// Centers the window
		Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
		Dimension frameSize = frame.getSize();
		if (frameSize.height > screenSize.height) {
			frameSize.height = screenSize.height;
		}
		if (frameSize.width > screenSize.width) {
			frameSize.width = screenSize.width;
		}
		frame.setLocation((screenSize.width - frameSize.width) / 2, (screenSize.height - frameSize.height) / 2);
		frame.setVisible(true);

		PersistenceAsXML p = new PersistenceAsXML();
		PersistenceAsInsane o = new PersistenceAsInsane();
		if (isPathSet) {
			String aux = saveName.replace(".xml", "");
			PersistenceAsXML.setPath(savePath);
			PersistenceAsXML.setFileName(aux);
			PersistenceAsInsane.setPath(savePath);
			PersistenceAsInsane.setFileName(aux);
			PersistenceAsInsane.setSimpleName(aux);
		}
		try {
			p.fillInsaneFromFile(path);
		} catch (Exception e) {
			e.printStackTrace();
		}

		if (p.getSolution() instanceof EquilibriumPath || p.getSolution() instanceof SteadyState) {
			// solutionType = p.getSolution().getClass().getSimpleName();
			new Thread(new IConsoleWriter(frame, p, o)).start();
			if (this.synchSettings.isMeshStateOnOff()) {
				ShowMeshState meshState = new ShowMeshState(frame, p, o);
				meshState.setSynchSettings(this.synchSettings);
				new Thread(meshState).start();
			}
			if (this.synchSettings.isValueOnOff()) {
				ShowMeshValue meshValue = new ShowMeshValue(frame, p, o);
				meshValue.setSynchSettings(this.synchSettings);
				new Thread(meshValue).start();
			}
			if (this.synchSettings.isGraphicOnOff()) {
				ShowGraphic graph = new ShowGraphic(frame, p);
				graph.setSynchSettings(this.synchSettings);
				new Thread(graph).start();
			}
			new Thread(new SolverClass(p, o)).start();
		}

	}

	/**
	 * Private class: SynchronizedCheckBoxListener.
	 */
	private class SynchronizedCheckBoxListener implements ActionListener {
		
		/**
		 * Action Performed.
		 * @param event ActionEvent
		 */
		public void actionPerformed(ActionEvent event) {
			if (synchronizedCheckBox.isSelected()) {
				syncButton.setEnabled(true);
			} else if (!synchronizedCheckBox.isSelected()) {
				syncButton.setEnabled(false);
			}
		}
	}

	/**
	 * @param args the command line arguments
	 */
	public static void main(String[] args) {
		java.awt.EventQueue.invokeLater(new Runnable() {
			public void run() {
				new SolverInterface().setVisible(true);
			}
		});
	}

	/**
	 * The method return the synchSettings.
	 * @return Returns The synchSettings.
	 */
	public SynchronizedSettings getSynchSettings() {
		return synchSettings;
	}

	/**
	 * The method set the field synchSettings from the parameter synchSettings.
	 * @param synchSettings The synchSettings to set.
	 */
	public void setSynchSettings(SynchronizedSettings synchSettings) {
		this.synchSettings = synchSettings;
	}

	/**
	 * @return the savePath
	 */
	public String getSavePath() {
		return savePath;
	}

	/**
	 * @param savePath the savePath to set
	 */
	public void setSavePath(String savePath) {
		this.savePath = savePath;
	}

	/**
	 * @return the saveName
	 */
	public String getSaveName() {
		return saveName;
	}

	/**
	 * @param saveName the saveName to set
	 */
	public void setSaveName(String saveName) {
		this.saveName = saveName;
	}

	/**
	 * @return the persistence
	 */
	public PersistenceAsXML getPersistence() {
		return persistence;
	}

	/**
	 * @param persistence the persistence to set
	 */
	public void setPersistence(PersistenceAsXML persistence) {
		this.persistence = persistence;
	}

	/**
	 * @return the consoleTextArea
	 */
	public static JTextArea getConsoleTextArea() {
		return consoleTextArea;
	}

	/**
	 * @param consoleTextArea the consoleTextArea to set
	 */
	public static void setConsoleTextArea(JTextArea consoleTextArea) {
		SolverInterface.consoleTextArea = consoleTextArea;
	}

}
