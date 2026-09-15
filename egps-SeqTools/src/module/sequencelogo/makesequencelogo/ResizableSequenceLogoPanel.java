package module.sequencelogo.makesequencelogo;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.EnumMap;
import java.util.Map;

import javax.swing.JPanel;
import javax.swing.JViewport;
import javax.swing.SwingUtilities;

/**
 * Sequence Logo 的可交互工作区。
 * <p>
 * 提供类似 PowerPoint 的八方向缩放控制点、画布拖动，以及以鼠标位置为焦点的滚轮缩放。
 * 控制点和灰色工作区均位于真正的 Logo 组件之外，因此导出图片时不会包含这些辅助元素。
 */
@SuppressWarnings("serial")
public class ResizableSequenceLogoPanel extends JPanel {

	private static final int MARGIN = 12; // 画布与工作区边缘之间的最小留白
	private static final int HANDLE_SIZE = 12; // 蓝色缩放控制点的边长
	private static final int MIN_CANVAS_WIDTH = 320; // 防止画布缩得过窄而无法继续操作
	private static final int MIN_CANVAS_HEIGHT = 220; // 防止画布缩得过矮而无法继续操作
	private static final double ZOOM_STEP = 1.1; // 鼠标滚轮每一格的缩放倍率

	// 真正负责绘制和导出 Sequence Logo 的白色画布。
	private final MakeSequenceLogo logo;
	// 保存上、下、左、右及四个角的八个缩放控制点。
	private final Map<ResizeDirection, JPanel> resizeHandles = new EnumMap<>(ResizeDirection.class);
	// 画布在灰色工作区中的位置和当前显示尺寸。
	private int canvasX = MARGIN;
	private int canvasY = MARGIN;
	private int canvasWidth;
	private int canvasHeight;
	// 仅为 Reset view 保存生成时的尺寸，不恢复任何 Logo 样式参数。
	private final int initialCanvasWidth;
	private final int initialCanvasHeight;
	// Default 正在主动适应视口时，忽略同一次逻辑画板变化产生的自动缩放通知。
	private boolean fittingDefaultView;

	public ResizableSequenceLogoPanel(MakeSequenceLogoParameter parameter) {
		// 使用绝对布局，才能在拖动时独立修改画布和八个控制点的位置。
		setLayout(null);
		setBackground(new Color(238, 238, 238));

		logo = new MakeSequenceLogo(parameter);
		logo.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
		logo.setToolTipText("Drag to move; mouse wheel to zoom around cursor");
		// Logo size 导致逻辑画板扩展时，按当前显示比例同步扩大白色画布并启用滚动区域。
		logo.addPropertyChangeListener("logicalCanvasSize", event -> {
			if (event.getOldValue() instanceof Dimension && event.getNewValue() instanceof Dimension) {
				resizeCanvasForLogicalBoard((Dimension) event.getOldValue(), (Dimension) event.getNewValue());
			}
		});
		// 在白色画布上按住鼠标左键拖动，移动整个画布在工作区中的位置。
		MouseAdapter moveListener = new MouseAdapter() {
			private Point lastScreenPoint;

			@Override
			public void mousePressed(MouseEvent e) {
				if (SwingUtilities.isLeftMouseButton(e)) {
					lastScreenPoint = e.getLocationOnScreen();
				}
			}

			@Override
			public void mouseDragged(MouseEvent e) {
				if (lastScreenPoint == null) {
					return;
				}
				Point current = e.getLocationOnScreen();
				moveCanvas(current.x - lastScreenPoint.x, current.y - lastScreenPoint.y);
				lastScreenPoint = current;
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				lastScreenPoint = null;
			}
		};
		logo.addMouseListener(moveListener);
		logo.addMouseMotionListener(moveListener);
		// 使用鼠标在 Logo 上的局部坐标作为缩放焦点。
		logo.addMouseWheelListener(e -> {
			double factor = Math.pow(ZOOM_STEP, -e.getPreciseWheelRotation());
			zoomAt(e.getX(), e.getY(), factor);
			e.consume();
		});
		add(logo);

		// 创建八个方向的控制点，并将其置于 Logo 之上，避免被白色画布遮挡。
		for (ResizeDirection direction : ResizeDirection.values()) {
			JPanel handle = createResizeHandle(direction);
			resizeHandles.put(direction, handle);
			add(handle);
			setComponentZOrder(handle, 0);
		}

		// 初始尺寸尽量填满当前模块区域，同时保留控制点所需的外边距。
		initialCanvasWidth = Math.max(MIN_CANVAS_WIDTH,
				(int) Math.round(parameter.getDrawingBoardWidth()) - 2 * MARGIN);
		initialCanvasHeight = Math.max(MIN_CANVAS_HEIGHT,
				(int) Math.round(parameter.getdrawingBoardHeight()) - 2 * MARGIN);
		setCanvasBounds(canvasX, canvasY, initialCanvasWidth, initialCanvasHeight, 0, 0);
	}

