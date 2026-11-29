package views.util;

import java.awt.*; // ukuran posisi dan komponen layout
import java.util.ArrayList; // daftar baris komponen
import java.util.List; // kumpulan baris dan komponen
import javax.swing.JScrollPane; // scroll pane yang mungkin memakai layout ini
import javax.swing.SwingUtilities; // pencarian scroll pane induk

/**
 *  FlowLayout subclass that fully supports wrapping of components.
 */
public class WrapLayout extends FlowLayout
{
	// cache ukuran layout jika nanti diperlukan oleh perhitungan
	private Dimension preferredLayoutSize;

	// susun komponen dalam baris baru ketika lebar baris sudah tidak cukup
	/**
	 * Wraps components according to their preferred widths. Every row uses the
	 * same column widths, so an incomplete row remains left-aligned without
	 * stretching its remaining components.
	 */
	@Override
	public void layoutContainer(Container target)
	{
		synchronized (target.getTreeLock())
		{
			Insets insets = target.getInsets();
			int hgap = getHgap();
			int vgap = getVgap();
			int availableWidth = Math.max(1, target.getWidth()
					- insets.left - insets.right - (hgap * 2));
			int rowPreferredWidth = 0;
			List<List<Component>> rows = new ArrayList<>();
			List<Component> row = new ArrayList<>();

			// kumpulkan komponen terlihat ke dalam baris sesuai lebar tersedia
			for (Component component : target.getComponents())
			{
				if (!component.isVisible())
					continue;

				Dimension preferred = component.getPreferredSize();
				int addition = preferred.width + (row.isEmpty() ? 0 : hgap);

				if (!row.isEmpty() && rowPreferredWidth + addition > availableWidth)
				{
					rows.add(row);
					row = new ArrayList<>();
					rowPreferredWidth = 0;
					addition = preferred.width;
				}

				row.add(component);
				rowPreferredWidth += addition;
			}

			if (!row.isEmpty())
				rows.add(row);

			// cari jumlah kolom terbesar untuk menjaga lebar antarbaris tetap sama
			int columns = 0;
			for (List<Component> currentRow : rows)
				columns = Math.max(columns, currentRow.size());

			if (columns == 0)
				return;

			// bagi lebar yang tersedia secara merata dan sebarkan sisa pixel
			int totalCardWidth = Math.max(columns, availableWidth - hgap * (columns - 1));
			int baseWidth = totalCardWidth / columns;
			int remainder = totalCardWidth % columns;
			int y = insets.top + vgap;

			// tempatkan setiap komponen dan samakan tinggi komponen dalam satu baris
			for (List<Component> currentRow : rows)
			{
				int rowHeight = 0;
				for (Component component : currentRow)
					rowHeight = Math.max(rowHeight, component.getPreferredSize().height);

				int x = insets.left + hgap;
				for (int column = 0; column < currentRow.size(); column++)
				{
					int width = baseWidth + (column < remainder ? 1 : 0);
					currentRow.get(column).setBounds(x, y, width, rowHeight);
					x += width + hgap;
				}

				y += rowHeight + vgap;
			}
		}
	}

	// buat layout dengan alignment kiri dan jarak bawaan
	/**
	* Constructs a new <code>WrapLayout</code> with a left
	* alignment and a default 5-unit horizontal and vertical gap.
	*/
	public WrapLayout()
	{
		super();
	}

	// buat layout dengan alignment yang dipilih dan jarak bawaan
	/**
	* Constructs a new <code>FlowLayout</code> with the specified
	* alignment and a default 5-unit horizontal and vertical gap.
	* The value of the alignment argument must be one of
	* <code>WrapLayout</code>, <code>WrapLayout</code>,
	* or <code>WrapLayout</code>.
	* @param align the alignment value
	*/
	public WrapLayout(int align)
	{
		super(align);
	}

	// buat layout dengan alignment dan jarak horizontal vertikal yang dipilih
	/**
	* Creates a new flow layout manager with the indicated alignment
	* and the indicated horizontal and vertical gaps.
	* <p>
	* The value of the alignment argument must be one of
	* <code>WrapLayout</code>, <code>WrapLayout</code>,
	* or <code>WrapLayout</code>.
	* @param align the alignment value
	* @param hgap the horizontal gap between components
	* @param vgap the vertical gap between components
	*/
	public WrapLayout(int align, int hgap, int vgap)
	{
		super(align, hgap, vgap);
	}

