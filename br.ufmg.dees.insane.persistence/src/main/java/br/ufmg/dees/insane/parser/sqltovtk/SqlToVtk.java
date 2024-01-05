package br.ufmg.dees.insane.parser.sqltovtk;

import br.ufmg.dees.insane.persistence.HibernateConfig;
import br.ufmg.dees.insane.persistence.HibernateUtil;
import br.ufmg.dees.insane.persistence.datamodelpersistence.VtkWriter;
import br.ufmg.dees.insane.persistence.sqlentity.DatabaseInfoDb;
import br.ufmg.dees.insane.persistence.sqlentity.ElementDb;
import br.ufmg.dees.insane.persistence.sqlentity.ElementNodeDb;
import br.ufmg.dees.insane.persistence.sqlentity.GaussPointResult2DDb;
import br.ufmg.dees.insane.persistence.sqlentity.NodeDb;
import br.ufmg.dees.insane.persistence.sqlentity.NodeResult2DDb;
import br.ufmg.dees.insane.persistence.sqlentity.NodeResultPfDb;
import br.ufmg.dees.insane.persistence.sqlentity.StepDb;

import java.awt.Font;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import javax.swing.JFileChooser;

import org.hibernate.Session;
import org.hibernate.query.Query;
import org.hibernate.query.criteria.HibernateCriteriaBuilder;
import org.hibernate.query.criteria.JpaCriteriaQuery;

import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import tech.tablesaw.api.DoubleColumn;
import tech.tablesaw.api.IntColumn;
import tech.tablesaw.api.StringColumn;
import tech.tablesaw.api.Table;

public class SqlToVtk {

  private static JFileChooser fileChooser = new JFileChooser();
  private static String dbPath;
  private static String parentPath;
  private static String name;

  public static void main(String[] args) {

    dbPath = SqlToVtk.readFile();
    parentPath = fileChooser.getSelectedFile().getParent();
    name = fileChooser.getSelectedFile().getName();

    System.out.println("----------------------------------------------------");
    System.out.println("Fill the vtk files from database");
    System.out.println("----------------------------------------------------");
    long startTime = System.currentTimeMillis();

    VtkWriter vtk = new VtkWriter(parentPath, name.substring(0, name.lastIndexOf(".")));

    ArrayList<Class<?>> list = getDatabaseClasses();

    System.out.println("Initializing Database");
    Session session = HibernateUtil.GetSession(dbPath, HibernateConfig.SQLITE, list);

    System.out.println("Reading nodes");
    List<NodeDb> nodes = HibernateUtil.GetAllItems(session, NodeDb.class);
    vtk.SetNodesListFromDb(nodes);

    System.out.println("Reading elements");
    List<ElementDb> elements = HibernateUtil.GetAllItems(session, ElementDb.class);
    vtk.setFiniteElementsListFromDb(elements);

    System.out.println("Reading element nodes");
    Table elementNodes = GetElementNodesTable(session);
    
    List<StepDb> steps = HibernateUtil.GetAllItems(session, StepDb.class);
    for (StepDb step : steps) {
      System.out.println("Filling step " + step.getId());
      HashMap<String, Object> results = GetDatabaseResults(session, step, list);
      vtk.fillFemNodalResultsFromDb(results, step.getId(), elementNodes, nodes);
    }
    long endTime = System.currentTimeMillis();
    System.out.println("Process finished in " + (endTime - startTime) / 1000 + " seconds.");
    session.close();
    System.exit(0);
  }

