import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartFrame;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;

public class ChartTest {

    public static void main(String[] args) {

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        dataset.setValue(10, "Response", "Google");
        dataset.setValue(30, "Response", "GitHub");
        dataset.setValue(20, "Response", "Amazon");

        JFreeChart chart = ChartFactory.createLineChart(
                "Network Response Time",
                "Server",
                "Response Time",
                dataset
        );

        ChartFrame frame = new ChartFrame("Chart", chart);
        frame.setVisible(true);
        frame.setSize(600,400);
    }
}