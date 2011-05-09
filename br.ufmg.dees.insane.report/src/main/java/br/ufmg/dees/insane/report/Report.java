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

package br.ufmg.dees.insane.report;

import java.awt.AWTException;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;

import javax.imageio.ImageIO;

import br.ufmg.dees.insane.analysisModel.Beam;
import br.ufmg.dees.insane.analysisModel.Grid;
import br.ufmg.dees.insane.analysisModel.PlaneFrame;
import br.ufmg.dees.insane.analysisModel.PlaneTruss;
import br.ufmg.dees.insane.analysisModel.SpaceFrame;
import br.ufmg.dees.insane.analysisModel.SpaceTruss;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.model.postp.PostpModel;
import br.ufmg.dees.insane.parser.combinations.Combinable;
import br.ufmg.dees.insane.report.framedStaticLinear.BeamStaticLinearReport;
import br.ufmg.dees.insane.report.framedStaticLinear.GridStaticLinearReport;
import br.ufmg.dees.insane.report.framedStaticLinear.PlaneFrameStaticLinearReport;
import br.ufmg.dees.insane.report.framedStaticLinear.PlaneTrussStaticLinearReport;
import br.ufmg.dees.insane.report.framedStaticLinear.SpaceFrameStaticLinearReport;
import br.ufmg.dees.insane.report.framedStaticLinear.SpaceTrussStaticLinearReport;

import com.itextpdf.text.BadElementException;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Font;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Font.FontFamily;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfWriter;

/**
 * An abstract class that represents the top level of the Report Hierarchy.
 * @author Vilela, Carlos Henrique Belem
 * @since 15/03/2010
 */
public abstract class Report {
	
	/**
	 * The "Document" instance.
	 */
	private Document document = new Document();
	
	/**
	 * The Report File.
	 */
	private File file;
	
	/**
	 * The path to save the file.
	 */
	private String path;
	
	/**
	 * The PdfWriter instance.
	 */
	private PdfWriter writer;
	
	/**
	 * The Half Edge Data Structure.
	 */
	private HalfEdgeDataStructure dataStructure;
	
	/**
	 * The Combinable.
	 */
	private Combinable combinable;
	
	/**
	 * The active Load Combination label.
	 */
	private String loadComb;

	/**
	 * The title font.
	 */
	private static Font fontTitle = new Font(FontFamily.HELVETICA, 15.0f, Font.BOLD);
	
	/**
	 * The normal font.
	 */
	private static Font font = new Font(FontFamily.HELVETICA, 12.0f);

	/**
	 * The normal font in bold type.
	 */
	private static Font fontBold = new Font(FontFamily.HELVETICA, 12.0f, Font.BOLD);
	
	/**
	 * The table font.
	 */
	private static Font fontTable = new Font(FontFamily.HELVETICA, 10.0f, Font.BOLD);
	