  private static HashMap<String, Object> GetDatabaseResults(Session session, StepDb step, ArrayList<Class<?>> list) {
    HashMap<String, Object> results = new HashMap<String, Object>();
    if (list.contains(NodeResult2DDb.class)) {
      List<NodeResult2DDb> result = GetResultsByStepIdAndClass(session, step.getId(), NodeResult2DDb.class);
      results.put(NodeResult2DDb.class.getName(), result);
    }
    if (list.contains(NodeResultPfDb.class)) {
      List<NodeResultPfDb> result = GetResultsByStepIdAndClass(session, step.getId(), NodeResultPfDb.class);
      results.put(NodeResultPfDb.class.getName(), result);
    }
    if (list.contains(GaussPointResult2DDb.class)) {
      List<GaussPointResult2DDb> result = GetResultsByStepIdAndClass(session, step.getId(), GaussPointResult2DDb.class);
      
      String[] gpIds = new String[result.size()];
      double[] x = new double[result.size()];
      double[] y = new double[result.size()];
      double[] z = new double[result.size()];
      String[] elementIds = new String[result.size()];
      double[] stressXX = new double[result.size()];
      double[] stressYY = new double[result.size()];
      double[] stressXY = new double[result.size()];
      double[] strainXX = new double[result.size()];
      double[] strainYY = new double[result.size()];
      double[] strainXY = new double[result.size()];
      for(int i = 0; i < result.size(); i++) {
        var item = result.get(i);
        gpIds[i] = item.getGaussPoint().getId();
        x[i] = item.getGaussPoint().getX();
        y[i] = item.getGaussPoint().getY();
        z[i] = item.getGaussPoint().getZ();
        elementIds[i] = item.getGaussPoint().getElement().getId();
        stressXX[i] = item.getStress_xx();
        stressYY[i] = item.getStress_yy();
        stressXY[i] = item.getStress_xy();
        strainXX[i] = item.getStrain_xx();
        strainYY[i] = item.getStrain_yy();
        strainXY[i] = item.getStrain_xy();
      }
      Table table = Table.create("IntegrationPoints")
              .addColumns(
                  StringColumn.create("integrationpoint_id", gpIds),
                  DoubleColumn.create("x", x),
                  DoubleColumn.create("y", y),
                  DoubleColumn.create("z", z),
                  StringColumn.create("element_id", elementIds),
                  DoubleColumn.create("stress_xx", stressXX),
                  DoubleColumn.create("stress_yy", stressYY),
                  DoubleColumn.create("stress_xy", stressXY),
                  DoubleColumn.create("strain_xx", strainXX),
                  DoubleColumn.create("strain_yy", strainYY),
                  DoubleColumn.create("strain_xy", strainXY)
                  );
      
      results.put(GaussPointResult2DDb.class.getName(), table);
    }
    
    return results;
  }

  @SuppressWarnings("hiding")
  private static <T> List<T> GetResultsByStepIdAndClass(Session session, int stepId, Class<T> entityClass) {
    HibernateCriteriaBuilder cb = session.getCriteriaBuilder();
    JpaCriteriaQuery<T> cq = cb.createQuery(entityClass);
    Root<T> root = cq.from(entityClass);
    Predicate condition = cb.equal(root.get("step").get("id"), stepId);
    cq.where(condition);
    Query<T> criteria = session.createQuery(cq);
    List<T> nodeResult = criteria.getResultList();
    return nodeResult;
  }

  private static ArrayList<Class<?>> getDatabaseClasses() {
    ArrayList<Class<?>> list = new ArrayList<Class<?>>();
    list.add(DatabaseInfoDb.class);
    Session session = HibernateUtil.GetSession(dbPath, HibernateConfig.SQLITE, list);
    DatabaseInfoDb info = session.get(DatabaseInfoDb.class, 1);
    List<String> entities = Arrays.asList(info.getDbEntities().split(","));
    ArrayList<Class<?>> classes = getClassesFromNames(entities);
    session.close();
    return classes;
  }

  public static ArrayList<Class<?>> getClassesFromNames(List<String> names) {
    ArrayList<Class<?>> classes = new ArrayList<Class<?>>();
    for (String name : names) {
      try {
        Class<?> item = Class.forName(name);
        classes.add(item);
      } catch (ClassNotFoundException e) {
        System.out.println("Class with name " + name + " not found.");
        e.printStackTrace();
      }
    }
    return classes;
  }

  private static Table GetElementNodesTable(Session session) {
    List<ElementNodeDb> elementNodes = HibernateUtil.GetAllItems(session, ElementNodeDb.class);
    String[] elementId = new String[elementNodes.size()];
    int[] nodeId = new int[elementNodes.size()];
    for(int i = 0; i < elementNodes.size(); i++) {
      var item = elementNodes.get(i);
      elementId[i] = item.getElement().getId();
      nodeId[i] = item.getNode().getId();
    }
    Table table = Table.create("ElementNodes")
            .addColumns(
                IntColumn.create("node_id", nodeId),
                StringColumn.create("element_id", elementId)
                );
    return table;
  }
  
  private static String readFile() {
    fileChooser = new JFileChooser();
    fileChooser.requestFocus();
    fileChooser.setFont(new Font("Arial", Font.PLAIN, 12));
    String path = System.getProperty("user.home");
    String s = "";
    int retVal = fileChooser.showDialog(null, "Choose File");
    if (retVal == JFileChooser.APPROVE_OPTION) {
      // Getting the file name
      s = fileChooser.getSelectedFile().getName();

      // Getting the file extension
      String ext = new String();
      int i = s.lastIndexOf('.');
      if (i > 0 && i < s.length() - 1) {
        ext = s.substring(i + 1).toLowerCase();
      }
      // Comparing the extension
      if (!ext.equals("db")) {
        s = s + ".db";
        File file = fileChooser.getSelectedFile();
        // Changing the file in case of no good extensions
        fileChooser.setSelectedFile(new File(file.getParent() + File.separator + s));
      }
    }
    if (fileChooser.getSelectedFile() != null) {
      path = fileChooser.getSelectedFile().getAbsolutePath();
    }
    fileChooser.setVisible(false);
    return path;
  }

}