	// hitung ukuran pilihan berdasarkan komponen yang terlihat
	/**
	* Returns the preferred dimensions for this layout given the
	* <i>visible</i> components in the specified target container.
	* @param target the component which needs to be laid out
	* @return the preferred dimensions to lay out the
	* subcomponents of the specified container
	*/
	@Override
	public Dimension preferredLayoutSize(Container target)
	{
		return layoutSize(target, true);
	}

	// hitung ukuran minimum yang dibutuhkan oleh komponen terlihat
	/**
	* Returns the minimum dimensions needed to layout the <i>visible</i>
	* components contained in the specified target container.
	* @param target the component which needs to be laid out
	* @return the minimum dimensions to lay out the
	* subcomponents of the specified container
	*/
	@Override
	public Dimension minimumLayoutSize(Container target)
	{
		Dimension minimum = layoutSize(target, false);
		minimum.width -= (getHgap() + 1);
		return minimum;
	}

	// hitung total lebar dan tinggi semua baris
	/**
	* Returns the minimum or preferred dimension needed to layout the target
	* container.
	*
	* @param target target to get layout size for
	* @param preferred should preferred size be calculated
	* @return the dimension to layout the target container
	*/
	private Dimension layoutSize(Container target, boolean preferred)
	{
	synchronized (target.getTreeLock())
	{
		//  Each row must fit with the width allocated to the containter.
		//  When the container width = 0, the preferred width of the container
		//  has not yet been calculated so lets ask for the maximum.

		// cari lebar container induk saat lebar target belum dihitung
		int targetWidth = target.getSize().width;
		Container container = target;

		while (container.getSize().width == 0 && container.getParent() != null)
		{
			container = container.getParent();
		}

		targetWidth = container.getSize().width;

		if (targetWidth == 0)
			targetWidth = Integer.MAX_VALUE;

		int hgap = getHgap();
		int vgap = getVgap();
		Insets insets = target.getInsets();
		int horizontalInsetsAndGap = insets.left + insets.right + (hgap * 2);
		int maxWidth = targetWidth - horizontalInsetsAndGap;

		//  Fit components into the allowed width

		Dimension dim = new Dimension(0, 0);
		int rowWidth = 0;
		int rowHeight = 0;

		int nmembers = target.getComponentCount();

		// kumpulkan ukuran komponen dan pindah baris saat lebar tidak cukup
		for (int i = 0; i < nmembers; i++)
		{
			Component m = target.getComponent(i);

			if (m.isVisible())
			{
				Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();

				//  Can't add the component to current row. Start a new row.

				if (rowWidth + d.width > maxWidth)
				{
					addRow(dim, rowWidth, rowHeight);
					rowWidth = 0;
					rowHeight = 0;
				}

				//  Add a horizontal gap for all components after the first

				if (rowWidth != 0)
				{
					rowWidth += hgap;
				}

				rowWidth += d.width;
				rowHeight = Math.max(rowHeight, d.height);
			}
		}

		addRow(dim, rowWidth, rowHeight);

		dim.width += horizontalInsetsAndGap;
		dim.height += insets.top + insets.bottom + vgap * 2;

		//	When using a scroll pane or the DecoratedLookAndFeel we need to
		//  make sure the preferred size is less than the size of the
		//  target containter so shrinking the container size works
		//  correctly. Removing the horizontal gap is an easy way to do this.

		// sesuaikan lebar pilihan agar container dalam scroll pane bisa menyusut
		Container scrollPane = SwingUtilities.getAncestorOfClass(JScrollPane.class, target);

		if (scrollPane != null && target.isValid())
		{
			dim.width -= (hgap + 1);
		}

		return dim;
	}
	}

	/*
	 *  A new row has been completed. Use the dimensions of this row
	 *  to update the preferred size for the container.
	 *
	 *  @param dim update the width and height when appropriate
	 *  @param rowWidth the width of the row to add
	 *  @param rowHeight the height of the row to add
	 */
	// simpan ukuran terbesar untuk baris yang baru selesai dihitung
	private void addRow(Dimension dim, int rowWidth, int rowHeight)
	{
		dim.width = Math.max(dim.width, rowWidth);

		if (dim.height > 0)
		{
			dim.height += getVgap();
		}

		dim.height += rowHeight;
	}
}
