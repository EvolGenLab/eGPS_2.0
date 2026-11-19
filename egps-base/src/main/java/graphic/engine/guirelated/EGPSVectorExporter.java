package graphic.engine.guirelated;

import java.awt.Container;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.RenderedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.imageio.ImageIO;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.apache.batik.svggen.ImageHandlerBase64Encoder;
import org.apache.batik.svggen.SVGGeneratorContext;
import org.apache.batik.svggen.SVGGraphics2D;
import org.apache.batik.svggen.SVGGraphics2DIOException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.form.PDFormXObject;
import org.knowm.xchart.XChartPanel;
import org.knowm.xchart.internal.chartpart.Chart;

import de.rototor.pdfbox.graphics2d.PdfBoxGraphics2D;

/**
 * Utility for exporting Swing graphics and charts to vector formats.
 */
public class EGPSVectorExporter {

	public static void exportAsSVG(SwingDisplayInterface display, Dimension size, File file) throws IOException {
		SVGGraphics2D graphics;
		try {
			var document = DocumentBuilderFactory.newDefaultInstance().newDocumentBuilder().newDocument();
			var context = SVGGeneratorContext.createDefault(document);
			// Use the JDK PNG writer so svggen can embed images without Batik's codec module.
			context.setImageHandler(new ImageHandlerBase64Encoder() {
				@Override
				public void encodeImage(RenderedImage image, OutputStream output) throws SVGGraphics2DIOException {
					try {
						if (!ImageIO.write(image, "png", output)) {
							throw new IOException("PNG image writer is unavailable");
						}
					} catch (IOException e) {
						throw new SVGGraphics2DIOException(e);
					}
				}
			});
			graphics = new SVGGraphics2D(context, false);
		} catch (ParserConfigurationException e) {
			throw new IOException("Cannot initialize SVG output", e);
		}
		try {
			graphics.setSVGCanvasSize(size);
			display.visualize(graphics);
			try (var writer = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
				graphics.stream(writer, false);
			}
		} finally {
			graphics.dispose();
		}
	}

	public static void exportAsPDF(SwingDisplayInterface display, Dimension chart, File file) throws IOException {
		PDDocument document = new PDDocument();
		PDRectangle mediaBox = null;
		PDPage page = null;
		PDPageContentStream contentStream = null;
		PdfBoxGraphics2D pdfBoxGraphics2D = null;
		PDFormXObject xform = null;

		mediaBox = new PDRectangle(chart.width, chart.height);
		page = new PDPage(mediaBox);
		// add page
		document.addPage(page);
		pdfBoxGraphics2D = new PdfBoxGraphics2D(document, chart.width, chart.height);

		display.visualize(pdfBoxGraphics2D);

		pdfBoxGraphics2D.dispose();
		xform = pdfBoxGraphics2D.getXFormObject();

		contentStream = new PDPageContentStream(document, page);
		contentStream.drawForm(xform);
		contentStream.close();

		document.save(new FileOutputStream(file));
		document.close();
	}

	public static <T extends Chart<?, ?>> void displayMatrixAndSave(List<T> charts, int numRows, int numColumns,
			File file) throws IOException {

		// Create and set up the window.
		final JFrame frame = new JFrame("Xchart");

		// Schedule a job for the event-dispatching thread:
		// creating and showing this application's GUI.
		javax.swing.SwingUtilities.invokeLater(new Runnable() {

			@Override
			public void run() {

				frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
				frame.getContentPane().setLayout(new GridLayout(numRows, numColumns));

				for (T chart : charts) {
					if (chart != null) {
						XChartPanel<T> chartPanel = new XChartPanel<T>(chart);
						frame.add(chartPanel);
					} else {
						JPanel chartPanel = new JPanel();
						frame.getContentPane().add(chartPanel);
					}
				}

				// Display the window.
				frame.pack();
				frame.setLocationRelativeTo(null);
				frame.setVisible(true);
			}
		});

		frame.addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosed(WindowEvent e) {
				System.out.println("This is window close..");

				try {
					exportAsPDF(g2d -> {

						Container contentPane = frame.getContentPane();
						contentPane.paintComponents(g2d);
					}, frame.getSize(), file);
				} catch (IOException e1) {
					e1.printStackTrace();
				}

				super.windowClosed(e);
			}

			@Override
			public void windowClosing(WindowEvent e) {
				System.out.println("This is window closing..");

				try {
					exportAsPDF(g2d -> {

						Container contentPane = frame.getContentPane();
						contentPane.paintComponents(g2d);
					}, frame.getSize(), file);
				} catch (IOException e1) {
					e1.printStackTrace();
				}
				super.windowClosing(e);
			}
		});

	}

}
