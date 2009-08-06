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
import java.util.ResourceBundle;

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
import br.ufmg.dees.insane.commons.view.Interface;
import br.ufmg.dees.insane.persistence.PersistenceAsInsane;
import br.ufmg.dees.insane.persistence.PersistenceAsXML;
import br.ufmg.dees.insane.ui.rich.solution.SolverClass;

/**
 * Solver Interface.
 * @author Samuel Penna, Flavio Fonseca, Roque Pitangueira
 * @since 2005, last modified May 2008
 */
public class SolverInterface extends JFrame {

	private static final long serialVersionUID = 1L;

	private final Interface parent;
	private JButton loadFileButton;
	private JButton saveToButton;
	private JButton solveButton;
	private JButton closeButton;
	private JCheckBox binCheckBox;
	private JCheckBox xmlCheckBox;
	private JPanel loadPanel;
	private JPanel savePanel;
	private JPanel persistencePanel;
	private static JTextArea consoleTextArea;
	private JTextField loadPathTextField;
	private JTextField saveToPathTextField;
	private JFileChooser loadFileChooser = new JFileChooser();
	private JFileChooser saveFileChooser = new JFileChooser();
	private final ExtensionFileFilter filter = new ExtensionFileFilter(new String[] { "xml" }, "XML Files");
	private String path;
	private String parentPath = "";
	private String name;
	private String savePath;
	private String saveName;
	private PersistenceAsXML persistence = new PersistenceAsXML();
	private boolean isPathSet = false;
	private Thread t2 = new Thread();
	private boolean t2Runs = false;
	private final SolverInterface solverInterface;
	private final ResourceBundle bundle;

	/**
	 * Creates new SolverInterface.
	 * @param parent the parent interface
	 */
	public SolverInterface(Interface parent) {
		this.parent = parent;
		this.solverInterface = this;
		bundle = ResourceBundle.getBundle("br.ufmg.dees.insane.langPack.UiRichSolution", parent.getCurrentLocale());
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
		this.setTitle(bundle.getString("siSolverTitle"));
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
		binCheckBox = new JCheckBox();
		xmlCheckBox = new JCheckBox();
		solveButton = new JButton();
		consoleTextArea = new JTextArea();
		closeButton = new JButton();

		getContentPane().setLayout(null);
		setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

		// Load Panel
		loadPanel.setLayout(null);
		loadPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(150, 150, 150), 1), bundle.getString("siLoad"), TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", Font.PLAIN, 12), new Color(0, 0, 0)));

		loadFileButton.setText(bundle.getString("siLoadFile"));
		loadFileButton.setFont(new Font("Arial", Font.PLAIN, 12));
		loadPanel.add(loadFileButton);
		loadFileButton.setBounds(10, 20, 90, 23);

		loadFileButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				persistence = new PersistenceAsXML();
				loadFileChooser = new JFileChooser(new File(loadPathTextField.getText()));
				loadFileChooser.setFileFilter(filter);
				loadFileChooser.setFont(new Font("Arial", Font.PLAIN, 12));
				int retVal = loadFileChooser.showDialog(solverInterface, bundle.getString("siLoadFile"));
				if (retVal == JFileChooser.APPROVE_OPTION) {
					// Getting the file name
					String s = loadFileChooser.getSelectedFile().getName();

					// Getting the file extension
					String ext = new String();
					int i = s.lastIndexOf('.');
					if (i > 0 && i < s.length() - 1) {
						ext = s.substring(i + 1).toLowerCase();
					}
					// Comparing the extension
					if (!ext.equals("xml")) {
						s = s + ".xml";
						File file = loadFileChooser.getSelectedFile();
						// Changing the file in case of no good extensions
						loadFileChooser.setSelectedFile(new File(file.getParent() + File.separator + s));
					}
				}
				if (loadFileChooser.getSelectedFile() != null) {
					path = loadFileChooser.getSelectedFile().getAbsolutePath();
					if (parentPath.equals("")) {
						parentPath = loadFileChooser.getSelectedFile().getParent();
					}
					name = loadFileChooser.getSelectedFile().getName();
					saveToPathTextField.setText(parentPath);
					loadPathTextField.setText(path);
					try {
						persistence.fillInsaneFromFile(path);
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
				//InsaneInterface.setSolverPath(parentPath);
			}
		});

		
		
		loadPathTextField.setText("");
		loadPanel.add(loadPathTextField);
		loadPathTextField.setBounds(110, 20, 615, 25);

		getContentPane().add(loadPanel);
		loadPanel.setBounds(5, 2, 735, 60);

		// Save Panel
		savePanel.setLayout(null);
		savePanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(150, 150, 150), 1), bundle.getString("siSave"), TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", Font.PLAIN, 12), new Color(0, 0, 0)));

		saveToButton.setText(bundle.getString("siSaveTo"));
		saveToButton.setFont(new Font("Arial", Font.PLAIN, 12));
		savePanel.add(saveToButton);
		saveToButton.setBounds(10, 20, 90, 23);
		saveToButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				saveFileChooser = new JFileChooser();
				if (name != null) {
					String aux = name.replace(".xml", "");
					saveFileChooser.setSelectedFile(new File(aux));
				}
				saveFileChooser.setFont(new Font("Arial", Font.PLAIN, 12));
				int retVal = saveFileChooser.showDialog(solverInterface, bundle.getString("siSetFile"));
				if (retVal == JFileChooser.APPROVE_OPTION) {
					// Getting the file name
					String s = saveFileChooser.getSelectedFile().getName();

					// Getting the file extension
					String ext = new String();
					int i = s.lastIndexOf('.');
					if (i > 0 && i < s.length() - 1) {
						ext = s.substring(i + 1).toLowerCase();
					}
					// Comparing the extension
					if (!ext.equals("xml")) {
						s = s + ".xml";
						File file = saveFileChooser.getSelectedFile();
						// Changing the file in case of no good extensions
						saveFileChooser.setSelectedFile(new File(file.getParent() + File.separator + s));
					}
				}
				if (saveFileChooser.getSelectedFile() != null) {
					savePath = saveFileChooser.getSelectedFile().getParent();
					saveName = saveFileChooser.getSelectedFile().getName();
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
		persistencePanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(150, 150, 150), 1), bundle.getString("siSetPersistence"), TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Arial", 0, 12), new Color(0, 0, 0)));
		persistencePanel.setSize(new Dimension(220, 60));
		persistencePanel.setMaximumSize(new Dimension(220, 60));
		persistencePanel.setMinimumSize(new Dimension(220, 60));
		persistencePanel.setPreferredSize(new Dimension(220, 60));

		binCheckBox.setText(bundle.getString("siBinary"));
		binCheckBox.setFont(new Font("Arial", 0, 12));
		binCheckBox.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		binCheckBox.setMargin(new Insets(0, 0, 0, 0));
		persistencePanel.add(binCheckBox);
		binCheckBox.setSelected(true);
		binCheckBox.setBounds(10, 25, 120, 20);

		xmlCheckBox.setText(bundle.getString("siXML"));
		xmlCheckBox.setFont(new Font("Arial", 0, 12));
		xmlCheckBox.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		xmlCheckBox.setMargin(new java.awt.Insets(0, 0, 0, 0));
		persistencePanel.add(xmlCheckBox);
		xmlCheckBox.setSelected(true);
		xmlCheckBox.setBounds(135, 25, 115, 20);

		getContentPane().add(persistencePanel);
		persistencePanel.setBounds(5, 120, 255, 60);

		// Buttons Solve and Close
		solveButton.setText(bundle.getString("siSolve"));
		solveButton.setFont(new Font("Arial", Font.PLAIN, 12));
		getContentPane().add(solveButton);
		solveButton.setBounds(272, 190, 100, 23);
		solveButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent event) {
				if (!isPathSet) {
					savePath = parentPath;
					saveName = loadFileChooser.getSelectedFile().getName();
				}
				if (!binCheckBox.isSelected() && !xmlCheckBox.isSelected()) {
					binCheckBox.setSelected(true);
				} else {
					solve();
				}
			}
		});

		closeButton.setText(bundle.getString("siClose"));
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
		t2Runs = false;
		if (t2.isAlive()) {
			t2.stop();
		}
		this.dispose();
	}

	/**
	 * Approved perform.
	 */
	public void approvedPerform() {
	}

	/**
	 * Solves.
	 */
	private void solve() {
		if (path != null) {
			PersistenceAsInsane o = new PersistenceAsInsane();
			String aux = saveName.replace(".xml", "");

			PersistenceAsXML.setPath(savePath);
			PersistenceAsXML.setFileName(aux);
			PersistenceAsInsane.setPath(savePath);
			PersistenceAsInsane.setFileName(aux);
			PersistenceAsInsane.setSimpleName(aux);
			if (binCheckBox.isSelected() && xmlCheckBox.isSelected()) {
				final ShowConsoleWriter console = new ShowConsoleWriter(parent, persistence);
				SolverClass solver = new SolverClass(this.parent, persistence, o);
				solver.setBinObj(true);
				solver.setXML(true);
				Thread t1 = new Thread(console);
				t2 = new Thread(solver);
				console.setCurrentThread(t2);
				t1.start();
				t2.start();
				Thread n = new Thread() {

					@Override
					public void run() {
						long startTime = System.currentTimeMillis();
						String str = bundle.getString("siStartSolve");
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
						console.getConsole().getTextArea().append("\n" + bundle.getString("siSolvedIn") + " " + dif + " " + bundle.getString("siSeconds"));
						console.getConsole().getTextArea().append("\n" + bundle.getString("siEndSolve"));
						console.getConsole().getTextAreaScrollPane().getVerticalScrollBar().setValue(console.getConsole().getTextAreaScrollPane().getVerticalScrollBar().getMaximum());
					}
				};
				n.start();

			} else if (binCheckBox.isSelected() && !xmlCheckBox.isSelected()) {
				final ShowConsoleWriter console = new ShowConsoleWriter(parent, persistence);
				SolverClass solver = new SolverClass(this.parent, persistence, o);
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
						String str = bundle.getString("siStartSolve");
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
						console.getConsole().getTextArea().append("\n" + bundle.getString("siSolvedIn") + " " + dif + " " + bundle.getString("siSeconds"));
						console.getConsole().getTextArea().append("\n" + bundle.getString("siEndSolve") + "\n\n\n");
						console.getConsole().getTextAreaScrollPane().getVerticalScrollBar().setValue(console.getConsole().getTextAreaScrollPane().getVerticalScrollBar().getMaximum());
					}
				};
				n.start();

			} else if (!binCheckBox.isSelected() && xmlCheckBox.isSelected()) {
				final ShowConsoleWriter console = new ShowConsoleWriter(parent, persistence);
				SolverClass solver = new SolverClass(this.parent, persistence, o);
				solver.setBinObj(false);
				solver.setXML(true);
				Thread t1 = new Thread(console);
				final Thread t2 = new Thread(solver);
				t1.start();
				t2.start();
				t2Runs = true;

				Thread n = new Thread() {

					@Override
					public void run() {
						long startTime = System.currentTimeMillis();
						String str = bundle.getString("siStartSolve");
						console.getConsole().getTextArea().append(str + "\n\n");
						while (t2Runs) {
							try {
								sleep(100);
							} catch (InterruptedException e) {
								e.printStackTrace();
							}
						}
						long endTime = System.currentTimeMillis();
						double dif = (endTime - startTime) / 1000.0;
						console.getConsole().getTextArea().append("\n" + bundle.getString("siSolvedIn") + " " + dif + " " + bundle.getString("siSeconds"));
						console.getConsole().getTextArea().append("\n" + bundle.getString("siEndSolve") + "\n\n\n");
						console.getConsole().getTextAreaScrollPane().getVerticalScrollBar().setValue(console.getConsole().getTextAreaScrollPane().getVerticalScrollBar().getMaximum());
					}
				};
				n.start();
			}
		} else {
			JLabel message = new JLabel();
			message.setFont(new Font("Arial", 0, 12));
			message.setText(bundle.getString("siMustSetFile"));
			JOptionPane.showMessageDialog(this, message, bundle.getString("gmError"), JOptionPane.WARNING_MESSAGE);
		}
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