	public MakeSequenceLogo getLogo() {
		return logo;
	}

	/**
	 * 将画布恢复到生成时的尺寸和左上角位置。
	 * 该操作只重置视图，不改变标题、配色、Units 或坐标轴等绘图样式。
	 */
	public void resetCanvasView() {
		setCanvasBounds(MARGIN, MARGIN, initialCanvasWidth, initialCanvasHeight, 0, 0);
		JViewport viewport = (JViewport) SwingUtilities.getAncestorOfClass(JViewport.class, this);
		if (viewport != null) {
			SwingUtilities.invokeLater(() -> viewport.setViewPosition(new Point(0, 0)));
		}
	}

	/**
	 * Default 模式下让白色画布完整贴合当前 JScrollPane 视口，
	 * 并把可见宽高传给 Logo 重新计算自动字号。
	 */
	public void fitDefaultViewToViewport() {
		if (!logo.isLogoSizeDefault()) {
			return;
		}
		JViewport viewport = (JViewport) SwingUtilities.getAncestorOfClass(JViewport.class, this);
		if (viewport == null || viewport.getExtentSize().width <= 0 || viewport.getExtentSize().height <= 0) {
			return;
		}
		int width = Math.max(MIN_CANVAS_WIDTH, viewport.getExtentSize().width - 2 * MARGIN);
		int height = Math.max(MIN_CANVAS_HEIGHT, viewport.getExtentSize().height - 2 * MARGIN);
		fittingDefaultView = true;
		logo.fitDefaultToLogicalBoard(width, height);
		setCanvasBounds(MARGIN, MARGIN, width, height, 0, 0);
		SwingUtilities.invokeLater(() -> {
			JViewport currentViewport = (JViewport) SwingUtilities.getAncestorOfClass(JViewport.class, this);
			if (currentViewport != null) {
				currentViewport.setViewPosition(new Point(0, 0));
			}
			fittingDefaultView = false;
		});
	}

	/**
	 * 逻辑画板改变时保持当前 X/Y 显示比例，确保大字号通过扩大画布完整显示，
	 * 而不是被强制压缩回原来的白色区域。
	 */
	private void resizeCanvasForLogicalBoard(Dimension oldLogicalSize, Dimension newLogicalSize) {
		if (fittingDefaultView) {
			return;
		}
		if (oldLogicalSize.width <= 0 || oldLogicalSize.height <= 0) {
			return;
		}
		double scaleX = (double) canvasWidth / oldLogicalSize.width;
		double scaleY = (double) canvasHeight / oldLogicalSize.height;
		int newWidth = Math.max(MIN_CANVAS_WIDTH,
				(int) Math.round(newLogicalSize.width * scaleX));
		int newHeight = Math.max(MIN_CANVAS_HEIGHT,
				(int) Math.round(newLogicalSize.height * scaleY));
		setCanvasBounds(canvasX, canvasY, newWidth, newHeight, 0, 0);
	}

	/**
	 * 根据鼠标在屏幕上的移动量平移画布。
	 * 当画布将越过工作区左边或上边时，会扩展工作区并同步补偿滚动位置。
	 */
	private void moveCanvas(int deltaX, int deltaY) {
		int newX = canvasX + deltaX;
		int newY = canvasY + deltaY;
		int shiftX = Math.max(0, MARGIN - newX);
		int shiftY = Math.max(0, MARGIN - newY);
		setCanvasBounds(newX + shiftX, newY + shiftY, canvasWidth, canvasHeight, shiftX, shiftY);
	}

