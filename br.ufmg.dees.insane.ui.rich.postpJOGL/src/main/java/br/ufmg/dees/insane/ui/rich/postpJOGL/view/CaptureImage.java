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
package br.ufmg.dees.insane.ui.rich.postpJOGL.view;

import java.awt.Color;
import java.io.File;
import java.io.IOException;
import java.util.Iterator;

import javax.imageio.ImageIO;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;

import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.parser.FemModelToPostpModel;
import br.ufmg.dees.insane.persistence.StepModel;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.ui.rich.postpJOGL.InternalInterfacePostpJOGL;
import br.ufmg.dees.insane.ui.rich.postpJOGL.model.PostpModel;

/**
 * This class is an implementation of the interface Command. its unabled to undo or redo. its "execute" method encodes the current drawing image as a
 * PNG image in a given file.
 * @author Penna, Samuel
 */
public class CaptureImage {

	private File figure;
	private String fileName;
	private Object isnFile;

	/**
	 * The constructor of this class.
	 * @param figure The image
	 * @param fileName The file name
	 * @param isnFile The object
	 */
	public CaptureImage(File figure, String fileName, Object isnFile) {
		this.figure = figure;
		this.fileName = fileName;
		this.isnFile = isnFile;
	}

	/**
	 * The constructor of this class.
	 */
	public CaptureImage() {
		figure = new File(fileName);
	}

	/**
	 * The method capture the drawing area image.
	 */
	public void capture() {
//		FemModel femModel = (FemModel) ((StepModel) isnFile).getModel();
//		Solution solution = ((StepModel) isnFile).getSolution();
//		FemModelToPostpModel parserPostpModel = new FemModelToPostpModel(femModel, solution);
//
//		PostpModel postpModel = new PostpModel();
//		try {
//			postpModel.addStep(parserPostpModel.getStepPostp());
//		} catch (Exception e1) {
//			// TODO Auto-generated catch block
//			// do nothing!
//		}
//		postpModel.setLabel(figure.getName().replaceAll(".isn", ""));
//		InternalInterfacePostpJOGL intFrame = new InternalInterfacePostpJOGL();
//		intFrame.setModel(postpModel.getStepList().get(0));
//		intFrame.setPostpModel(postpModel);
//		intFrame.setTitle(postpModel.getLabel());
//		intFrame.getView().getController().init();
//		intFrame.getView().getController().compose();
//		intFrame.getView().getDrawingArea().repaint();
//
//		PostpViewState state = (PostpViewState) (intFrame).getView().getViewState();
//		intFrame.getView().getDrawingArea().setBackground(Color.WHITE);
//		state.setBgcolor(Color.WHITE);
//		state.getFaceVisualizable().setIsOn(true);
//		state.getEdgeVisualizable().setIsOn(true);
//		state.getEdgeVisualizable().setColor(new Color(0, 0, 0));
//		(state).getMeshVisualizable().setIsOn(true);
//		// cor laranja insane=new Color(255,156,0)
//
//		Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("PNG");
//		ImageWriter writer = writers.next();
//		try {
//			ImageOutputStream ios = ImageIO.createImageOutputStream(figure);
//			writer.setOutput(ios);
//			// getting and writing the buffered image in the output stream
//			if (intFrame instanceof InternalInterfacePostpJOGL) {
//				writer.write((intFrame).getView().getDrawingArea().getImage());
//			} else {
//				System.out.println("No image to capture");
//			}
//			writer.reset();
//		} catch (IllegalArgumentException e) {
//			System.out.println("One of the arguments to write image is null");
//			e.printStackTrace();
//		} catch (IOException ie) {
//			System.out.println("Exception occured in I/O");
//			ie.printStackTrace();
//		}
	}

	/**
	 * Impossible to undo - not implemented.
	 */
	public void undo() {
	}

	/**
	 * Impossible to redo - not implemented.
	 */
	public void redo() {
	}

	/**
	 * The method return the figure.
	 * @return the figure
	 */
	public File getFigure() {
		return figure;
	}

	/**
	 * The method sets the figure to figure.  
	 * @param figure the figure to set
	 */
	public void setFigure(File figure) {
		this.figure = figure;
	}

	/**
	 * The method return the fileName.
	 * @return the fileName
	 */
	public String getFileName() {
		return fileName;
	}

	/**
	 * The method sets the fileName to fileName.  
	 * @param fileName the fileName to set
	 */
	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	/**
	 * The method return the isnFile.
	 * @return the isnFile
	 */
	public Object getIsnFile() {
		return isnFile;
	}

	/**
	 * The method sets the isnFile to isnFile.  
	 * @param isnFile the isnFile to set
	 */
	public void setIsnFile(Object isnFile) {
		this.isnFile = isnFile;
	}

}
