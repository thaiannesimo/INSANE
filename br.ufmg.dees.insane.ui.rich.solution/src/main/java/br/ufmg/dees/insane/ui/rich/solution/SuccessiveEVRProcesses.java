package br.ufmg.dees.insane.ui.rich.solution;

import br.ufmg.dees.insane.geometry.particlegenerator.ParticleGenerator;
import br.ufmg.dees.insane.parser.parserRVE.RVE;

import java.io.File;
import java.io.FileOutputStream;
import java.util.LinkedList;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class SuccessiveEVRProcesses {

  public static void main(String[] args) {
    // TODO Auto-generated method stub
    
    String path = "D:\\UFMG\\Doutorado Saulo\\Desenvolvimento\\Aquivos de Teste\\";
    
    int sizeFator = 10;
    double minAggregateSize = 4.75;
    double maxAggregateSize = 12.5;
    double specimenSize = maxAggregateSize*sizeFator;

    double fullerExp = 0.7909;
    double particleFraction = 0.30;

    double distributionFactor = 0.2;
    String particleType = ParticleGenerator.CIRCULAR;
    String distributionType = ParticleGenerator.CONTINUOUS;

    LinkedList<double[]> distrib= new LinkedList<double[]>();
    // Blank workbook
    XSSFWorkbook workbook = new XSSFWorkbook();
    
    for (int i = 0; i < 5; i++) {
      RVE rve = new RVE(specimenSize, minAggregateSize, maxAggregateSize, fullerExp, particleFraction,
          distributionFactor, particleType, distributionType);
      
      double[] dist = rve.getDistancesBetweenAggregates();
      
      // Creating a blank Excel sheet
      XSSFSheet sheet = workbook.createSheet("EVR" + i);

      // Creating an empty TreeMap of string and Object][]
      // type
      Map<String, Object[]> data  = new TreeMap<String, Object[]>();

      // Writing data to Object[]
      // using put() method
      data.put("1",
               new Object[] { "ID", "NAME", "LASTNAME" });
      data.put("2",
               new Object[] { 1, "Pankaj", "Kumar" });
      data.put("3",
               new Object[] { 2, "Prakashni", "Yadav" });
      data.put("4", new Object[] { 3, "Ayan", "Mondal" });
      data.put("5", new Object[] { 4, "Virat", "kohli" });

      // Iterating over data and writing it to sheet
      Set<String> keyset = data.keySet();

      int rownum = 0;

      for (String key : keyset) {

          // Creating a new row in the sheet
          Row row = sheet.createRow(rownum++);

          Object[] objArr = data.get(key);

          int cellnum = 0;

          for (Object obj : objArr) {

              // This line creates a cell in the next
              //  column of that row
              Cell cell = row.createCell(cellnum++);

              if (obj instanceof String)
                  cell.setCellValue((String)obj);

              else if (obj instanceof Integer)
                  cell.setCellValue((Integer)obj);
          }
      }

      // Try block to check for exceptions
      try {

          // Writing the workbook
          FileOutputStream out = new FileOutputStream(
              new File("D:\\UFMG\\Doutorado Saulo\\Desenvolvimento\\Aquivos de Teste\\teste.xlsx"));
          workbook.write(out);

          // Closing file output connections
          out.close();

          // Console message for successful execution of
          // program
          System.out.println(
              "gfgcontribute.xlsx written successfully on disk.");
      }

      // Catch block to handle exceptions
      catch (Exception e) {

          // Display exceptions along with line number
          // using printStackTrace() method
          e.printStackTrace();
      }
  }
      
    }
    
    //RVE rve = new RVE(specimenSize, minAggregateSize, maxAggregateSize, fullerExp, particleFraction,
    //    distributionFactor, particleType, distributionType);
    
    //path = path+"test_ssc2.geo";
    //double[] p = {-1.0, 1.5e-4};
    //GmeshFileGenerator.generateGmeshFile(rve, path, GmeshFileGenerator.SIGMA_X, p);
    
    //ModelManager manager = new ModelManager(path);
    //manager.createMshFile();
    //manager.fillGmshModel();
    //manager.fillInsaneModel();
    
    //XmlWritter writter = new XmlWritter(manager.getInfoFilePath(), manager.getInsaneModel());
    //writter.writeXml();

  }