	/** 创建指定方向的蓝色缩放控制点，并绑定拖动事件。 */
	private JPanel createResizeHandle(ResizeDirection direction) {
		JPanel handle = new JPanel() {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				Graphics2D g2d = (Graphics2D) g.create();
				g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2d.setColor(new Color(45, 120, 210));
				g2d.fillRect(2, 2, getWidth() - 4, getHeight() - 4);
				g2d.dispose();
			}
		};
		handle.setOpaque(true);
		handle.setBackground(Color.WHITE);
		handle.setCursor(Cursor.getPredefinedCursor(direction.cursor));
		handle.setToolTipText("Drag to resize: " + direction.name());

		// 使用屏幕坐标计算相邻两次拖动事件之间的增量，避免组件移动后产生坐标跳变。
		MouseAdapter resizeListener = new MouseAdapter() {
			private Point lastScreenPoint;

			@Override
			public void mousePressed(MouseEvent e) {
				lastScreenPoint = e.getLocationOnScreen();
			}

			@Override
			public void mouseDragged(MouseEvent e) {
				Point current = e.getLocationOnScreen();
				if (lastScreenPoint != null) {
					resize(direction, current.x - lastScreenPoint.x, current.y - lastScreenPoint.y);
				}
				lastScreenPoint = current;
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				lastScreenPoint = null;
			}
		};
		handle.addMouseListener(resizeListener);
		handle.addMouseMotionListener(resizeListener);
		return handle;
	}

	/**
	 * 按控制点方向调整画布边界。例如拖动左侧控制点时，左边界和宽度同时改变，右边界保持不动。
	 */
	private void resize(ResizeDirection direction, int deltaX, int deltaY) {
		int newX = canvasX;
		int newY = canvasY;
		int newWidth = canvasWidth;
		int newHeight = canvasHeight;

		if (direction.west) {
			newX += deltaX;
			newWidth -= deltaX;
		} else if (direction.east) {
			newWidth += deltaX;
		}

		if (direction.north) {
			newY += deltaY;
			newHeight -= deltaY;
		} else if (direction.south) {
			newHeight += deltaY;
		}

		// 达到最小尺寸后固定对边，防止画布翻转或控制点相互穿越。
		if (newWidth < MIN_CANVAS_WIDTH) {
			if (direction.west) {
				newX = canvasX + canvasWidth - MIN_CANVAS_WIDTH;
			}
			newWidth = MIN_CANVAS_WIDTH;
		}
		if (newHeight < MIN_CANVAS_HEIGHT) {
			if (direction.north) {
				newY = canvasY + canvasHeight - MIN_CANVAS_HEIGHT;
			}
			newHeight = MIN_CANVAS_HEIGHT;
		}

		// 如果向左或向上拉出了工作区，就整体补偿坐标，并同步移动滚动视口。
		int shiftX = Math.max(0, MARGIN - newX);
		int shiftY = Math.max(0, MARGIN - newY);
		setCanvasBounds(newX + shiftX, newY + shiftY, newWidth, newHeight, shiftX, shiftY);
	}

	/**
	 * 以鼠标所在位置为不动点缩放画布。
	 * 新的左上角由“焦点缩放前后位置相同”推导，因此放大时焦点不会跳到画布中心。
	 */
	private void zoomAt(int mouseX, int mouseY, double factor) {
		int newWidth = Math.max(MIN_CANVAS_WIDTH, (int) Math.round(canvasWidth * factor));
		int newHeight = Math.max(MIN_CANVAS_HEIGHT, (int) Math.round(canvasHeight * factor));

		// 达到最小尺寸时实际倍率可能与请求倍率不同，因此重新计算实际倍率。
		double actualScaleX = (double) newWidth / canvasWidth;
		double actualScaleY = (double) newHeight / canvasHeight;
		int newX = (int) Math.round(canvasX + mouseX - mouseX * actualScaleX);
		int newY = (int) Math.round(canvasY + mouseY - mouseY * actualScaleY);

		int shiftX = Math.max(0, MARGIN - newX);
		int shiftY = Math.max(0, MARGIN - newY);
		setCanvasBounds(newX + shiftX, newY + shiftY, newWidth, newHeight, shiftX, shiftY);
	}

	/**
	 * 统一更新画布、控制点、工作区首选尺寸和滚动视口，保证各交互入口的行为一致。
	 */
	private void setCanvasBounds(int x, int y, int width, int height, int viewportShiftX, int viewportShiftY) {
		JViewport viewport = (JViewport) SwingUtilities.getAncestorOfClass(JViewport.class, this);
		Point oldViewPosition = viewport == null ? null : viewport.getViewPosition();

		canvasX = x;
		canvasY = y;
		canvasWidth = width;
		canvasHeight = height;
		logo.setBounds(canvasX, canvasY, canvasWidth, canvasHeight);
		positionResizeHandles();

		// 工作区随画布扩大，使外层 JScrollPane 能自动提供滚动条。
		setPreferredSize(new Dimension(canvasX + canvasWidth + MARGIN, canvasY + canvasHeight + MARGIN));
		revalidate();
		repaint();
		logo.repaint();

		// 坐标补偿后同步调整视口，从视觉上保持鼠标正在拖动或缩放的位置不发生跳跃。
		if (viewport != null && oldViewPosition != null && (viewportShiftX != 0 || viewportShiftY != 0)) {
			SwingUtilities.invokeLater(() -> {
				int maxX = Math.max(0, getWidth() - viewport.getExtentSize().width);
				int maxY = Math.max(0, getHeight() - viewport.getExtentSize().height);
				int viewX = Math.max(0, Math.min(maxX, oldViewPosition.x + viewportShiftX));
				int viewY = Math.max(0, Math.min(maxY, oldViewPosition.y + viewportShiftY));
				viewport.setViewPosition(new Point(viewX, viewY));
			});
		}
	}

	/** 将八个控制点放到四边中点和四个角上。 */
	private void positionResizeHandles() {
		int half = HANDLE_SIZE / 2;
		int centerX = canvasX + canvasWidth / 2 - half;
		int centerY = canvasY + canvasHeight / 2 - half;
		int left = canvasX - half;
		int right = canvasX + canvasWidth - half;
		int top = canvasY - half;
		int bottom = canvasY + canvasHeight - half;

		setHandleBounds(ResizeDirection.NORTH_WEST, left, top);
		setHandleBounds(ResizeDirection.NORTH, centerX, top);
		setHandleBounds(ResizeDirection.NORTH_EAST, right, top);
		setHandleBounds(ResizeDirection.EAST, right, centerY);
		setHandleBounds(ResizeDirection.SOUTH_EAST, right, bottom);
		setHandleBounds(ResizeDirection.SOUTH, centerX, bottom);
		setHandleBounds(ResizeDirection.SOUTH_WEST, left, bottom);
		setHandleBounds(ResizeDirection.WEST, left, centerY);
	}

	private void setHandleBounds(ResizeDirection direction, int x, int y) {
		resizeHandles.get(direction).setBounds(x, y, HANDLE_SIZE, HANDLE_SIZE);
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		// 辅助边框属于工作区，不在实际导出的 Logo 组件中。
		g.setColor(new Color(135, 135, 135));
		g.drawRect(canvasX - 1, canvasY - 1, canvasWidth + 1, canvasHeight + 1);
	}

	/**
	 * 控制点方向及其影响的边。四个布尔值依次表示是否控制上、下、左、右边界。
	 */
	private enum ResizeDirection {
		NORTH(true, false, false, false, Cursor.N_RESIZE_CURSOR),
		NORTH_EAST(true, false, false, true, Cursor.NE_RESIZE_CURSOR),
		EAST(false, false, false, true, Cursor.E_RESIZE_CURSOR),
		SOUTH_EAST(false, true, false, true, Cursor.SE_RESIZE_CURSOR),
		SOUTH(false, true, false, false, Cursor.S_RESIZE_CURSOR),
		SOUTH_WEST(false, true, true, false, Cursor.SW_RESIZE_CURSOR),
		WEST(false, false, true, false, Cursor.W_RESIZE_CURSOR),
		NORTH_WEST(true, false, true, false, Cursor.NW_RESIZE_CURSOR);

		private final boolean north;
		private final boolean south;
		private final boolean west;
		private final boolean east;
		private final int cursor;

		ResizeDirection(boolean north, boolean south, boolean west, boolean east, int cursor) {
			this.north = north;
			this.south = south;
			this.west = west;
			this.east = east;
			this.cursor = cursor;
		}
	}
}