	/**
	 * A method to initialize the document and add the first page of the report (header).
	 */
	public void init() {
		try {

			String tempPath = path.split(".pdf")[0] + "-temp.pdf";
			
			writer = PdfWriter.getInstance(document, new FileOutputStream(tempPath));
			document.setPageSize(PageSize.A4);
			document.setMargins(72, 72, 78, 72);
			document.open();
			
/**************************************************   COVER ELEMENTS   **************************************************/
			
			// the title image
			Image headerImage = Image.getInstance(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Insane.jpg"));
			headerImage.setAbsolutePosition(72, 690);
			headerImage.scalePercent(20);
			document.add(headerImage);
			
			// the title
			Chunk title = new Chunk("                           RELATÓRIO INSANE");
			title.setFont(new Font(FontFamily.HELVETICA, 18.0f, Font.BOLD));
			Paragraph titleP = new Paragraph(title);
			titleP.setSpacingBefore(20);
			titleP.setSpacingAfter(10);
			document.add(titleP);
			
			// the top line
			PdfContentByte line1 = writer.getDirectContent();
			line1.setColorStroke(BaseColor.BLACK);
			line1.setLineCap(PdfContentByte.LINE_CAP_ROUND);
			line1.setLineWidth(2);
			line1.moveTo(72, 679);
			line1.lineTo(523, 679);
			line1.closePathStroke();
			
			// the top info
			Phrase topInfoPh = new Phrase();
			
			Chunk infoFile1 = new Chunk("   Arquivo: "); // 3 spaces
			infoFile1.setFont(fontBold);
			topInfoPh.add(infoFile1);
			
			Chunk infoFile2 = new Chunk(path.split("/")[path.split("/").length - 1].split(".pdf")[0] + ".isn");
			infoFile2.setFont(font);
			topInfoPh.add(infoFile2);
			
			topInfoPh.add(Chunk.NEWLINE);
			
			Chunk infoDate1 = new Chunk("   Data: "); // 3 spaces
			infoDate1.setFont(fontBold);
			topInfoPh.add(infoDate1);
			
			Chunk infoDate2 = new Chunk(DateUtils.now("dd/MM/yyyy"));
			infoDate2.setFont(font);
			topInfoPh.add(infoDate2);
			
			topInfoPh.add(Chunk.NEWLINE);
			
			Chunk infoTime1 = new Chunk("   Hora: "); // 3 spaces
			infoTime1.setFont(fontBold);
			topInfoPh.add(infoTime1);
			
			Chunk infoTime2 = new Chunk(DateUtils.now("HH:mm:ss"));
			infoTime2.setFont(font);
			topInfoPh.add(infoTime2);
			
			Paragraph topInfoP = new Paragraph(topInfoPh);
			topInfoP.setSpacingBefore(30);
			topInfoP.setSpacingAfter(20);
			document.add(topInfoP);
			
			// the middle line
			PdfContentByte line2 = writer.getDirectContent();
			line2.setColorStroke(BaseColor.BLACK);
			line2.setLineCap(PdfContentByte.LINE_CAP_ROUND);
			line2.setLineWidth(2);
			line2.moveTo(72, 619);
			line2.lineTo(523, 619);
			line2.closePathStroke();
			
			// getting the central image
			//printScreen("/home/users/insane/carlos/", "png");
			
			// the central image
			Image centralImage = Image.getInstance(ClassLoader.getSystemResource("br/ufmg/dees/insane/images/Desktop.gif"));
			centralImage.setAbsolutePosition(230, 320);
			centralImage.scalePercent(50);
			document.add(centralImage);
			
			// the bottom line
			PdfContentByte line3 = writer.getDirectContent();
			line3.setColorStroke(BaseColor.BLACK);
			line3.setLineCap(PdfContentByte.LINE_CAP_ROUND);
			line3.setLineWidth(2);
			line3.moveTo(72, 264);
			line3.lineTo(523, 264);
			line3.closePathStroke();
			
			// the bottom info
			Phrase bottomInfoPh = new Phrase();
			
			bottomInfoPh.add(Chunk.NEWLINE);
			bottomInfoPh.add(Chunk.NEWLINE);
			bottomInfoPh.add(Chunk.NEWLINE);
			bottomInfoPh.add(Chunk.NEWLINE);
			bottomInfoPh.add(Chunk.NEWLINE);
			bottomInfoPh.add(Chunk.NEWLINE);
			bottomInfoPh.add(Chunk.NEWLINE);
			bottomInfoPh.add(Chunk.NEWLINE);
			
			Chunk infoAtt = new Chunk("   Atributos do Modelo"); // 3 spaces
			infoAtt.setFont(fontTitle);
			bottomInfoPh.add(infoAtt);
			
			bottomInfoPh.add(Chunk.NEWLINE);
			bottomInfoPh.add(Chunk.NEWLINE);
			
			Chunk infoNodes1 = new Chunk("   Número de Nós: "); // 3 spaces
			infoNodes1.setFont(fontBold);
			bottomInfoPh.add(infoNodes1);
			
			Chunk infoNodes2 = new Chunk(dataStructure.getVertices().size() + "");
			infoNodes2.setFont(font);
			bottomInfoPh.add(infoNodes2);
			
			bottomInfoPh.add(Chunk.NEWLINE);
			
			Chunk infoElem1 = new Chunk("   Número de Elementos: "); // 3 spaces
			infoElem1.setFont(fontBold);
			bottomInfoPh.add(infoElem1);
			
			Chunk infoElem2 = new Chunk(dataStructure.getEdges().size() + "");
			infoElem2.setFont(font);
			bottomInfoPh.add(infoElem2);
			
			bottomInfoPh.add(Chunk.NEWLINE);
			
			Chunk infoMats1 = new Chunk("   Número de Materiais: "); // 3 spaces
			infoMats1.setFont(fontBold);
			bottomInfoPh.add(infoMats1);
			
			Chunk infoMats2 = new Chunk(combinable.getMaterialsKeys().size() + "");
			infoMats2.setFont(font);
			bottomInfoPh.add(infoMats2);
			
			bottomInfoPh.add(Chunk.NEWLINE);
			
			Chunk infoCSs1 = new Chunk("   Número de Seções Transversais: "); // 3 spaces
			infoCSs1.setFont(fontBold);
			bottomInfoPh.add(infoCSs1);
			
			Chunk infoCSs2 = new Chunk(combinable.getDegenerationsKeys().size() + "");
			infoCSs2.setFont(font);
			bottomInfoPh.add(infoCSs2);
			
			bottomInfoPh.add(Chunk.NEWLINE);
			
			Chunk infoAnModel1 = new Chunk("   Modelo de Análise Global: "); // 3 spaces
			infoAnModel1.setFont(fontBold);
			bottomInfoPh.add(infoAnModel1);
			
			Chunk infoAnModel2 = new Chunk(getAnalysisModelLabel());
			infoAnModel2.setFont(font);
			bottomInfoPh.add(infoAnModel2);
			
			bottomInfoPh.add(Chunk.NEWLINE);
			
			Chunk infoLoadComb1 = new Chunk("   Combinação de Carga: "); // 3 spaces
			infoLoadComb1.setFont(fontBold);
			bottomInfoPh.add(infoLoadComb1);
			
			Chunk infoLoadComb2 = new Chunk(loadComb);
			infoLoadComb2.setFont(font);
			bottomInfoPh.add(infoLoadComb2);
			
			Paragraph bottomInfoP = new Paragraph(bottomInfoPh);
			bottomInfoP.setSpacingBefore(260);
			bottomInfoP.setSpacingAfter(0);
			document.add(bottomInfoP);
		
		} catch (IOException ioe) {
			System.err.println("Report - " + ioe.getMessage());
		} catch (BadElementException bee) {
			System.err.println("Report - " + bee.getMessage());
		} catch (DocumentException de) {
			System.err.println("Report - " + de.getMessage());
		} catch (NullPointerException ne) {
			System.err.println("Report - " + ne.getMessage());
		} 
//		catch (AWTException awte) {
//			System.err.println("Report - " + awte.getMessage());
//		}
	}
	
	/**
	 * An abstract method that composes the report.
	 * @return True if the report was correctly generated
	 */
	public abstract boolean composeReport();
	
	/**
	 * A method to get the Document instance.
	 * @return The Document instance
	 */
	public Document getDocument() {
		return this.document;
	}
	
	/**
	 * A method to set the file.
	 * @param file The File to set
	 */
	public void setFile(File file) {
		this.file = file;
	}
	
	/**
	 * A method to get the file.
	 * @return The File
	 */
	public File getFile() {
		return this.file;
	}
	
	/**
	 * A method to set the path.
	 * @param path The path to set
	 */
	public void setPath(String path) {
		this.path = path;
	}
	
	/**
	 * A method to get the path.
	 * @return The path
	 */
	public String getPath() {
		return this.path;
	}
	
	/**
	 * A method to get the PdfWriter.
	 * @return The PdfWriter
	 */
	public PdfWriter getPdfWriter() {
		return this.writer;
	}
	
	/**
	 * A method to set the Half Edge Data Structure.
	 * @param dataStructure The Half Edge Data Structure
	 */
	public void setDataStructure(HalfEdgeDataStructure dataStructure) {
		this.dataStructure = dataStructure;
	}
	
	/**
	 * A method to get the Half Edge Data Structure.
	 * @return The Half Edge Data Structure
	 */
	public HalfEdgeDataStructure getDataStructure() {
		return dataStructure;
	}
	
	/**
	 * A method to set the Combinable.
	 * @param combinable The Combinable
	 */
	public void setCombinable(Combinable combinable) {
		this.combinable = combinable;
	}
	
	/**
	 * A method to get the Combinable.
	 * @return The Combinable
	 */
	public Combinable getCombinable() {
		return combinable;
	}
	
	/**
	 * A method to get the active Load Combination label.
	 * @return The active Load Combination label
	 */
	public String getLoadComb() {
		return loadComb;
	}

	/**
	 * A method to set the active Load Combination label.
	 * @param loadComb the active Load Combination label
	 */
	public void setLoadComb(String loadComb) {
		this.loadComb = loadComb;
	}
	
	/**
	 * A method to get the font.
	 * @param s The font type
	 * @return The font
	 */
	public Font getFont(String s) {
		Font f = null;
		
		if (s.equalsIgnoreCase("normal")) {
			f =  font;
		} else if (s.equalsIgnoreCase("bold")) {
			f =  fontBold;
		} else if (s.equalsIgnoreCase("title")) {
			f =  fontTitle;
		} else if (s.equalsIgnoreCase("table")) {
			f =  fontTable;
		}
		
		return f;
	}

	/**
	 * A method to get the Analysis Model label (considering the portuguese language).
	 * @return label The Analysis Model label
	 */
	public String getAnalysisModelLabel() {
		String s = "";
		
		if (combinable.getAnalysisModel() instanceof PlaneFrame) {
			s = "Pórtico Plano";
		} else if (combinable.getAnalysisModel() instanceof PlaneTruss) {
			s = "Treliça Plana";
		} else if (combinable.getAnalysisModel() instanceof Beam) {
			s = "Viga";
		} else if (combinable.getAnalysisModel() instanceof Grid) {
			s = "Grelha";
		} else if (combinable.getAnalysisModel() instanceof SpaceTruss) {
			s = "Treliça Espacial";
		} else if (combinable.getAnalysisModel() instanceof SpaceFrame) {
			s = "Pórtico Espacial";
		}
		
		return s;
	}
	
	/**
	 * A method to initialize the specific Report type.
	 * @param file The PDF file
	 * @param path The path to save the PDF file
	 * @param combinable The Combinable instance
	 * @param dataStructure The Half Edge Data Structure instance
	 * @param activeLoadCombination The active Load Combination label
	 * @return true if the PDF file was correctly generated
	 */
	public static boolean getReport(File file, String path, HalfEdgeDataStructure dataStructure) {
		Report report = null;
		
	if (dataStructure.getValue(PostpModel.GLOBAL_ANALYSIS_MODEL).equals("PlaneFrame")) {
		report = new PlaneFrameStaticLinearReport(file, path, dataStructure);
	} else if (dataStructure.getValue(PostpModel.GLOBAL_ANALYSIS_MODEL).equals("PlaneTruss")) {
	
	} else if (dataStructure.getValue(PostpModel.GLOBAL_ANALYSIS_MODEL).equals("Grid")) {
	
	} else if (dataStructure.getValue(PostpModel.GLOBAL_ANALYSIS_MODEL).equals("Beam")) {
	
	} else if (dataStructure.getValue(PostpModel.GLOBAL_ANALYSIS_MODEL).equals("SpaceTruss")) {
	} else if (dataStructure.getValue(PostpModel.GLOBAL_ANALYSIS_MODEL).equals("SpaceFrame")) {
	}
		
//		if (dataStructure.getValue(PersistenceHalfEdgeAsXML).getAnalysisModel() instanceof PlaneFrame) {
//			report = new PlaneFrameStaticLinearReport(file, path, dataStructure, combinable, activeLoadCombination);
//		} else if (combinable.getAnalysisModel() instanceof PlaneTruss) {
//			report = new PlaneTrussStaticLinearReport(file, path, dataStructure, combinable, activeLoadCombination);
//		} else if (combinable.getAnalysisModel() instanceof Grid) {
//			report = new GridStaticLinearReport(file, path, dataStructure, combinable, activeLoadCombination);
//		} else if (combinable.getAnalysisModel() instanceof Beam) {
//			report = new BeamStaticLinearReport(file, path, dataStructure, combinable, activeLoadCombination);
//		} else if (combinable.getAnalysisModel() instanceof SpaceTruss) {
//			report = new SpaceTrussStaticLinearReport(file, path, dataStructure, combinable, activeLoadCombination);
//		} else if (combinable.getAnalysisModel() instanceof SpaceFrame) {
//			report = new SpaceFrameStaticLinearReport(file, path, dataStructure, combinable, activeLoadCombination);
//		}

		return report.composeReport();
	}

//	/**
//	 * @param path path
//	 * @param extension ext
//	 * @throws AWTException awt
//	 * @throws IOException exception
//	 */
//	public void printScreen(String path, String extension) throws AWTException, IOException {
//		Toolkit toolkit = Toolkit.getDefaultToolkit();
//		Dimension screenSize = toolkit.getScreenSize();
//		Rectangle screenRect = new Rectangle(screenSize);
//		Robot robot = new Robot();
//		BufferedImage screenCapturedImage = robot.createScreenCapture(screenRect);
//		ImageIO.write(screenCapturedImage, extension, new File(path + "printScreen." + extension));
//	}
	
	/**
	 * Inner class "DateUtils" to get the current date and time.
	 * "stolen from www.rgagnon.com/javadetails/java-0106.html"
	 * @author Vilela, Carlos Henrique Belem
	 * @since 17/03/2010
	 */
	private static class DateUtils {
		/**
		 * A method to get the current date or time.
		 * @param dateFormat the dateFormat (String)
		 * @return the current date or time
		 */
		public static String now(String dateFormat) {
			Calendar cal = Calendar.getInstance();
			SimpleDateFormat sdf = new SimpleDateFormat(dateFormat);
			return sdf.format(cal.getTime());

		}
	}
	
} // end of Report class
